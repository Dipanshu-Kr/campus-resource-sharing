package com.campussharing.controller;

import com.campussharing.dao.ResourceDAO;
import com.campussharing.model.Resource;

import java.util.List;

/**
 * Controller for resource operations.
 */
public class ResourceController {

    private final ResourceDAO resourceDAO;

    public ResourceController() {
        this.resourceDAO = new ResourceDAO();
    }

    public String addResource(String title, String description, String category, String condition, int ownerId) {
        if (title == null || title.trim().isEmpty() ||
            category == null || category.trim().isEmpty() ||
            condition == null || condition.trim().isEmpty()) {
            return "Title, category, and condition are required.";
        }

        Resource resource = new Resource(0, title, description, category, condition, true, ownerId, null, null);
        if (resourceDAO.create(resource)) {
            return null; // Success
        }
        return "Failed to add resource.";
    }

    public String updateResource(int id, String title, String description, String category, String condition, boolean availability, int ownerId) {
        if (title == null || title.trim().isEmpty() ||
            category == null || category.trim().isEmpty() ||
            condition == null || condition.trim().isEmpty()) {
            return "Title, category, and condition are required.";
        }

        Resource resource = new Resource(id, title, description, category, condition, availability, ownerId, null, null);
        if (resourceDAO.update(resource)) {
            return null; // Success
        }
        return "Failed to update resource. Are you the owner?";
    }

    public String deleteResource(int resourceId, int ownerId) {
        if (resourceDAO.delete(resourceId, ownerId)) {
            return null;
        }
        return "Failed to delete resource.";
    }

    public List<Resource> getAvailableResources() {
        return resourceDAO.findAllAvailable();
    }

    public List<Resource> getMyResources(int ownerId) {
        return resourceDAO.findByOwnerId(ownerId);
    }

    public List<Resource> searchResources(String query, String category) {
        return resourceDAO.searchAvailable(query, category);
    }
}
