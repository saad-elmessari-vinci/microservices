package com.ipl.client.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String QUEUE_NAME = "myQueue"; // nom de ta queue

    @Bean
    public Queue myQueue() {
        return new Queue(QUEUE_NAME, true); // true = queue durable
    }
}
