package com.ipl.order.messaging.events;

import java.math.BigDecimal;
import java.util.List;

public class StockReservedEvent {
    private Long orderId;
    public List<Item> items;

    public static class Item {
        public Long productId;
        public String productName;
        public BigDecimal unitPrice;
        public Integer quantity;

        public Item(Long productId, String productName, BigDecimal unitPrice, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
            this.productName = productName;
            this.unitPrice = unitPrice;
        }
    }

    public StockReservedEvent() {

    }

    public StockReservedEvent(Long orderId, List<Item> items) {
        this.orderId = orderId;
        this.items = items;
    }

    public Long getOrderId() {
        return this.orderId;
    }

    public List<Item> getItems() {
        return this.items;
    }
}

