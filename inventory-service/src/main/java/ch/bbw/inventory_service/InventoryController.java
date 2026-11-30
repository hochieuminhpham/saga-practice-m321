package ch.bbw.inventory_service;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryRepository repository;

    public InventoryController(InventoryRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initData() {
        repository.save(new InventoryItem("item-1", 10));
    }

    public record StockRequest(String itemId, int quantity) {}

    @GetMapping("/{itemId}")
    public InventoryItem getStock(@PathVariable String itemId) {
        return repository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    @PostMapping("/reserve")
    public InventoryItem reserve(@RequestBody StockRequest req) {
        InventoryItem item = getStock(req.itemId());
        if (item.getStock() < req.quantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        }
        item.setStock(item.getStock() - req.quantity());
        return repository.save(item);
    }

    @PostMapping("/release")
    public InventoryItem release(@RequestBody StockRequest req) {
        InventoryItem item = getStock(req.itemId());
        item.setStock(item.getStock() + req.quantity());
        return repository.save(item);
    }
}