package com.ipl.product.messaging.events;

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
    }
}