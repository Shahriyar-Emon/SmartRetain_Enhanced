public class UserAccount {

    private String name;
    private String phone;
    private String username;
    private String salt;
    private String passwordHash;
    private String role;

    public UserAccount(String name, String phone, String username,
                       String salt, String passwordHash, String role) {

        this.name = name;
        this.phone = phone;
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getUsername() {
        return username;
    }

    public String getSalt() {
        return salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}