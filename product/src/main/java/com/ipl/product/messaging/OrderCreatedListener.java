package com.ipl.product.messaging;

import com.ipl.product.domain.Product;
import com.ipl.product.messaging.events.OrderCreatedEvent;
import com.ipl.product.messaging.events.StockRejectedEvent;
import com.ipl.product.messaging.events.StockReservedEvent;
import com.ipl.product.service.ProductService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderCreatedListener {
    private final ProductService productService;
    private final StockReservedEventPublisher stockReservedEventPublisher;
    private final StockRejectedEventPublisher stockRejectedEventPublisher;

    public OrderCreatedListener(ProductService productService, StockReservedEventPublisher stockReservedEventPublisher,
                                StockRejectedEventPublisher stockRejectedEventPublisher) {
        this.productService = productService;
        this.stockReservedEventPublisher = stockReservedEventPublisher;
        this.stockRejectedEventPublisher = stockRejectedEventPublisher;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PRODUCT_ORDER_CREATED)
    public void onOrderCreated(OrderCreatedEvent event) {
        System.out.println("[ProductService] Received OrderCreatedEvent orderId="
            + event.orderId + " items="
            + (event.items != null ? event.items.size() : 0));

        // Stop here for now – add stock reservation logic
        if (event.items != null) {
            boolean checked = true;
            try {
                this.productService.reserveAll(event.items);
            } catch (Exception e) {
                checked = false;
                System.out.println(e.getMessage());
                // publish stock rejected
                StockRejectedEvent stockRejectedEvent = new StockRejectedEvent(event.orderId);
                this.stockRejectedEventPublisher.publishStockRejected(stockRejectedEvent);
            }

            if (checked) {
                // publish stock reserved
                List<StockReservedEvent.Item> detailsItems = new ArrayList<>();
                Product p;
                for (OrderCreatedEvent.Item item : event.items) {
                    p = this.productService.get(item.productId);
                    detailsItems.add(new StockReservedEvent.Item(p.getId(), p.getName(), p.getPrice(), item.quantity));
                }
                StockReservedEvent stockEvent = new StockReservedEvent(event.orderId, detailsItems);
                stockReservedEventPublisher.publishStockReserved(stockEvent);
            }
        }

    }
}