package com.ipl.order.messaging;

import com.ipl.order.messaging.events.OrderCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    // manual constructor (since no Lombok)
    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        // These constants come from your RabbitConfig class
        rabbitTemplate.convertAndSend(
            RabbitConfig.EXCHANGE,
            RabbitConfig.ROUTING_ORDER_CREATED,
            event
        );

        System.out.println("[OrderService] Published OrderCreatedEvent orderId="
            + event.orderId + " items=" + event.items.size());
    }
}