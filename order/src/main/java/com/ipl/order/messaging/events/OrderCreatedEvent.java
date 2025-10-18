package com.ipl.order.messaging.events;

import java.time.OffsetDateTime;
import java.util.List;

public class OrderCreatedEvent {
    public Long orderId;
    public Long clientId;
    public OffsetDateTime createdAt;
    public List<Item> items;

    public static class Item {
        public Long productId;
        public Integer quantity;

        public Item() {
        }

        public Item(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(Long orderId, Long clientId, OffsetDateTime createdAt, List<Item> items) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.createdAt = createdAt;
        this.items = items;
    }
}