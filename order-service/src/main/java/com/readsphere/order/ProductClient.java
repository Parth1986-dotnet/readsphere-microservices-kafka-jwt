package com.readsphere.order;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductClient {
  @GetMapping("/api/products/stock/{sku}")
  StockResponse check(@PathVariable("sku") String sku, @RequestParam("qty") int qty);

  record StockResponse(String sku, boolean available, int availableQty) {}
}
