package models;

/**
 * User model — represents a row in the users table.
 * Role is one of: ADMIN, TEACHER, STUDENT
 */
public class User {

    private int    userId;
    private String name;
    private String email;
    private String password;
    private String role;
    private String createdAt;

    public User() {}

    public User(int userId, String name, String email, String role) {
        this.userId = userId;
        this.name   = name;
        this.email  = email;
        this.role   = role;
    }

    // --- Getters & Setters ---

    public int    getUserId()   { return userId; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }
    public String getCreatedAt(){ return createdAt; }

    public void setUserId(int userId)       { this.userId = userId; }
    public void setName(String name)        { this.name = name; }
    public void setEmail(String email)      { this.email = email; }
    public void setPassword(String pass)    { this.password = pass; }
    public void setRole(String role)        { this.role = role; }
    public void setCreatedAt(String date)   { this.createdAt = date; }

    // Convenience checks
    public boolean isAdmin()   { return "ADMIN".equals(role); }
    public boolean isTeacher() { return "TEACHER".equals(role); }
    public boolean isStudent() { return "STUDENT".equals(role); }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}
