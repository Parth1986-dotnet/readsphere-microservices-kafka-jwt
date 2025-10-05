package com.readsphere.order;

import com.readsphere.order.events.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  private final OrderRepository repo;
  private final ProductClient productClient;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  public OrderService(OrderRepository repo, ProductClient productClient, KafkaTemplate<String, Object> kafkaTemplate) {
    this.repo = repo; this.productClient = productClient; this.kafkaTemplate = kafkaTemplate;
  }

  @Transactional
  public OrderEntity place(String sku, int qty) {
    var stock = productClient.check(sku, qty);
    var order = OrderEntity.builder().sku(sku).qty(qty)
        .status(stock.available() ? "CREATED" : "REJECTED").build();
    var saved = repo.save(order);

    if ("CREATED".equals(saved.getStatus())) {
      var event = new OrderCreatedEvent(saved.getId(), sku, qty);
      kafkaTemplate.send("order.events", String.valueOf(saved.getId()), event);
    }
    return saved;
  }
}
