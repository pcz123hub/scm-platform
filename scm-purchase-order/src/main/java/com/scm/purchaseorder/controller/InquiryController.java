package com.scm.purchaseorder.controller;

import com.scm.common.result.Result;
import com.scm.purchaseorder.dto.request.InquiryCreateRequest;
import com.scm.purchaseorder.entity.InquiryQuote;
import com.scm.purchaseorder.entity.InquirySheet;
import com.scm.purchaseorder.mapper.InquiryQuoteMapper;
import com.scm.purchaseorder.service.InquiryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "询比价管理")
@RestController
@RequestMapping("/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;
    private final InquiryQuoteMapper quoteMapper;

    @Operation(summary = "创建询价单")
    @PostMapping("/create")
    public Result<Long> create(@Valid @RequestBody InquiryCreateRequest request,
                               @RequestHeader("X-User-Id") Long operatorId) {
        return Result.success(inquiryService.createInquiry(request, operatorId));
    }

    @Operation(summary = "发布询价")
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody Map<String, Long> body) {
        inquiryService.publishInquiry(body.get("inquiryId"));
        return Result.success();
    }

    @Operation(summary = "定标")
    @PostMapping("/award")
    public Result<Void> award(@RequestBody Map<String, Object> body,
                              @RequestHeader("X-User-Id") Long operatorId) {
        Long inquiryId = Long.valueOf(body.get("inquiryId").toString());
        Long bidSupplierId = Long.valueOf(body.get("bidSupplierId").toString());
        String bidReason = body.getOrDefault("bidReason", "").toString();
        inquiryService.award(inquiryId, bidSupplierId, bidReason, operatorId);
        return Result.success();
    }

    @Operation(summary = "询价单详情（含报价）")
    @GetMapping("/detail/{id}")
    public Result<InquirySheet> detail(@PathVariable Long id) {
        return Result.success(inquiryService.getInquiryDetail(id));
    }

    @Operation(summary = "查询询价单的报价列表")
    @GetMapping("/quotes/{inquiryId}")
    public Result<List<InquiryQuote>> quotes(@PathVariable Long inquiryId) {
        return Result.success(quoteMapper.selectList(
                new LambdaQueryWrapper<InquiryQuote>().eq(InquiryQuote::getInquiryId, inquiryId)));
    }

    @Operation(summary = "询价转采购单")
    @PostMapping("/convert-to-order")
    public Result<Long> convertToOrder(@RequestBody Map<String, Long> body,
                                       @RequestHeader("X-User-Id") Long operatorId,
                                       @RequestHeader("X-User-Name") String operatorName) {
        return Result.success(inquiryService.convertToOrder(body.get("inquiryId"), operatorId, operatorName));
    }
}
