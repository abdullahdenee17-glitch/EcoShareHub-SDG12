package model;

public interface Schedulable {
    /**
     * Computes a priority score (higher = more urgent to redistribute).
     */
    double calculateUrgencyScore();

    /**
     * Returns whether the item is still safe and eligible for redistribution.
     */
    boolean isEligibleForDispatch();
}
