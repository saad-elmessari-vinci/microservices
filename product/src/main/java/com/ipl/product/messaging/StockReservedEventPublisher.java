package com.ipl.product.messaging;

import com.ipl.product.messaging.events.StockReservedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class StockReservedEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    // manual constructor (since no Lombok)
    public StockReservedEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStockReserved(StockReservedEvent event) {
        // These constants come from your RabbitConfig class
        rabbitTemplate.convertAndSend(
            RabbitConfig.EXCHANGE,
            RabbitConfig.ROUTING_STOCK_RESERVED,
            event
        );

        System.out.println("[ProductService] Published StockReservedEvent orderId="
            + event.getOrderId() );
    }
}
