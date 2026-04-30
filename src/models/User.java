package models;

public class User {
    private int    userId;
    private String name;
    private String email;
    private String password;
    private String role;
    private int    isFirstLogin;      // 1 = must change password, 0 = normal
    private String securityQuestion;
    private String securityAnswer;
    private String createdAt;

    public User() {}

    public User(int userId, String name, String email, String role) {
        this.userId = userId;
        this.name   = name;
        this.email  = email;
        this.role   = role;
    }

    public int    getUserId()          { return userId; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public String getPassword()        { return password; }
    public String getRole()            { return role; }
    public int    getIsFirstLogin()    { return isFirstLogin; }
    public String getSecurityQuestion(){ return securityQuestion; }
    public String getSecurityAnswer()  { return securityAnswer; }
    public String getCreatedAt()       { return createdAt; }

    public void setUserId(int id)              { this.userId = id; }
    public void setName(String name)           { this.name = name; }
    public void setEmail(String email)         { this.email = email; }
    public void setPassword(String pass)       { this.password = pass; }
    public void setRole(String role)           { this.role = role; }
    public void setIsFirstLogin(int v)         { this.isFirstLogin = v; }
    public void setSecurityQuestion(String q)  { this.securityQuestion = q; }
    public void setSecurityAnswer(String a)    { this.securityAnswer = a; }
    public void setCreatedAt(String date)      { this.createdAt = date; }

    public boolean isAdmin()       { return "ADMIN".equals(role); }
    public boolean isTeacher()     { return "TEACHER".equals(role); }
    public boolean isStudent()     { return "STUDENT".equals(role); }
    public boolean isFirstLogin()  { return isFirstLogin == 1; }

    @Override
    public String toString() { return name + " (" + role + ")"; }
}
