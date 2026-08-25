package com.tsystems.challenge.orders.service;

import com.tsystems.challenge.orders.domain.Order;
import com.tsystems.challenge.orders.domain.OrderStatus;
import com.tsystems.challenge.orders.dto.CreateOrderRequest;
import com.tsystems.challenge.orders.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final PriceService priceService;
    private final Clock clock;

    @Autowired
    public OrderService(OrderRepository orderRepository, PriceService priceService) {
        this(orderRepository, priceService, Clock.systemUTC());
    }

    OrderService(OrderRepository orderRepository, PriceService priceService, Clock clock) {
        this.orderRepository = orderRepository;
        this.priceService = priceService;
        this.clock = clock;
    }

    public Order create(CreateOrderRequest request) {
        Instant now = Instant.now(clock);

        Order order = new Order(
                UUID.randomUUID(),
                request.customerId(),
                request.productId(),
                request.quantity(),
                request.country(),
                request.currency(),
                null,
                null,
                OrderStatus.PENDING_PRICING,
                null,
                0,
                null,
                now
        );

        Order savedOrder = orderRepository.save(order);

        return tryToPrice(savedOrder);
    }

    public Order get(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> list() {
        return orderRepository.findAll();
    }

    private Order tryToPrice(Order order) {
        Instant attemptTime = Instant.now(clock);

        try {
            BigDecimal unitPrice = priceService.priceFor(order.productId(), order.country(), order.currency());
            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(order.quantity()));

            Order confirmedOrder = new Order(
                    order.id(),
                    order.customerId(),
                    order.productId(),
                    order.quantity(),
                    order.country(),
                    order.currency(),
                    unitPrice,
                    totalPrice,
                    OrderStatus.CONFIRMED,
                    null,
                    order.pricingAttempts() + 1,
                    attemptTime,
                    order.createdAt()
            );

            return orderRepository.save(confirmedOrder);

        } catch (PricingPermanentException e) {

            Order attentionOrder = new Order(
                    order.id(),
                    order.customerId(),
                    order.productId(),
                    order.quantity(),
                    order.country(),
                    order.currency(),
                    null,
                    null,
                    OrderStatus.NEEDS_ATTENTION,
                    e.getMessage(),
                    order.pricingAttempts() + 1,
                    attemptTime,
                    order.createdAt()
            );

            return orderRepository.save(attentionOrder);
        } catch (PricingTemporaryException e) {

            Order pendingOrder = new Order(
                    order.id(),
                    order.customerId(),
                    order.productId(),
                    order.quantity(),
                    order.country(),
                    order.currency(),
                    null,
                    null,
                    OrderStatus.PENDING_PRICING,
                    e.getMessage(),
                    order.pricingAttempts() + 1,
                    attemptTime,
                    order.createdAt()
            );

            return orderRepository.save(pendingOrder);
        }
    }

    public Order retryPricing(UUID id) {
        Order order = get(id);

        if (order.status() == OrderStatus.CONFIRMED) {
            return order;
        }

        return tryToPrice(order);
    }
}
