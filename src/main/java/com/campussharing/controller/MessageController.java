package com.campussharing.controller;

import com.campussharing.dao.MessageDAO;
import com.campussharing.dao.UserDAO;
import com.campussharing.model.Message;
import com.campussharing.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for managing in-app messages.
 */
public class MessageController {

    private final MessageDAO messageDAO;
    private final UserDAO userDAO;

    public MessageController() {
        this.messageDAO = new MessageDAO();
        this.userDAO = new UserDAO();
    }

    public String sendMessage(int senderId, int receiverId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return "Message content cannot be empty.";
        }

        Message msg = new Message(0, senderId, receiverId, content, null);
        if (messageDAO.sendMessage(msg)) {
            return null; // Success
        }
        return "Failed to send message.";
    }

    public List<Message> getChatHistory(int userA, int userB) {
        return messageDAO.getChatHistory(userA, userB);
    }

    public List<User> getMyConversations(int userId) {
        List<Integer> otherUserIds = messageDAO.getConversations(userId);
        List<User> users = new ArrayList<>();
        for (int id : otherUserIds) {
            Optional<User> u = userDAO.findById(id);
            u.ifPresent(users::add);
        }
        return users;
    }
}
