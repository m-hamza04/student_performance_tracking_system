package com.studentperformance.service;

import com.studentperformance.dao.AssessmentDAO;
import com.studentperformance.dao.CourseDAO;
import com.studentperformance.dao.EnrollmentDAO;
import com.studentperformance.model.Assessment;
import com.studentperformance.model.Course;
import com.studentperformance.model.Enrollment;

import java.util.List;

/**
 * Service managing courses, assessments, and course enrollments.
 * Layer: Service
 */
public class CourseService {

    private final CourseDAO courseDAO;
    private final AssessmentDAO assessmentDAO;
    private final EnrollmentDAO enrollmentDAO;

    public CourseService() {
        this.courseDAO = new CourseDAO();
        this.assessmentDAO = new AssessmentDAO();
        this.enrollmentDAO = new EnrollmentDAO();
    }

    public CourseService(CourseDAO courseDAO, AssessmentDAO assessmentDAO, EnrollmentDAO enrollmentDAO) {
        this.courseDAO = courseDAO;
        this.assessmentDAO = assessmentDAO;
        this.enrollmentDAO = enrollmentDAO;
    }

    public Course getCourseById(int id) {
        return courseDAO.findById(id);
    }

    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }

    public List<Course> getCoursesByTeacherId(int teacherId) {
        return courseDAO.findByTeacherId(teacherId);
    }

    public void addCourse(Course course) {
        if (course != null) {
            courseDAO.save(course);
        }
    }

    public void updateCourse(Course course) {
        if (course != null) {
            courseDAO.update(course);
        }
    }

    public void deleteCourse(int id) {
        courseDAO.delete(id);
    }

    public List<Assessment> getAssessmentsByCourseId(int courseId) {
        return assessmentDAO.findByCourseId(courseId);
    }

    public void addAssessment(Assessment assessment) {
        if (assessment != null) {
            assessmentDAO.save(assessment);
        }
    }

    public void updateAssessment(Assessment assessment) {
        if (assessment != null) {
            assessmentDAO.update(assessment);
        }
    }

    public void deleteAssessment(int id) {
        assessmentDAO.delete(id);
    }

    public List<Enrollment> getEnrollmentsByCourseId(int courseId) {
        return enrollmentDAO.findByCourseId(courseId);
    }
}
