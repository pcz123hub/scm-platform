package com.scm.purchaseorder.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.common.exception.BusinessException;
import com.scm.common.result.ErrorCode;
import com.scm.purchaseorder.dto.request.InquiryCreateRequest;
import com.scm.purchaseorder.dto.request.InquiryQuoteRequest;
import com.scm.purchaseorder.dto.request.OrderCreateRequest;
import com.scm.purchaseorder.entity.InquiryQuote;
import com.scm.purchaseorder.entity.InquirySheet;
import com.scm.purchaseorder.enums.OrderStatusEnum;
import com.scm.purchaseorder.mapper.InquiryQuoteMapper;
import com.scm.purchaseorder.mapper.InquirySheetMapper;
import com.scm.purchaseorder.service.InquiryService;
import com.scm.purchaseorder.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InquiryServiceImpl extends ServiceImpl<InquirySheetMapper, InquirySheet> implements InquiryService {

    private final InquiryQuoteMapper quoteMapper;
    private final PurchaseOrderService purchaseOrderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInquiry(InquiryCreateRequest request, Long operatorId) {
        InquirySheet sheet = new InquirySheet();
        sheet.setInquiryNo("INQ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%04d", IdUtil.getSnowflakeNextId() % 10000));
        sheet.setTitle(request.getTitle());
        sheet.setStatus(0);
        sheet.setBuyerId(operatorId);
        sheet.setDeadline(request.getDeadline());
        sheet.setCreateTime(LocalDateTime.now());
        baseMapper.insert(sheet);

        return sheet.getId();
    }

    @Override
    public void publishInquiry(Long inquiryId) {
        InquirySheet sheet = getById(inquiryId);
        if (sheet == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "询价单不存在");
        }
        sheet.setStatus(1);
        baseMapper.updateById(sheet);
        // TODO: 通过MQ通知供应商报价
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitQuote(InquiryQuoteRequest request, Long supplierId, String supplierName) {
        InquiryQuote quote = new InquiryQuote();
        quote.setInquiryId(request.getInquiryId());
        quote.setSupplierId(supplierId);
        quote.setSupplierName(supplierName);
        quote.setQuoteAmount(request.getQuoteAmount());
        quote.setDeliveryDays(request.getDeliveryDays());
        quote.setPaymentTerms(request.getPaymentTerms());
        quote.setValidUntil(request.getValidUntil());
        quote.setRemark(request.getRemark());
        quote.setStatus(0);
        quote.setCreateTime(LocalDateTime.now());
        quoteMapper.insert(quote);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void award(Long inquiryId, Long bidSupplierId, String bidReason, Long operatorId) {
        InquirySheet sheet = getById(inquiryId);
        if (sheet == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "询价单不存在");
        }

        InquiryQuote bidQuote = quoteMapper.selectOne(
                new LambdaQueryWrapper<InquiryQuote>()
                        .eq(InquiryQuote::getInquiryId, inquiryId)
                        .eq(InquiryQuote::getSupplierId, bidSupplierId)
        );
        if (bidQuote == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "供应商报价不存在");
        }

        sheet.setStatus(2);
        sheet.setBidSupplierId(bidSupplierId);
        sheet.setBidAmount(bidQuote.getQuoteAmount());
        sheet.setBidReason(bidReason);
        baseMapper.updateById(sheet);

        // 标记中标/淘汰
        List<InquiryQuote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<InquiryQuote>().eq(InquiryQuote::getInquiryId, inquiryId));
        for (InquiryQuote q : quotes) {
            q.setStatus(q.getSupplierId().equals(bidSupplierId) ? 1 : 2);
            quoteMapper.updateById(q);
        }
    }

    @Override
    public InquirySheet getInquiryDetail(Long inquiryId) {
        return getById(inquiryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long convertToOrder(Long inquiryId, Long operatorId, String operatorName) {
        InquirySheet sheet = getById(inquiryId);
        if (sheet == null || sheet.getStatus() != 2) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "只有已定标的询价单才能转单");
        }

        // 构建订单创建请求
        OrderCreateRequest orderRequest = new OrderCreateRequest();
        orderRequest.setOrderType(1);
        orderRequest.setTitle(sheet.getTitle() + " - 采购订单");
        orderRequest.setSupplierId(sheet.getBidSupplierId());
        // supplierName 需要从报价中获取
        InquiryQuote bidQuote = quoteMapper.selectOne(
                new LambdaQueryWrapper<InquiryQuote>()
                        .eq(InquiryQuote::getInquiryId, inquiryId)
                        .eq(InquiryQuote::getSupplierId, sheet.getBidSupplierId()));
        orderRequest.setSupplierName(bidQuote != null ? bidQuote.getSupplierName() : "");
        orderRequest.setSourceType(2);
        orderRequest.setItems(List.of()); // 物料明细需要根据询价单物料填充

        Long orderId = purchaseOrderService.createOrder(orderRequest, operatorId, operatorName);

        // 回写关联
        sheet.setOrderId(orderId);
        baseMapper.updateById(sheet);

        return orderId;
    }
}
