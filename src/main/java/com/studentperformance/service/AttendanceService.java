package com.studentperformance.service;

import com.studentperformance.dao.AttendanceDAO;
import com.studentperformance.model.Attendance;

import java.util.List;

/**
 * Service managing attendance records and calculating attendance rates.
 * Layer: Service
 */
public class AttendanceService {

    private final AttendanceDAO attendanceDAO;

    public AttendanceService() {
        this.attendanceDAO = new AttendanceDAO();
    }

    public AttendanceService(AttendanceDAO attendanceDAO) {
        this.attendanceDAO = attendanceDAO;
    }

    public void markAttendance(Attendance attendance) {
        if (attendance == null) {
            return;
        }

        Attendance existing = attendanceDAO.findByEnrollmentIdAndDate(
                attendance.getEnrollmentId(), attendance.getClassDate());

        if (existing != null) {
            existing.setStatus(attendance.getStatus());
            attendanceDAO.update(existing);
        } else {
            attendanceDAO.save(attendance);
        }
    }

    public void updateAttendance(Attendance attendance) {
        if (attendance != null) {
            attendanceDAO.update(attendance);
        }
    }

    public List<Attendance> getAttendanceByEnrollmentId(int enrollmentId) {
        return attendanceDAO.findByEnrollmentId(enrollmentId);
    }

    public Attendance getAttendanceByEnrollmentIdAndDate(int enrollmentId, String date) {
        return attendanceDAO.findByEnrollmentIdAndDate(enrollmentId, date);
    }

    public double calculateAttendancePercentage(int enrollmentId) {
        int total = attendanceDAO.countByEnrollmentId(enrollmentId);
        if (total == 0) {
            return 100.0;
        }
        int present = attendanceDAO.countByEnrollmentIdAndStatus(enrollmentId, "PRESENT");
        return (present * 100.0) / total;
    }
}
