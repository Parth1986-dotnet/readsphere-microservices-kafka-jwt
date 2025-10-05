package com.readsphere.product.kafka;

import com.readsphere.product.ProductRepository;
import com.readsphere.product.events.OrderCreatedEvent;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderEventsListener {
  private static final Log log = LogFactory.getLog(OrderEventsListener.class);
  private final ProductRepository repo;

  public OrderEventsListener(ProductRepository repo) { this.repo = repo; }

  @KafkaListener(topics = "${orders.topic.name:order.events}", groupId = "product-service")
  @Transactional
  public void onOrderCreated(OrderCreatedEvent event) {
    log.info("Received ORDER_CREATED: " + event);
    repo.findBySku(event.sku()).ifPresent(p -> {
      int current = p.getStock() != null ? p.getStock() : 0;
      int next = Math.max(0, current - event.qty());
      p.setStock(next);
      repo.save(p);
    });
  }
}
