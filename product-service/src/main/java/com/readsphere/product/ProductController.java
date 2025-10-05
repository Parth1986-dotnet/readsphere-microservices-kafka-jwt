package com.readsphere.product;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductRepository repo;
  public ProductController(ProductRepository repo) { this.repo = repo; }

  @GetMapping public List<Product> all() { return repo.findAll(); }

  @PostMapping public Product create(@RequestBody Product p) { return repo.save(p); }

  @GetMapping("/stock/{sku}")
  public ResponseEntity<StockResponse> checkStock(@PathVariable String sku, @RequestParam int qty){
    var p = repo.findBySku(sku).orElse(null);
    boolean ok = p != null && p.getStock() != null && p.getStock() >= qty;
    return ResponseEntity.ok(new StockResponse(sku, ok, p==null?0:p.getStock()));
  }

  public record StockResponse(String sku, boolean available, int availableQty) {}
}
