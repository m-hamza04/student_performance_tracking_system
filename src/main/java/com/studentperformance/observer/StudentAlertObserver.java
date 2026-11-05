package com.studentperformance.observer;

import com.studentperformance.model.Alert;

/**
 * Concrete observer that notifies students when an alert is raised.
 * Layer: Observer / Pattern: Observer
 */
public class StudentAlertObserver implements AlertObserver {

    @Override
    public void onAlertCreated(Alert alert) {
        if (alert == null) {
            return;
        }
        System.out.println("[Student Notification] You have a new " + alert.getLevel()
                + " performance alert: " + alert.getMessage());
    }
}
