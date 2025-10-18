package com.ipl.order.service;

import com.ipl.order.api.dto.OrderDtos;
import com.ipl.order.api.dto.OrderView;
import com.ipl.order.domain.ClientOrder;
import com.ipl.order.domain.OrderItem;
import com.ipl.order.domain.OrderStatus;
import com.ipl.order.external.ClientClient;
import com.ipl.order.messaging.OrderEventPublisher;
import com.ipl.order.messaging.events.OrderCreatedEvent;
import com.ipl.order.messaging.events.StockReservedEvent;
import com.ipl.order.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository repo;
    private final ClientClient clientClient;
    private final OrderEventPublisher publisher;

    public OrderService(OrderRepository r, ClientClient cc, OrderEventPublisher publisher) {
        this.repo = r;
        this.clientClient = cc;
        this.publisher = publisher;
    }

    public OrderView get(Long id) {
        ClientOrder o = repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Order " + id + " not found"));
        return toView(o);
    }

    public List<OrderView> all() {
        return repo.findAll().stream()
            .map(this::toView)
            .collect(Collectors.toList());
    }

    public List<OrderView> byClient(Long clientId) {
        return repo.findByClientId(clientId).stream()
            .map(this::toView)
            .collect(Collectors.toList());
    }
    

    @Transactional
    public OrderView create(OrderDtos.Create req) {
        // 1) still fetch client synchronously if you need to validate the client exists
        ClientClient.ClientDto client = clientClient.getClient(req.clientId);

        // 2) build the order entity WITHOUT touching the Product service
        ClientOrder order = new ClientOrder(client.id);

        // Keep only what you know locally: productId + requested qty.
        // Do NOT fetch product details or reserve stock here (that will happen asynchronously).
        for (OrderDtos.Item it : req.items) {
            order.addItem(new OrderItem(it.productId, /*productName*/ null, it.quantity, /*unitPrice*/ BigDecimal.ZERO));
        }

        // 3) persist the order first
        order = repo.save(order);

        // 4) publish the first async event to RabbitMQ
        OrderCreatedEvent event = new OrderCreatedEvent(
            order.getId(),
            order.getClientId(),
            order.getCreatedAt(),
            order.getItems().stream()
                .map(oi -> new OrderCreatedEvent.Item(oi.getProductId(), oi.getQuantity()))
                .toList()
        );

        publisher.publishOrderCreated(event);

        // 5) return the view (students will later see it move from PENDING to CONFIRMED/CANCELLED)
        return toView(order);
    }

    @Transactional
    public void setStatus(Long orderId, OrderStatus newStatus) {
        ClientOrder order = repo.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order " + orderId + " not found"));

        switch (newStatus) {
            case APPROVED -> order.markAsApproved();
            case CANCELLED -> order.markAsCancelled();
            default -> throw new IllegalArgumentException("Unsupported status: " + newStatus);
        }
    }

    @Transactional
    public void updateTotalFromEvent(Long orderId, List<StockReservedEvent.Item> items) {
        ClientOrder order = repo.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order " + orderId + " not found"));

        BigDecimal total = BigDecimal.ZERO;

        for (StockReservedEvent.Item evItem : items) {
            OrderItem orderItem = order.getItems().stream()
                .filter(oi -> oi.getProductId().equals(evItem.productId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Order item not found for product " + evItem.productId));

            orderItem.updateProductInfo(evItem.productName, evItem.unitPrice);
            total = total.add(orderItem.getLineTotal());
        }

        order.updateTotal(total);
    }

    private OrderView toView(ClientOrder o) {
        List<OrderView.Line> lines = o.getItems().stream()
            .map(li -> new OrderView.Line(
                li.getProductId(),
                li.getProductName(),
                li.getQuantity(),
                li.getUnitPrice(),
                li.getLineTotal()))
            .collect(Collectors.toList());   // <- replace .toList()
        return new OrderView(o.getId(), o.getClientId(), o.getCreatedAt(), o.getTotal(), lines);
    }
}