package com.campussharing.model;

/**
 * Represents a registered student user.
 */
public class User {

    private int id;
    private String name;
    private String email;
    private String password;   // stored as bcrypt hash
    private String studentId;
    private String phoneNumber;
    private String whatsappNumber;
    private String createdAt;

    public User() {}

    public User(int id, String name, String email, String password, String studentId, String phoneNumber, String whatsappNumber, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.studentId = studentId;
        this.phoneNumber = phoneNumber;
        this.whatsappNumber = whatsappNumber;
        this.createdAt = createdAt;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int getId()              { return id; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getPassword()     { return password; }
    public String getStudentId()    { return studentId; }
    public String getPhoneNumber()    { return phoneNumber; }
    public String getWhatsappNumber() { return whatsappNumber; }
    public String getCreatedAt()    { return createdAt; }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setName(String name)                { this.name = name; }
    public void setEmail(String email)              { this.email = email; }
    public void setPassword(String password)        { this.password = password; }
    public void setStudentId(String studentId)      { this.studentId = studentId; }
    public void setPhoneNumber(String phoneNumber)    { this.phoneNumber = phoneNumber; }
    public void setWhatsappNumber(String whatsappNumber) { this.whatsappNumber = whatsappNumber; }
    public void setCreatedAt(String createdAt)      { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email + "'}";
    }
}
