package ch.bbw.inventory_service;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class InventoryItem {

    @Id
    private String itemId;
    private int stock;

    public InventoryItem() {}

    public InventoryItem(String itemId, int stock) {
        this.itemId = itemId;
        this.stock = stock;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}