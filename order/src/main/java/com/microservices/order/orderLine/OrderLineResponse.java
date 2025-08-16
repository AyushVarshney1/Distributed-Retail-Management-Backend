package com.microservices.order.orderLine;

public record OrderLineResponse(
        Integer id,
        double quantity
) {
}
