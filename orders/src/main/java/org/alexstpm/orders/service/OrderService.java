package org.alexstpm.orders.service;

import lombok.RequiredArgsConstructor;
import org.alexstpm.orders.dto.CreateOrderRequest;
import org.alexstpm.orders.dto.OrderCreatedEvent;
import org.alexstpm.orders.dto.OrderResponse;
import org.alexstpm.orders.kafka.OrderEventProducer;
import org.alexstpm.orders.model.Order;
import org.alexstpm.orders.model.OrderStatus;
import org.alexstpm.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    public static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setUserId(request.userId());
        order.setItemId(request.itemId());
        order.setCurrency(request.currency());
        order.setTotalAmount(request.totalAmount());
        order.setStatus(OrderStatus.NEW);
        Order saved = orderRepository.save(order);
        OrderResponse response = toOrderResponse(saved);
        orderEventProducer.sendCreatedOrder(new OrderCreatedEvent(
                UUID.randomUUID(),
                saved.getId(),
                saved.getUserId(),
                saved.getItemId(),
                saved.getCurrency(),
                saved.getTotalAmount()));
        log.info("Order created successfully: orderId = {}, userId = {}", saved.getId(), saved.getUserId());
        return response;
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus orderStatus) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order Not Found"));
        order.setStatus(orderStatus);
        Order saved = orderRepository.save(order);
        log.info("Order updated successfully: orderId = {}, status = {}", saved.getId(), saved.getStatus());
    }

    private OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getItemId(),
                order.getCurrency(),
                order.getTotalAmount(),
                order.getStatus().name()
        );
    }
}
