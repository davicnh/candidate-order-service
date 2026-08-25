package com.tsystems.challenge.orders;

import com.tsystems.challenge.orders.domain.Order;
import com.tsystems.challenge.orders.domain.OrderStatus;
import com.tsystems.challenge.orders.dto.CreateOrderRequest;
import com.tsystems.challenge.orders.repository.InMemoryOrderRepository;
import com.tsystems.challenge.orders.service.OrderService;
import com.tsystems.challenge.orders.service.PriceService;
import com.tsystems.challenge.orders.service.PricingTemporaryException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OrderServiceTest {

    @Test
    void createsAndConfirmsAnOrderWhenPricingSucceeds() {
        PriceService priceService = (productId, country, currency) ->
                new BigDecimal("19.99");

        OrderService service = new OrderService(
                new InMemoryOrderRepository(),
                priceService
        );

        Order order = service.create(new CreateOrderRequest(
                "customer-42",
                "SKU-1001",
                2,
                "DE",
                "EUR"
        ));

        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.unitPrice()).isEqualByComparingTo("19.99");
        assertThat(order.totalPrice()).isEqualByComparingTo("39.98");
    }

    @Test
    void keepsOrderPendingWhenPricingIsUnavailable() {
        PriceService priceService = (productId, country, currency) -> {
            throw new PricingTemporaryException("Pricing API is unavailable");
        };

        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        OrderService service = new OrderService(
                repository,
                priceService
        );

        Order order = service.create(new CreateOrderRequest(
                "customer-42",
                "SKU-1001",
                1,
                "DE",
                "EUR"
        ));

        assertThat(order.id()).isNotNull();
        assertThat(order.status()).isEqualTo(OrderStatus.PENDING_PRICING);
        assertThat(repository.findById(order.id())).isPresent();
    }
}