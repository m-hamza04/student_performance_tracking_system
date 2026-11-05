package com.studentperformance.observer;

import com.studentperformance.model.Alert;

/**
 * Observer interface for reacting to new early warning alerts.
 * Layer: Observer / Pattern: Observer
 */
public interface AlertObserver {

    /**
     * Called when a new early warning alert has been raised.
     *
     * @param alert the generated Alert object
     */
    void onAlertCreated(Alert alert);
}
