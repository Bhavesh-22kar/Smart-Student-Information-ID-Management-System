package user;

import DB.Connect;


import javax.swing.*;
import java.sql.*;


public class NewUserRegistration extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    public NewUserRegistration() {
        setTitle("Create New User");
        setSize(420, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel lEmail = new JLabel("Email (will be username):");
        lEmail.setBounds(30, 40, 160, 25);
        add(lEmail);

        emailField = new JTextField();
        emailField.setBounds(200, 40, 180, 25);
        add(emailField);

        JLabel lPass = new JLabel("Password:");
        lPass.setBounds(30, 80, 160, 25);
        add(lPass);

        passwordField = new JPasswordField();
        passwordField.setBounds(200, 80, 180, 25);
        add(passwordField);

        JLabel lRole = new JLabel("Role:");
        lRole.setBounds(30, 120, 160, 25);
        add(lRole);

        roleBox = new JComboBox<>(new String[] {"User"});
        roleBox.setBounds(200, 120, 180, 25);
        add(roleBox);

        JButton save = new JButton("Create Account");
        save.setBounds(140, 180, 150, 30);
        add(save);

        save.addActionListener(e -> saveUser());

        setVisible(true);
    }

    private void saveUser() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        String role = roleBox.getSelectedItem().toString();

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email and Password are required");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address");
            return;
        }
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters");
            return;
        }

        try (Connection con = Connect.connectDB()) {
            PreparedStatement chk = con.prepareStatement("SELECT username FROM users WHERE username = ?");
            chk.setString(1, email);
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Email already registered. Use another email.");
                return;
            }

            PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO users(username, password, email, role) VALUES (?, ?, ?, ?)"
            );
            pst.setString(1, email);
            pst.setString(2, pass);
            pst.setString(3, email);
            pst.setString(4, role);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "User Registered Successfully! Your username is your email.");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error creating user: " + ex.getMessage());
        }
    }
}
