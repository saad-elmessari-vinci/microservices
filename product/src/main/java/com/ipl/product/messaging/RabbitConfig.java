package com.ipl.product.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "orders.exchange";
    public static final String ROUTING_ORDER_CREATED = "order.created";
    public static final String ROUTING_STOCK_RESERVED = "stock.reserved";
    public static final String ROUTING_STOCK_REJECTED = "stock.rejected";

    public static final String QUEUE_PRODUCT_ORDER_CREATED = "product.order-created.q";
    public static final String QUEUE_PRODUCT_STOCK_RESERVED = "product.stock-reserved.q";
    public static final String QUEUE_PRODUCT_STOCK_REJECTED = "product.stock-rejected.q";

    @Bean
    TopicExchange ordersExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue productOrderCreatedQueue() {
        return QueueBuilder.durable(QUEUE_PRODUCT_ORDER_CREATED).build();
    }

    @Bean
    Queue productStockRejectedQueue() {
        return QueueBuilder.durable(QUEUE_PRODUCT_STOCK_REJECTED).build();
    }

    @Bean
    Queue productStockReservedQueue() {
        return QueueBuilder.durable(QUEUE_PRODUCT_STOCK_RESERVED).build();
    }

    @Bean
    Binding bindOrderCreatedToProduct() {
        return BindingBuilder.bind(productOrderCreatedQueue())
            .to(ordersExchange())
            .with(ROUTING_ORDER_CREATED);
    }

    @Bean
    Binding bindStockReservedToProduct() {
        return BindingBuilder.bind(productStockReservedQueue())
            .to(ordersExchange())
            .with(ROUTING_STOCK_RESERVED);
    }

    @Bean
    Binding bindStockRejectedToProduct() {
        return BindingBuilder.bind(productStockRejectedQueue())
            .to(ordersExchange())
            .with(ROUTING_STOCK_REJECTED);
    }


    @Bean
    Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter conv) {
        RabbitTemplate tpl = new RabbitTemplate(cf);
        tpl.setMessageConverter(conv);
        return tpl;
    }
}