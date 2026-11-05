package com.studentperformance.service;

import com.studentperformance.dao.TeacherDAO;
import com.studentperformance.model.Teacher;
import com.studentperformance.util.PasswordUtil;

import java.util.List;

/**
 * Service managing teacher profiles.
 * Layer: Service
 */
public class TeacherService {

    private final TeacherDAO teacherDAO;

    public TeacherService() {
        this.teacherDAO = new TeacherDAO();
    }

    public TeacherService(TeacherDAO teacherDAO) {
        this.teacherDAO = teacherDAO;
    }

    public Teacher getTeacherById(int id) {
        return teacherDAO.findById(id);
    }

    public List<Teacher> getAllTeachers() {
        return teacherDAO.findAll();
    }

    public void addTeacher(Teacher teacher) {
        if (teacher == null) {
            return;
        }
        if (teacher.getPasswordHash() != null && !teacher.getPasswordHash().isEmpty()) {
            teacher.setPasswordHash(PasswordUtil.hashPassword(teacher.getPasswordHash()));
        } else {
            teacher.setPasswordHash(PasswordUtil.hashPassword("teacher123"));
        }
        teacherDAO.save(teacher);
    }

    public void updateTeacher(Teacher teacher) {
        if (teacher != null) {
            teacherDAO.update(teacher);
        }
    }

    public void deleteTeacher(int id) {
        teacherDAO.delete(id);
    }
}
