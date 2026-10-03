package models;

public abstract class User {
    private String idUser;
    private String username;
    private String password;

    public User(String idUser, String username, String password) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getIdUser() { return idUser; }

    // Polimorfisme
    public abstract String getRole();
}