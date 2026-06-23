package com.scm.purchaseorder.controller;

import com.scm.common.result.Result;
import com.scm.purchaseorder.dto.request.ApprovalRequest;
import com.scm.purchaseorder.dto.request.ReceiptRequest;
import com.scm.purchaseorder.dto.request.ShipRequest;
import com.scm.purchaseorder.entity.PurchaseOrderLog;
import com.scm.purchaseorder.enums.ApprovalStatusEnum;
import com.scm.purchaseorder.enums.OrderStatusEnum;
import com.scm.purchaseorder.service.OrderLogService;
import com.scm.purchaseorder.service.PurchaseOrderFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "订单审批与流转")
@RestController
@RequestMapping("/purchase-order")
@RequiredArgsConstructor
public class ApprovalController {

    private final PurchaseOrderFlowService flowService;
    private final OrderLogService orderLogService;

    @Operation(summary = "提交审批")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody Map<String, Long> body,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Name") String operatorName) {
        flowService.submitApproval(body.get("orderId"), operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "审批通过")
    @PostMapping("/approve")
    public Result<Void> approve(@Valid @RequestBody ApprovalRequest request,
                                @RequestHeader("X-User-Id") Long operatorId,
                                @RequestHeader("X-User-Name") String operatorName) {
        flowService.approve(request, operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "审批驳回")
    @PostMapping("/reject")
    public Result<Void> reject(@Valid @RequestBody ApprovalRequest request,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Name") String operatorName) {
        flowService.reject(request, operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "撤回审批")
    @PostMapping("/withdraw")
    public Result<Void> withdraw(@RequestBody Map<String, Long> body,
                                 @RequestHeader("X-User-Id") Long operatorId,
                                 @RequestHeader("X-User-Name") String operatorName) {
        flowService.withdraw(body.get("orderId"), operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestBody Map<String, Long> body,
                               @RequestHeader("X-User-Id") Long operatorId,
                               @RequestHeader("X-User-Name") String operatorName) {
        flowService.cancel(body.get("orderId"), operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "供应商确认订单")
    @PostMapping("/confirm")
    public Result<Void> confirm(@RequestBody Map<String, Long> body,
                                @RequestHeader("X-User-Id") Long supplierId) {
        flowService.supplierConfirm(body.get("orderId"), supplierId);
        return Result.success();
    }

    @Operation(summary = "发货通知")
    @PostMapping("/ship")
    public Result<Void> ship(@Valid @RequestBody ShipRequest request,
                             @RequestHeader("X-User-Id") Long operatorId,
                             @RequestHeader("X-User-Name") String operatorName) {
        flowService.ship(request, operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "收货确认")
    @PostMapping("/receive")
    public Result<Void> receive(@Valid @RequestBody ReceiptRequest request,
                                @RequestHeader("X-User-Id") Long operatorId,
                                @RequestHeader("X-User-Name") String operatorName) {
        flowService.receive(request, operatorId, operatorName);
        return Result.success();
    }

    @Operation(summary = "查询操作日志")
    @GetMapping("/log/{orderId}")
    public Result<List<PurchaseOrderLog>> logs(@PathVariable Long orderId) {
        return Result.success(orderLogService.getByOrderId(orderId));
    }

    @Operation(summary = "获取订单状态枚举")
    @GetMapping("/enums/status")
    public Result<List<Map<String, Object>>> statusEnums() {
        return Result.success(Arrays.stream(OrderStatusEnum.values())
                .map(e -> Map.<String, Object>of("code", e.getCode(), "name", e.getName()))
                .collect(Collectors.toList()));
    }
}
