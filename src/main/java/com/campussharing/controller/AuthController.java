package com.campussharing.controller;

import com.campussharing.SessionManager;
import com.campussharing.dao.UserDAO;
import com.campussharing.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Controller for authentication operations (Login, Register).
 */
public class AuthController {
    
    private final UserDAO userDAO;

    public AuthController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user.
     * @return null if successful, error message otherwise.
     */
    public String register(String name, String email, String password, String studentId, String phoneNumber, String whatsappNumber) {
        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            studentId == null || studentId.trim().isEmpty() ||
            phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return "Required fields missing (Name, Email, Password, Student ID, Phone).";
        }

        if (userDAO.emailExists(email)) {
            return "Email is already registered.";
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        User user = new User(0, name, email, hashedPassword, studentId, phoneNumber, whatsappNumber, null);
        if (userDAO.register(user)) {
            return null; // Success
        } else {
            return "Registration failed due to a database error.";
        }
    }

    /**
     * Authenticates a user and starts a session.
     * @return null if successful, error message otherwise.
     */
    public String login(String email, String password) {
        if (email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return "Email and password are required.";
        }

        Optional<User> optionalUser = userDAO.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (BCrypt.checkpw(password, user.getPassword())) {
                SessionManager.getInstance().login(user);
                return null; // Success
            }
        }
        return "Invalid email or password.";
    }
    
    public void logout() {
        SessionManager.getInstance().logout();
    }
}
