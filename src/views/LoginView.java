package views;

import controllers.AuthController;
import models.User;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private AuthController authController;

    public LoginView() {
        authController = new AuthController();

        setTitle("Login Sistem Inventaris 2");
        setSize(350, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(30, 30, 80, 25);
        add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(120, 30, 150, 25);
        add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(30, 65, 80, 25);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(120, 65, 150, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(120, 110, 80, 25);
        add(btnLogin);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());
                
                // Memanggil controller untuk mengecek ke database MySQL
                User userTerlogin = authController.login(username, password);
                
                if(userTerlogin != null) {
                    JOptionPane.showMessageDialog(null, "Login Berhasil! Role Anda: " + userTerlogin.getRole());
    
                    // MEMBUKA DASHBOARD UTAMA
                    MainFrame dashboard = new MainFrame(userTerlogin);
                    dashboard.setVisible(true);
    
                    dispose(); // Menutup window login
                } else {
                    JOptionPane.showMessageDialog(null, "Username atau Password Salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}