package model;

import java.time.LocalDateTime;

public abstract class SurplusItem implements Schedulable {
    private final String itemId;
    private String name;
    private int quantity;
    private String unit;
    private final LocalDateTime listedAt;
    private String status;

    protected SurplusItem(String itemId, String name, int quantity, String unit) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.itemId = itemId.trim();
        this.name = name.trim();
        this.quantity = quantity;
        this.unit = (unit == null || unit.isBlank()) ? "units" : unit.trim();
        this.listedAt = LocalDateTime.now();
        this.status = "AVAILABLE";
    }

    public abstract String getCategory();

    public abstract double getEstimatedWasteSavedKg();

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
        if (this.quantity == 0 && "AVAILABLE".equals(this.status)) {
            this.status = "DISPATCHED";
        }
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit != null && !unit.isBlank()) {
            this.unit = unit.trim();
        }
    }

    public LocalDateTime getListedAt() {
        return listedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null && !status.isBlank()) {
            this.status = status.trim().toUpperCase();
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %d %s | Urgency: %.1f | Status: %s",
                itemId, name, getCategory(), quantity, unit, calculateUrgencyScore(), status);
    }
}
