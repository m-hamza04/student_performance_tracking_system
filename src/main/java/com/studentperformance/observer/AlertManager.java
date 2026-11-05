package com.studentperformance.observer;

import com.studentperformance.model.Alert;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject manager that maintains and notifies registered alert observers.
 * Layer: Observer / Pattern: Observer (Subject)
 */
public class AlertManager {

    private final List<AlertObserver> observers;

    public AlertManager() {
        this.observers = new ArrayList<AlertObserver>();
    }

    public void addObserver(AlertObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(AlertObserver observer) {
        if (observer != null) {
            observers.remove(observer);
        }
    }

    public void notifyObservers(Alert alert) {
        if (alert == null) {
            return;
        }
        for (AlertObserver observer : observers) {
            try {
                observer.onAlertCreated(alert);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }

    public List<AlertObserver> getObservers() {
        return observers;
    }
}
