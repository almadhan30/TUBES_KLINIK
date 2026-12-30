package view;

import javax.swing.*;
import java.awt.*;
import dao.UserDaoJdbc;
import model.User;
import java.sql.SQLException;

public class LoginView extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginView() {
        setTitle("Login - Klinik Pratama");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("KLINIK PRATAMA");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBounds(90, 30, 250, 35);
        panel.add(lblTitle);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setBounds(50, 100, 100, 25);
        panel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(50, 125, 290, 30);
        panel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(50, 170, 100, 25);
        panel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(50, 195, 290, 30);
        panel.add(txtPassword);

        btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(50, 250, 290, 35);
        panel.add(btnLogin);

        btnLogin.addActionListener(e -> prosesLogin());

        // Menjadikan tombol LOGIN sebagai tombol default
        getRootPane().setDefaultButton(btnLogin);

        add(panel);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username dan password wajib diisi!");
            return;
        }

        try {
            UserDaoJdbc userDao = new UserDaoJdbc();
            User user = userDao.authenticate(username, password);

            if (user != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Login berhasil. Selamat datang, " + user.getNamaLengkap());

                txtPassword.setText("");

                new DashboardView(user).setVisible(true);
                dispose();

                new MenuView().setVisible(true);
                dispose();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Username atau password salah!");

                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak dapat terhubung ke database. Silakan coba kembali.",
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}