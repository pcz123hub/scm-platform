package com.scm.purchaseorder.service;

import com.scm.purchaseorder.dto.request.InquiryCreateRequest;
import com.scm.purchaseorder.dto.request.InquiryQuoteRequest;
import com.scm.purchaseorder.entity.InquirySheet;

import java.util.Map;

public interface InquiryService {

    Long createInquiry(InquiryCreateRequest request, Long operatorId);

    void publishInquiry(Long inquiryId);

    void submitQuote(InquiryQuoteRequest request, Long supplierId, String supplierName);

    void award(Long inquiryId, Long bidSupplierId, String bidReason, Long operatorId);

    InquirySheet getInquiryDetail(Long inquiryId);

    Long convertToOrder(Long inquiryId, Long operatorId, String operatorName);
}
