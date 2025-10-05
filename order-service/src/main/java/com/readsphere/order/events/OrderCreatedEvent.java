package com.readsphere.order.events;

public record OrderCreatedEvent(Long orderId, String sku, int qty) {}
