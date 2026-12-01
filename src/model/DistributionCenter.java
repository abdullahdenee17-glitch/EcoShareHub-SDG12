package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DistributionCenter {
    private final String centerId;
    private String name;
    private String location;
    private int capacityUnits;
    private final List<SurplusItem> storedItems;

    public DistributionCenter(String centerId, String name, String location, int capacityUnits) {
        if (centerId == null || centerId.isBlank()) {
            throw new IllegalArgumentException("Center ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Center name cannot be empty.");
        }
        if (capacityUnits <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.centerId = centerId.trim();
        this.name = name.trim();
        this.location = (location == null || location.isBlank()) ? "General Zone" : location.trim();
        this.capacityUnits = capacityUnits;
        this.storedItems = new ArrayList<>();
    }

    public int getCurrentUnits() {
        int total = 0;
        for (SurplusItem item : storedItems) {
            if ("AVAILABLE".equals(item.getStatus())) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    public int getAvailableCapacity() {
        return Math.max(0, capacityUnits - getCurrentUnits());
    }

    public boolean canAccept(int units) {
        return units > 0 && units <= getAvailableCapacity();
    }

    public boolean addItem(SurplusItem item) {
        if (item == null || !canAccept(item.getQuantity())) {
            return false;
        }
        return storedItems.add(item);
    }

    public List<SurplusItem> getStoredItems() {
        return Collections.unmodifiableList(storedItems);
    }

    public String getCenterId() {
        return centerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location != null && !location.isBlank()) {
            this.location = location.trim();
        }
    }

    public int getCapacityUnits() {
        return capacityUnits;
    }

    public void setCapacityUnits(int capacityUnits) {
        if (capacityUnits >= getCurrentUnits()) {
            this.capacityUnits = capacityUnits;
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %d/%d units used", name, location, getCurrentUnits(), capacityUnits);
    }
}
