package com.campussharing.controller;

import com.campussharing.dao.BorrowRequestDAO;
import com.campussharing.dao.ResourceDAO;
import com.campussharing.model.BorrowRequest;

import java.util.List;

/**
 * Controller for borrowing operations.
 */
public class BorrowController {

    private final BorrowRequestDAO borrowRequestDAO;
    private final ResourceDAO resourceDAO;

    public BorrowController() {
        this.borrowRequestDAO = new BorrowRequestDAO();
        this.resourceDAO = new ResourceDAO();
    }

    public String requestBorrow(int resourceId, int borrowerId) {
        BorrowRequest request = new BorrowRequest(0, resourceId, borrowerId, BorrowRequest.Status.PENDING.name(), null);
        if (borrowRequestDAO.create(request)) {
            return null;
        }
        return "Failed to submit request.";
    }

    public String acceptRequest(int requestId, int resourceId) {
        // Accept the request
        if (borrowRequestDAO.updateStatus(requestId, BorrowRequest.Status.APPROVED.name())) {
            // Mark resource as unavailable
            resourceDAO.claimResource(resourceId, false);
            return null;
        }
        return "Failed to accept request.";
    }

    public String rejectRequest(int requestId) {
        if (borrowRequestDAO.updateStatus(requestId, BorrowRequest.Status.REJECTED.name())) {
            return null;
        }
        return "Failed to reject request.";
    }
    
    public String returnResource(int requestId, int resourceId) {
        if (borrowRequestDAO.updateStatus(requestId, BorrowRequest.Status.RETURNED.name())) {
            resourceDAO.claimResource(resourceId, true);
            return null;
        }
        return "Failed to process return.";
    }

    public List<BorrowRequest> getMyRequests(int borrowerId) {
        return borrowRequestDAO.findByBorrowerId(borrowerId);
    }

    public List<BorrowRequest> getIncomingRequests(int ownerId) {
        return borrowRequestDAO.findIncomingRequestsForOwner(ownerId);
    }
}
