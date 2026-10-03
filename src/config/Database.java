package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    // Menghubungkan ke database 'inventaris2' di XAMPP
    private static final String URL = "jdbc:mysql://localhost:3306/inventaris2";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 
    private static Connection connection;

    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Koneksi ke database inventaris2 Berhasil!");
            } catch (ClassNotFoundException | SQLException e) {
                System.err.println("Koneksi Gagal: " + e.getMessage());
            }
        }
        return connection;
    }
}