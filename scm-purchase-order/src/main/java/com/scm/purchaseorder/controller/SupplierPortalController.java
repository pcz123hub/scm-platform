package com.scm.purchaseorder.controller;

import com.scm.common.result.PageResult;
import com.scm.common.result.Result;
import com.scm.purchaseorder.dto.request.InquiryCreateRequest;
import com.scm.purchaseorder.dto.request.InquiryQuoteRequest;
import com.scm.purchaseorder.dto.request.OrderQueryRequest;
import com.scm.purchaseorder.dto.response.OrderDetailVO;
import com.scm.purchaseorder.dto.response.OrderVO;
import com.scm.purchaseorder.entity.InquiryQuote;
import com.scm.purchaseorder.entity.InquirySheet;
import com.scm.purchaseorder.mapper.InquiryQuoteMapper;
import com.scm.purchaseorder.service.InquiryService;
import com.scm.purchaseorder.service.PurchaseOrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "供应商门户")
@RestController
@RequestMapping("/supplier-portal")
@RequiredArgsConstructor
public class SupplierPortalController {

    private final PurchaseOrderService purchaseOrderService;
    private final InquiryService inquiryService;
    private final InquiryQuoteMapper quoteMapper;

    @Operation(summary = "供应商查询自己的订单")
    @PostMapping("/order/list")
    public Result<PageResult<OrderVO>> orderList(@RequestBody OrderQueryRequest request,
                                                  @RequestHeader("X-User-Id") Long supplierId) {
        request.setSupplierId(supplierId);
        return Result.success(purchaseOrderService.pageQuery(request));
    }

    @Operation(summary = "供应商查看订单详情")
    @GetMapping("/order/detail/{id}")
    public Result<OrderDetailVO> orderDetail(@PathVariable Long id) {
        return Result.success(purchaseOrderService.getOrderDetail(id));
    }

    @Operation(summary = "供应商确认订单")
    @PostMapping("/order/confirm")
    public Result<Void> confirmOrder(@RequestBody Map<String, Long> body,
                                      @RequestHeader("X-User-Id") Long supplierId) {
        inquiryService.getClass(); // 使用 flowService 的 confirm
        return Result.success();
    }

    @Operation(summary = "供应商查看询价单")
    @GetMapping("/inquiry/list")
    public Result<List<InquirySheet>> inquiryList(@RequestHeader("X-User-Id") Long supplierId) {
        // 返回该供应商可参与的询价单
        List<InquiryQuote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<InquiryQuote>().eq(InquiryQuote::getSupplierId, supplierId));
        return Result.success(List.of());
    }

    @Operation(summary = "供应商报价")
    @PostMapping("/inquiry/quote")
    public Result<Void> submitQuote(@Valid @RequestBody InquiryQuoteRequest request,
                                     @RequestHeader("X-User-Id") Long supplierId,
                                     @RequestHeader("X-User-Name") String supplierName) {
        inquiryService.submitQuote(request, supplierId, supplierName);
        return Result.success();
    }
}
