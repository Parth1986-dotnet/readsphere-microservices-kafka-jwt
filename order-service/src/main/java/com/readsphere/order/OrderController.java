package com.readsphere.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService service;
  public OrderController(OrderService service) { this.service = service; }

  public record OrderRequest(@NotBlank String sku, @Min(1) int qty) {}
  public record OrderResponse(Long id, String status) {}

  @PostMapping
  public ResponseEntity<OrderResponse> place(@RequestBody OrderRequest req) {
    var o = service.place(req.sku(), req.qty());
    return ResponseEntity.ok(new OrderResponse(o.getId(), o.getStatus()));
  }
}
