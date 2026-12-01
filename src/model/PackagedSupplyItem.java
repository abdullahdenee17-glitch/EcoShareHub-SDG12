package model;

import java.time.LocalDate;

public class PackagedSupplyItem extends SurplusItem {
    private LocalDate bestBeforeDate;
    private double unitWeightKg;
    private boolean fragile;

    public PackagedSupplyItem(String itemId, String name, int quantity, String unit,
                              LocalDate bestBeforeDate, double unitWeightKg, boolean fragile) {
        super(itemId, name, quantity, unit);
        if (bestBeforeDate == null) {
            throw new IllegalArgumentException("Best-before date cannot be null for packaged supplies.");
        }
        if (unitWeightKg <= 0) {
            throw new IllegalArgumentException("Unit weight must be greater than zero.");
        }
        this.bestBeforeDate = bestBeforeDate;
        this.unitWeightKg = unitWeightKg;
        this.fragile = fragile;
    }

    @Override
    public String getCategory() {
        return "Packaged Supply";
    }

    @Override
    public double getEstimatedWasteSavedKg() {
        return getQuantity() * unitWeightKg;
    }

    @Override
    public boolean isEligibleForDispatch() {
        if (!"AVAILABLE".equals(getStatus()) || getQuantity() <= 0) {
            return false;
        }
        return !LocalDate.now().isAfter(bestBeforeDate);
    }

    @Override
    public double calculateUrgencyScore() {
        if (!isEligibleForDispatch()) {
            return 0.0;
        }
        long daysLeft = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), bestBeforeDate));
        double shelfUrgency = (daysLeft <= 7) ? (55.0 - daysLeft * 4.0) : Math.max(10.0, 25.0 - (daysLeft / 10.0));
        double fragileBonus = fragile ? 5.0 : 0.0;
        return Math.min(85.0, Math.max(5.0, shelfUrgency + fragileBonus));
    }

    public LocalDate getBestBeforeDate() {
        return bestBeforeDate;
    }

    public void setBestBeforeDate(LocalDate bestBeforeDate) {
        if (bestBeforeDate != null) {
            this.bestBeforeDate = bestBeforeDate;
        }
    }

    public double getUnitWeightKg() {
        return unitWeightKg;
    }

    public void setUnitWeightKg(double unitWeightKg) {
        if (unitWeightKg > 0) {
            this.unitWeightKg = unitWeightKg;
        }
    }

    public boolean isFragile() {
        return fragile;
    }

    public void setFragile(boolean fragile) {
        this.fragile = fragile;
    }
}
