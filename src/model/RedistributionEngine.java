package service;

import model.DistributionCenter;
import model.SurplusItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class RedistributionEngine {
    private final List<SurplusItem> items;
    private final List<DistributionCenter> centers;
    private double totalWasteSavedKg;
    private int totalDispatchesCompleted;

    public RedistributionEngine() {
        this.items = new ArrayList<>();
        this.centers = new ArrayList<>();
        this.totalWasteSavedKg = 0.0;
        this.totalDispatchesCompleted = 0;
    }

    public void addItem(SurplusItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }

    public void addCenter(DistributionCenter center) {
        if (center == null) {
            throw new IllegalArgumentException("Distribution center cannot be null.");
        }
        centers.add(center);
    }

    public List<SurplusItem> getPrioritizedItems() {
        List<SurplusItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingDouble(SurplusItem::calculateUrgencyScore).reversed());
        return Collections.unmodifiableList(sorted);
    }

    public boolean dispatchItem(String itemId, String centerId, int dispatchQty) {
        SurplusItem targetItem = findItemById(itemId);
        DistributionCenter targetCenter = findCenterById(centerId);

        if (targetItem == null || targetCenter == null) {
            return false;
        }
        if (!targetItem.isEligibleForDispatch() || dispatchQty <= 0 || dispatchQty > targetItem.getQuantity()) {
            return false;
        }
        if (!targetCenter.canAccept(dispatchQty)) {
            return false;
        }

        double unitWeight = targetItem.getEstimatedWasteSavedKg() / targetItem.getQuantity();
        int remainingQty = targetItem.getQuantity() - dispatchQty;
        targetItem.setQuantity(remainingQty);
        if (remainingQty == 0) {
            targetItem.setStatus("DISPATCHED");
        }

        totalWasteSavedKg += (dispatchQty * unitWeight);
        totalDispatchesCompleted++;
        return true;
    }

    public SurplusItem findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (SurplusItem item : items) {
            if (item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }
        return null;
    }

    public DistributionCenter findCenterById(String centerId) {
        if (centerId == null) {
            return null;
        }
        for (DistributionCenter center : centers) {
            if (center.getCenterId().equalsIgnoreCase(centerId.trim())) {
                return center;
            }
        }
        return null;
    }

    public List<SurplusItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<DistributionCenter> getCenters() {
        return Collections.unmodifiableList(centers);
    }

    public double getTotalWasteSavedKg() {
        return totalWasteSavedKg;
    }

    public int getTotalDispatchesCompleted() {
        return totalDispatchesCompleted;
    }
}
