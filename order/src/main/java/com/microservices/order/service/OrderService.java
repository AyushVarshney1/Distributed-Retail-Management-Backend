package com.microservices.order.service;

import com.microservices.order.customer.CustomerClient;
import com.microservices.order.dto.OrderRequest;
import com.microservices.order.dto.OrderResponse;
import com.microservices.order.dto.PaymentRequest;
import com.microservices.order.dto.PurchaseRequest;
import com.microservices.order.exception.BusinessException;
import com.microservices.order.kafka.OrderConfirmation;
import com.microservices.order.kafka.OrderProducer;
import com.microservices.order.mapper.OrderMapper;
import com.microservices.order.orderLine.OrderLineRequest;
import com.microservices.order.orderLine.OrderLineService;
import com.microservices.order.payment.PaymentClient;
import com.microservices.order.product.ProductClient;
import com.microservices.order.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderLineService orderLineService;
    private final OrderProducer orderProducer;
    private final PaymentClient paymentClient;

    public Integer createdOrder(OrderRequest orderRequest) {
        // CHECK THE CUSTOMER (USE OPENFEIGN CLIENT)
        var customer = this.customerClient.findCustomerById(orderRequest.customerId())
                .orElseThrow(() -> new BusinessException("Cannot create order:: NO Customer exists with provided ID"));

        // PURCHASE THE PRODUCTS ---> PRODUCT-MICROSERVICE (USING RESTTEMPLATE, OPENFEIGN CAN BE USED, BUT JUST FOR DEMONSTRATION OF ANOTHER WAY TO CALL ANOTHER MICROSERVICE WE ARE USING RESTTEMPLATE METHOD)
        var purchasedProducts = this.productClient.purchaseProducts(orderRequest.products());

        // PERSIST ORDER
        var order = this.orderRepository.save(orderMapper.toOrder(orderRequest));

        // PERSIST ORDER LINES
        for(PurchaseRequest purchaseRequest : orderRequest.products()){
            orderLineService.saveOrderLine(
                    new OrderLineRequest(
                            null,
                            order.getId(),
                            purchaseRequest.productId(),
                            purchaseRequest.quantity()
                    )
            );
        }

        // START PAYMENT PROCESS
        var paymentRequest = new PaymentRequest(
                orderRequest.amount(),
                orderRequest.paymentMethod(),
                order.getId(),
                order.getReference(),
                customer
        );

        paymentClient.requestOrderPayment(paymentRequest);

        // SEND THE ORDER CONFIRMATION ---> NOTIFICATION MICROSERVICE (Kafka)
        orderProducer.sendOrderConfirmation(
                new OrderConfirmation(
                        orderRequest.reference(),
                        orderRequest.amount(),
                        orderRequest.paymentMethod(),
                        customer,
                        purchasedProducts
                )
        );

        return order.getId();
    }

    public List<OrderResponse> findAll() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::fromOrder)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(Integer orderId) {
        return orderRepository.findById(orderId)
                .map(orderMapper::fromOrder)
                .orElseThrow(() -> new EntityNotFoundException(String.format("No order found with id: %d", orderId)));
    }
}
