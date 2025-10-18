package com.ipl.order.messaging;

import com.ipl.order.domain.OrderStatus;
import com.ipl.order.messaging.events.StockReservedEvent;
import com.ipl.order.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StockReservedListener {
    private final OrderService orderService;

    public StockReservedListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PRODUCT_STOCK_RESERVED)
    public void onStockReserved(StockReservedEvent event) {
        System.out.println("[OrderService] Received StockReservedEvent orderId="
            + event.getOrderId() + " items = " + event.getItems());

        // Stop here for now – make order status -> APPROVED
        try {
            this.orderService.setStatus(event.getOrderId(), OrderStatus.APPROVED);
            this.orderService.updateTotalFromEvent(event.getOrderId(), event.getItems());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }
}
