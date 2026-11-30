package ch.bbw.order_service;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String itemId;
    private int quantity;
    private double amount;
    private String status; // PENDING, COMPLETED, CANCELLED

    public OrderEntity() {}

    public OrderEntity(String itemId, int quantity, double amount, String status) {
        this.itemId = itemId;
        this.quantity = quantity;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getItemId() { return itemId; }
    public int getQuantity() { return quantity; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}