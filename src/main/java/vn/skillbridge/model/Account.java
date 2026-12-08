package vn.skillbridge.model;

public class Account {
    private int id; private String email, passwordHash, role, status;
    public int getId() { return id; } public void setId(int v) { id = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getPasswordHash() { return passwordHash; } public void setPasswordHash(String v) { passwordHash = v; }
    public String getRole() { return role; } public void setRole(String v) { role = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
}
