package br.com.microservices.orchestrated.orderservice.core.service;

import br.com.microservices.orchestrated.orderservice.core.document.Event;
import br.com.microservices.orchestrated.orderservice.core.document.Order;
import br.com.microservices.orchestrated.orderservice.core.dto.OrderRequest;
import br.com.microservices.orchestrated.orderservice.core.producer.SagaProducer;
import br.com.microservices.orchestrated.orderservice.core.repository.OrderRepository;
import br.com.microservices.orchestrated.orderservice.core.utils.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final JsonUtil jsonUtil;
    private final SagaProducer producer;
    private final EventService eventService;
    private static final String TRANSACTION_ID_PATTERN = "%s_%s";

    public Order createOrder(OrderRequest orderRequest) {
        var order = Order.builder()
                .products(orderRequest.getProducts())
                .transactionId(
                        String.format(TRANSACTION_ID_PATTERN, Instant.now().toEpochMilli(), UUID.randomUUID().toString())
                )
                .createdAt(LocalDateTime.now())
                .totalAmount(orderRequest.getProducts()
                        .stream()
                        .map(o -> o.getQuantity() * o.getProduct().getUnitValue())
                        .findAny()
                        .get()
                )
                .totalItems(orderRequest
                        .getProducts()
                        .size())
                .build();

        repository.save(order);
        producer.sendEvent(jsonUtil
                .toJson(createPayload(order)));

        return order;
    }

    private Event createPayload(Order order) {

        var event = Event.builder()
                .orderId(order.getId())
                .transactionId(order.getTransactionId())
                .payload(order)
                .createdAt(LocalDateTime.now())
                .build();
        return eventService.save(event);
    }
}
