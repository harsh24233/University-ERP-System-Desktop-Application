package edu.univ.erp.domain;

public class User {
    private int userId;
    private String username;
    private Role role;
    private String status;
    private String fullName;

    public User(int userId, String username, Role role, String status) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.status = status;
    }

    //getters
    public int getUserId() {
        return userId;
    }
    public String getUsername() {
        return username;
    }
    public Role getRole() {
        return role;
    }
    public String getStatus() {
        return status;
    }
    public String getFullName() {
        return fullName;
    }
    //setters
    public void setUserId(int userId) {
        this.userId = userId;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    @Override
    public String toString() {
        return "User{" + "userId=" + userId + ", username='" + username + '\'' + ", fullName='" + fullName + '\'' + ", role=" + role + ", status='" + status + '\'' + '}';
    }
}