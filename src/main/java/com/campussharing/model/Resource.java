package com.campussharing.model;

/**
 * Represents a sharable campus resource (book, gadget, electronics, etc.).
 */
public class Resource {

    public enum Category { TEXTBOOKS, GADGETS, ELECTRONICS, OTHER }
    public enum Condition { EXCELLENT, GOOD, FAIR, POOR }

    private int id;
    private String title;
    private String description;
    private String category;
    private String condition;
    private boolean available;
    private int ownerId;
    private String ownerName;   // populated via JOIN queries
    private String createdAt;

    public Resource() {}

    public Resource(int id, String title, String description,
                    String category, String condition,
                    boolean available, int ownerId, String ownerName, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.condition = condition;
        this.available = available;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public int getId()              { return id; }
    public String getTitle()        { return title; }
    public String getDescription()  { return description; }
    public String getCategory()     { return category; }
    public String getCondition()    { return condition; }
    public boolean isAvailable()    { return available; }
    public int getOwnerId()         { return ownerId; }
    public String getOwnerName()    { return ownerName; }
    public String getCreatedAt()    { return createdAt; }

    // ── Setters ────────────────────────────────────────────────────────────────
    public void setId(int id)                    { this.id = id; }
    public void setTitle(String title)           { this.title = title; }
    public void setDescription(String desc)      { this.description = desc; }
    public void setCategory(String category)     { this.category = category; }
    public void setCondition(String condition)   { this.condition = condition; }
    public void setAvailable(boolean available)  { this.available = available; }
    public void setOwnerId(int ownerId)          { this.ownerId = ownerId; }
    public void setOwnerName(String ownerName)   { this.ownerName = ownerName; }
    public void setCreatedAt(String createdAt)   { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Resource{id=" + id + ", title='" + title + "', category='" + category + "'}";
    }
}
