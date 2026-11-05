package com.studentperformance.observer;

import com.studentperformance.model.Alert;

/**
 * Concrete observer that notifies teachers when an alert is raised.
 * Layer: Observer / Pattern: Observer
 */
public class TeacherAlertObserver implements AlertObserver {

    @Override
    public void onAlertCreated(Alert alert) {
        if (alert == null) {
            return;
        }
        System.out.println("[Teacher Notification] Warning Alert generated for Student ID "
                + alert.getStudentId() + " in Course ID " + alert.getCourseId()
                + " | Level: " + alert.getLevel()
                + " | Details: " + alert.getMessage());
    }
}
