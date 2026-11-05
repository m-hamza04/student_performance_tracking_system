package com.studentperformance.service;

import com.studentperformance.dao.UserDAO;
import com.studentperformance.model.User;
import com.studentperformance.util.PasswordUtil;

/**
 * Service handling user authentication and login verification.
 * Layer: Service
 */
public class LoginService {

    private final UserDAO userDAO;

    public LoginService() {
        this.userDAO = new UserDAO();
    }

    public LoginService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Authenticates a user with email and raw password.
     *
     * @param email user email address
     * @param password raw password input
     * @return User object if credentials are valid, null otherwise
     */
    public User login(String email, String password) {
        if (email == null || password == null || email.trim().isEmpty() || password.isEmpty()) {
            return null;
        }

        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            return null;
        }

        String hashedInput = PasswordUtil.hashPassword(password);
        if (hashedInput.equalsIgnoreCase(user.getPasswordHash())) {
            return user;
        }

        return null;
    }
}
