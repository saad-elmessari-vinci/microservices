package com.ipl.order.messaging;

import com.ipl.order.domain.OrderStatus;
import com.ipl.order.messaging.events.StockRejectedEvent;
import com.ipl.order.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StockRejectedListener {
    private final OrderService orderService;

    public StockRejectedListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PRODUCT_STOCK_REJECTED)
    public void onStockRejected(StockRejectedEvent event) {
        System.out.println("[OrderService] Received StockRejectedEvent orderId="
            + event.getOrderId());

        // Stop here for now – make order status -> CANCELLED
        try {
            this.orderService.setStatus(event.getOrderId(), OrderStatus.CANCELLED);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }
}
