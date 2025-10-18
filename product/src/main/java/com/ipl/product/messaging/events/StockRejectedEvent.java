package com.ipl.product.messaging.events;

public class StockRejectedEvent {
    private Long orderId;

    public StockRejectedEvent(Long orderId) {
        this.orderId = orderId;
    }

    public StockRejectedEvent() {
    }

    public Long getOrderId() {
        return this.orderId;
    }
}
