package com.scm.purchaseorder.controller;

import com.scm.common.result.PageResult;
import com.scm.common.result.Result;
import com.scm.purchaseorder.dto.request.OrderCreateRequest;
import com.scm.purchaseorder.dto.request.OrderQueryRequest;
import com.scm.purchaseorder.dto.request.OrderUpdateRequest;
import com.scm.purchaseorder.dto.response.OrderDetailVO;
import com.scm.purchaseorder.dto.response.OrderVO;
import com.scm.purchaseorder.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "采购订单管理")
@RestController
@RequestMapping("/purchase-order")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<Long> create(@Valid @RequestBody OrderCreateRequest request,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Name") String operatorName) {
        Long orderId = purchaseOrderService.createOrder(request, operatorId, operatorName);
        return Result.success(orderId);
    }

    @Operation(summary = "更新订单")
    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody OrderUpdateRequest request,
                               @RequestHeader("X-User-Id") Long operatorId) {
        purchaseOrderService.updateOrder(request, operatorId);
        return Result.success();
    }

    @Operation(summary = "订单详情")
    @GetMapping("/detail/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(purchaseOrderService.getOrderDetail(id));
    }

    @Operation(summary = "分页查询")
    @PostMapping("/page")
    public Result<PageResult<OrderVO>> page(@RequestBody OrderQueryRequest request) {
        return Result.success(purchaseOrderService.pageQuery(request));
    }

    @Operation(summary = "删除订单")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id,
                               @RequestHeader("X-User-Id") Long operatorId) {
        purchaseOrderService.deleteOrder(id, operatorId);
        return Result.success();
    }
}
