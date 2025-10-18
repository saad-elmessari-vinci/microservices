package com.ipl.product.messaging;

import com.ipl.product.messaging.events.StockRejectedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class StockRejectedEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    // manual constructor (since no Lombok)
    public StockRejectedEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStockRejected(StockRejectedEvent event) {
        // These constants come from your RabbitConfig class
        rabbitTemplate.convertAndSend(
            RabbitConfig.EXCHANGE,
            RabbitConfig.ROUTING_STOCK_REJECTED,
            event
        );

        System.out.println("[ProductService] Published StockRejectedEvent orderId="
            + event.getOrderId() );
    }
}
