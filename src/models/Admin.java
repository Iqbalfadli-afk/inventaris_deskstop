package models;

public class Admin extends User {
    public Admin(String idUser, String username, String password) {
        super(idUser, username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}