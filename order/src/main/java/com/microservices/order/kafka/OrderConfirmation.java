package com.microservices.order.kafka;

import com.microservices.order.customer.CustomerResponse;
import com.microservices.order.dto.PurchaseResponse;
import com.microservices.order.model.PaymentMethod;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmation(
        String orderReference,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        CustomerResponse customer,
        List<PurchaseResponse> products
) {
}
