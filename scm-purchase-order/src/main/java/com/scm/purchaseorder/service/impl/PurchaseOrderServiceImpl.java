package com.scm.purchaseorder.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.common.exception.BusinessException;
import com.scm.common.result.ErrorCode;
import com.scm.common.result.PageResult;
import com.scm.purchaseorder.dto.request.OrderCreateRequest;
import com.scm.purchaseorder.dto.request.OrderQueryRequest;
import com.scm.purchaseorder.dto.request.OrderUpdateRequest;
import com.scm.purchaseorder.dto.response.OrderDetailVO;
import com.scm.purchaseorder.dto.response.OrderItemVO;
import com.scm.purchaseorder.dto.response.OrderVO;
import com.scm.purchaseorder.entity.PurchaseOrder;
import com.scm.purchaseorder.entity.PurchaseOrderItem;
import com.scm.purchaseorder.enums.OrderActionEnum;
import com.scm.purchaseorder.enums.OrderStatusEnum;
import com.scm.purchaseorder.enums.OrderTypeEnum;
import com.scm.purchaseorder.handler.OrderNoGenerator;
import com.scm.purchaseorder.mapper.PurchaseOrderItemMapper;
import com.scm.purchaseorder.mapper.PurchaseOrderMapper;
import com.scm.purchaseorder.service.OrderLogService;
import com.scm.purchaseorder.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.time.Duration;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder>
        implements PurchaseOrderService {

    private final PurchaseOrderItemMapper itemMapper;
    private final OrderNoGenerator orderNoGenerator;
    private final OrderLogService orderLogService;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "cache:order:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderCreateRequest request, Long operatorId, String operatorName) {
        // 生成订单号
        String orderNo = orderNoGenerator.generate();

        // 计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;
        for (OrderCreateRequest.OrderItemDTO item : request.getItems()) {
            BigDecimal lineTotal = item.getQuantity().multiply(item.getUnitPrice());
            BigDecimal lineTax = lineTotal.multiply(item.getTaxRate()).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            totalAmount = totalAmount.add(lineTotal).add(lineTax);
            taxAmount = taxAmount.add(lineTax);
        }

        // 保存主表
        PurchaseOrder order = new PurchaseOrder();
        BeanUtils.copyProperties(request, order);
        order.setOrderNo(orderNo);
        order.setBuyerId(operatorId);
        order.setBuyerName(operatorName);
        order.setTotalAmount(totalAmount);
        order.setTaxAmount(taxAmount);
        order.setCurrency("CNY");
        order.setStatus(OrderStatusEnum.DRAFT.getCode());
        order.setApprovalStatus(0);
        order.setSourceType(0);
        order.setVersion(1);
        baseMapper.insert(order);

        // 保存明细
        int lineNo = 1;
        for (OrderCreateRequest.OrderItemDTO itemDTO : request.getItems()) {
            PurchaseOrderItem item = new PurchaseOrderItem();
            BeanUtils.copyProperties(itemDTO, item);
            item.setOrderId(order.getId());
            item.setLineNo(lineNo++);
            item.setReceivedQuantity(BigDecimal.ZERO);
            item.setQualifiedQuantity(BigDecimal.ZERO);

            BigDecimal lineTotal = itemDTO.getQuantity().multiply(itemDTO.getUnitPrice());
            BigDecimal lineTax = lineTotal.multiply(itemDTO.getTaxRate()).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            item.setLineTotal(lineTotal.add(lineTax));
            item.setVersion(1);
            item.setDeleted(0);
            itemMapper.insert(item);
        }

        orderLogService.log(order.getId(), OrderActionEnum.CREATE.getCode(), operatorId, operatorName,
                "创建采购订单: " + orderNo);

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(OrderUpdateRequest request, Long operatorId) {
        PurchaseOrder order = getById(request.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != OrderStatusEnum.DRAFT.getCode() &&
                order.getStatus() != OrderStatusEnum.REJECTED.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        // 更新主表
        if (request.getTitle() != null) order.setTitle(request.getTitle());
        if (request.getSupplierId() != null) order.setSupplierId(request.getSupplierId());
        if (request.getSupplierName() != null) order.setSupplierName(request.getSupplierName());
        if (request.getPaymentTerms() != null) order.setPaymentTerms(request.getPaymentTerms());
        if (request.getExpectedDeliveryDate() != null) order.setExpectedDeliveryDate(request.getExpectedDeliveryDate());
        if (request.getDeliveryAddress() != null) order.setDeliveryAddress(request.getDeliveryAddress());
        if (request.getRemark() != null) order.setRemark(request.getRemark());

        // 更新明细（先删后增）
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            List<PurchaseOrderItem> oldItems = itemMapper.selectByOrderId(order.getId());
            for (PurchaseOrderItem oldItem : oldItems) {
                itemMapper.deleteById(oldItem.getId());
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            BigDecimal taxAmount = BigDecimal.ZERO;
            int lineNo = 1;
            for (OrderCreateRequest.OrderItemDTO itemDTO : request.getItems()) {
                PurchaseOrderItem item = new PurchaseOrderItem();
                BeanUtils.copyProperties(itemDTO, item);
                item.setId(null);
                item.setOrderId(order.getId());
                item.setLineNo(lineNo++);
                item.setReceivedQuantity(BigDecimal.ZERO);
                item.setQualifiedQuantity(BigDecimal.ZERO);

                BigDecimal lineTotal = itemDTO.getQuantity().multiply(itemDTO.getUnitPrice());
                BigDecimal lineTax = lineTotal.multiply(itemDTO.getTaxRate()).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
                item.setLineTotal(lineTotal.add(lineTax));
                item.setVersion(1);
                item.setDeleted(0);
                itemMapper.insert(item);

                totalAmount = totalAmount.add(lineTotal).add(lineTax);
                taxAmount = taxAmount.add(lineTax);
            }
            order.setTotalAmount(totalAmount);
            order.setTaxAmount(taxAmount);
        }

        baseMapper.updateById(order);

        // 清除缓存
        evictCache(order.getId());

        orderLogService.log(order.getId(), OrderActionEnum.UPDATE.getCode(), operatorId, null,
                "修改采购订单");
    }

    @Override
    public OrderDetailVO getOrderDetail(Long id) {
        // 先查缓存
        OrderDetailVO cached = getCachedDetail(id);
        if (cached != null) return cached;

        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderDetailVO vo = toDetailVO(order);

        // 查询明细
        List<PurchaseOrderItem> items = itemMapper.selectByOrderId(id);
        vo.setItems(items.stream().map(this::toItemVO).collect(Collectors.toList()));

        // 写入缓存
        redisTemplate.opsForValue().set(CACHE_PREFIX + id, vo, Duration.ofMinutes(30));

        return vo;
    }

    @Override
    public PageResult<OrderVO> pageQuery(OrderQueryRequest request) {
        Page<PurchaseOrder> page = new Page<>(request.getPageNum(), request.getPageSize());

        QueryWrapper<PurchaseOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .like(StrUtil.isNotBlank(request.getOrderNo()), PurchaseOrder::getOrderNo, request.getOrderNo())
                .eq(request.getSupplierId() != null, PurchaseOrder::getSupplierId, request.getSupplierId())
                .like(StrUtil.isNotBlank(request.getSupplierName()), PurchaseOrder::getSupplierName, request.getSupplierName())
                .eq(request.getBuyerId() != null, PurchaseOrder::getBuyerId, request.getBuyerId())
                .eq(request.getDepartmentId() != null, PurchaseOrder::getDepartmentId, request.getDepartmentId())
                .eq(request.getOrderType() != null, PurchaseOrder::getOrderType, request.getOrderType())
                .in(request.getStatusList() != null && !request.getStatusList().isEmpty(),
                        PurchaseOrder::getStatus, request.getStatusList())
                .ge(request.getStartDate() != null, PurchaseOrder::getCreateTime, request.getStartDate())
                .le(request.getEndDate() != null, PurchaseOrder::getCreateTime, request.getEndDate())
                .ge(request.getAmountMin() != null, PurchaseOrder::getTotalAmount, request.getAmountMin())
                .le(request.getAmountMax() != null, PurchaseOrder::getTotalAmount, request.getAmountMax())
                .eq(PurchaseOrder::getDeleted, 0);

        if (StrUtil.isNotBlank(request.getSortField())) {
            wrapper.orderBy(true, "asc".equalsIgnoreCase(request.getSortOrder()),
                    StrUtil.toUnderlineCase(request.getSortField()));
        } else {
            wrapper.orderByDesc("create_time");
        }

        Page<PurchaseOrder> result = baseMapper.selectPage(page, wrapper);

        List<OrderVO> records = result.getRecords().stream()
                .map(this::toOrderVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), result.getPages(),
                (int) result.getCurrent(), (int) result.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id, Long operatorId) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != OrderStatusEnum.DRAFT.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        baseMapper.deleteById(id);
        itemMapper.delete(new LambdaQueryWrapper<PurchaseOrderItem>().eq(PurchaseOrderItem::getOrderId, id));
        evictCache(id);

        orderLogService.log(id, OrderActionEnum.CANCEL.getCode(), operatorId, null, "删除采购订单");
    }

    // === 转换方法 ===

    private OrderVO toOrderVO(PurchaseOrder order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        OrderStatusEnum statusEnum = OrderStatusEnum.of(order.getStatus());
        if (statusEnum != null) vo.setStatusName(statusEnum.getName());
        OrderTypeEnum typeEnum = OrderTypeEnum.of(order.getOrderType());
        if (typeEnum != null) vo.setOrderTypeName(typeEnum.getName());
        return vo;
    }

    private OrderDetailVO toDetailVO(PurchaseOrder order) {
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        OrderStatusEnum statusEnum = OrderStatusEnum.of(order.getStatus());
        if (statusEnum != null) vo.setStatusName(statusEnum.getName());
        OrderTypeEnum typeEnum = OrderTypeEnum.of(order.getOrderType());
        if (typeEnum != null) vo.setOrderTypeName(typeEnum.getName());
        return vo;
    }

    private OrderItemVO toItemVO(PurchaseOrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }

    @SuppressWarnings("unchecked")
    private OrderDetailVO getCachedDetail(Long id) {
        try {
            return (OrderDetailVO) redisTemplate.opsForValue().get(CACHE_PREFIX + id);
        } catch (Exception e) {
            return null;
        }
    }

    private void evictCache(Long id) {
        redisTemplate.delete(CACHE_PREFIX + id);
    }
}
