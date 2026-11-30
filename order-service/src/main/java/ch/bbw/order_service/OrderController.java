package ch.bbw.order_service;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderSagaOrchestrator orchestrator;
    private final OrderRepository repository;

    public OrderController(OrderSagaOrchestrator orchestrator, OrderRepository repository) {
        this.orchestrator = orchestrator;
        this.repository = repository;
    }

    public record CreateOrderRequest(String itemId, int quantity, double amount) {}

    @PostMapping
    public OrderEntity createOrder(@RequestBody CreateOrderRequest req) {
        return orchestrator.executeOrderSaga(req.itemId(), req.quantity(), req.amount());
    }

    @GetMapping
    public List<OrderEntity> getAllOrders() {
        return repository.findAll();
    }
}