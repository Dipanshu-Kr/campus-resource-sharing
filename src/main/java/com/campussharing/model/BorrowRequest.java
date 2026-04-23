package com.campussharing.model;

/**
 * Represents a borrow request made by a student for a resource.
 */
public class BorrowRequest {

    public enum Status { PENDING, APPROVED, REJECTED, RETURNED }

    private int id;
    private int resourceId;
    private int borrowerId;
    private String status;
    private String requestDate;

    // Populated via JOIN queries for display
    private String resourceTitle;
    private String borrowerName;
    private String borrowerEmail;
    private String ownerName;

    public BorrowRequest() {}

    public BorrowRequest(int id, int resourceId, int borrowerId,
                         String status, String requestDate) {
        this.id = id;
        this.resourceId = resourceId;
        this.borrowerId = borrowerId;
        this.status = status;
        this.requestDate = requestDate;
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public int getResourceId()         { return resourceId; }
    public int getBorrowerId()         { return borrowerId; }
    public String getStatus()          { return status; }
    public String getRequestDate()     { return requestDate; }
    public String getResourceTitle()   { return resourceTitle; }
    public String getBorrowerName()    { return borrowerName; }
    public String getBorrowerEmail()   { return borrowerEmail; }
    public String getOwnerName()       { return ownerName; }

    // ── Setters ────────────────────────────────────────────────────────────────
    public void setId(int id)                          { this.id = id; }
    public void setResourceId(int resourceId)          { this.resourceId = resourceId; }
    public void setBorrowerId(int borrowerId)          { this.borrowerId = borrowerId; }
    public void setStatus(String status)               { this.status = status; }
    public void setRequestDate(String requestDate)     { this.requestDate = requestDate; }
    public void setResourceTitle(String resourceTitle) { this.resourceTitle = resourceTitle; }
    public void setBorrowerName(String borrowerName)   { this.borrowerName = borrowerName; }
    public void setBorrowerEmail(String borrowerEmail) { this.borrowerEmail = borrowerEmail; }
    public void setOwnerName(String ownerName)         { this.ownerName = ownerName; }

    @Override
    public String toString() {
        return "BorrowRequest{id=" + id + ", resourceId=" + resourceId
                + ", borrowerId=" + borrowerId + ", status='" + status + "'}";
    }
}
