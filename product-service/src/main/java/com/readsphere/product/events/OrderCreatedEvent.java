package com.readsphere.product.events;

public record OrderCreatedEvent(Long orderId, String sku, int qty) {}
