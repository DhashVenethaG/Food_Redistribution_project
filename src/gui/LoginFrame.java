package gui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class LoginFrame extends JFrame {
    private final Connection con;
    private final UserDAO userDAO;

    private JTextField txtEmail;
    private JPasswordField txtPassword;

    public LoginFrame(Connection con) {
        this.con = con;
        this.userDAO = new UserDAO(con);

        setTitle("Login - Food Redistribution");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(44, 62, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Login");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        p.add(new JLabel("Email:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtEmail = new JTextField(20);
        gbc.gridx = 1;
        p.add(txtEmail, gbc);

        gbc.gridy++; gbc.gridx = 0;
        p.add(new JLabel("Password:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        p.add(txtPassword, gbc);

        gbc.gridy++; gbc.gridx = 0;
        JButton btnLogin = new JButton("Login");
        p.add(btnLogin, gbc);

        gbc.gridx = 1;
        JButton btnRegister = new JButton("Register");
        p.add(btnRegister, gbc);

        btnLogin.addActionListener(e -> doLogin());
        btnRegister.addActionListener(e -> {
            new RegisterFrame(con);
            dispose();
        });

        add(p);
    }

    private void doLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if(email.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please enter email and password");
            return;
        }

        try {
            User user = userDAO.login(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
                return;
            }

            JOptionPane.showMessageDialog(this, "Welcome, " + user.getName());
            // open dashboard based on role
            if ("admin".equalsIgnoreCase(user.getRole())) {
                new AdminDashboard(con, user);
            } else {
                new UserDashboard(con, user);
            }
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
