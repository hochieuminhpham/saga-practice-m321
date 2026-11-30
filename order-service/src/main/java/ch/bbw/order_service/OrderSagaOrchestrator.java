package ch.bbw.order_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OrderSagaOrchestrator {

    private final OrderRepository orderRepository;
    private final RestClient restClient;
    private final String inventoryUrl;
    private final String paymentUrl;

    public OrderSagaOrchestrator(
            OrderRepository orderRepository,
            @Value("${inventory.service.url}") String inventoryUrl,
            @Value("${payment.service.url}") String paymentUrl) {
        this.orderRepository = orderRepository;
        this.restClient = RestClient.create();
        this.inventoryUrl = inventoryUrl;
        this.paymentUrl = paymentUrl;
    }

    record StockRequest(String itemId, int quantity) {}
    record PaymentRequest(Long orderId, double amount) {}

    public OrderEntity executeOrderSaga(String itemId, int quantity, double amount) {
        OrderEntity order = orderRepository.save(new OrderEntity(itemId, quantity, amount, "PENDING"));
        boolean inventoryReserved = false;

        try {
            restClient.post()
                    .uri(inventoryUrl + "/inventory/reserve")
                    .body(new StockRequest(itemId, quantity))
                    .retrieve()
                    .toBodilessEntity();
            inventoryReserved = true;

            // Step 3: Process Payment
            restClient.post()
                    .uri(paymentUrl + "/payments")
                    .body(new PaymentRequest(order.getId(), amount))
                    .retrieve()
                    .toBodilessEntity();

            order.setStatus("COMPLETED");
            return orderRepository.save(order);

        } catch (Exception e) {

            if (inventoryReserved) {
                restClient.post()
                        .uri(inventoryUrl + "/inventory/release")
                        .body(new StockRequest(itemId, quantity))
                        .retrieve()
                        .toBodilessEntity();
            }

            order.setStatus("CANCELLED");
            return orderRepository.save(order);
        }
    }
}