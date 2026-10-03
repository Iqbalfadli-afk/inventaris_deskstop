package models;

public class Staff extends User {
    public Staff(String idUser, String username, String password) {
        super(idUser, username, password);
    }

    @Override
    public String getRole() {
        return "STAFF";
    }
}