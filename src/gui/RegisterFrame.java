package gui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class RegisterFrame extends JFrame {
    private final Connection con;
    private final UserDAO userDAO;

    private JTextField txtName, txtEmail, txtPhone;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    public RegisterFrame(Connection con) {
        this.con = con;
        this.userDAO = new UserDAO(con);

        setTitle("Register - Food Redistribution");
        setSize(450, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(44,62,80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Register New User");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2;
        p.add(lblTitle, gbc);

        gbc.gridwidth=1;
        gbc.gridy++;
        gbc.gridx=0; p.add(new JLabel("Name:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtName = new JTextField(20); gbc.gridx=1; p.add(txtName, gbc);

        gbc.gridy++; gbc.gridx=0; p.add(new JLabel("Email:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtEmail = new JTextField(20); gbc.gridx=1; p.add(txtEmail, gbc);

        gbc.gridy++; gbc.gridx=0; p.add(new JLabel("Phone Number (Optional):"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtPhone = new JTextField(20); gbc.gridx=1; p.add(txtPhone, gbc);

        gbc.gridy++; gbc.gridx=0; p.add(new JLabel("Password:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtPassword = new JPasswordField(20); gbc.gridx=1; p.add(txtPassword, gbc);

        gbc.gridy++; gbc.gridx=0; p.add(new JLabel("Role:"), gbc);
        ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        cmbRole = new JComboBox<>(new String[]{"User","Admin"}); gbc.gridx=1; p.add(cmbRole, gbc);

        gbc.gridy++; gbc.gridx=0;
        JButton btnRegister = new JButton("Register"); p.add(btnRegister, gbc);
        gbc.gridx=1;
        JButton btnCancel = new JButton("Cancel"); p.add(btnCancel, gbc);

        btnRegister.addActionListener(e -> registerUser());
        btnCancel.addActionListener(e -> {
            new LoginFrame(con);
            dispose();
        });

        add(p);
    }

    private void registerUser() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim(); // optional
        String password = new String(txtPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();

        if(name.isEmpty() || email.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Name, email and password are required");
            return;
        }

        try {
            User user = new User(0, name, email, password, role);
            userDAO.addUser(user);
            JOptionPane.showMessageDialog(this, "Registered successfully. Please login.");
            new LoginFrame(con);
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
