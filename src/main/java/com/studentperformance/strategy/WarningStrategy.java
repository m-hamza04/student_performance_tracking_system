package com.studentperformance.strategy;

import com.studentperformance.model.Alert;
import com.studentperformance.model.Course;
import com.studentperformance.model.Student;

/**
 * Strategy interface for checking if a student is at risk in a course.
 * Layer: Strategy / Pattern: Strategy
 */
public interface WarningStrategy {

    /**
     * Checks if a student is at risk for a given course.
     *
     * @param student the student to evaluate
     * @param course the course context
     * @return Alert if rule conditions are triggered, otherwise null
     */
    Alert check(Student student, Course course);
}
