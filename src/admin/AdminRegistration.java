package admin;

import DB.Connect;
import javax.swing.*;
import java.sql.*;

public class AdminRegistration extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public AdminRegistration() {

        setTitle("Create Admin Account");
        setSize(420, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel lEmail = new JLabel("Admin Email:");
        lEmail.setBounds(30, 40, 150, 25);
        add(lEmail);

        emailField = new JTextField();
        emailField.setBounds(180, 40, 200, 25);
        add(emailField);

        JLabel lPass = new JLabel("Password:");
        lPass.setBounds(30, 90, 150, 25);
        add(lPass);

        passwordField = new JPasswordField();
        passwordField.setBounds(180, 90, 200, 25);
        add(passwordField);

        JLabel lConfirm = new JLabel("Confirm Password:");
        lConfirm.setBounds(30, 140, 150, 25);
        add(lConfirm);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(180, 140, 200, 25);
        add(confirmPasswordField);

        JButton create = new JButton("Create Admin");
        create.setBounds(130, 200, 150, 35);
        add(create);

        create.addActionListener(e -> createAdmin());

        setVisible(true);
    }

    private void createAdmin() {

        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        String confirmPass = new String(confirmPasswordField.getPassword()).trim();

        if (email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address!");
            return;
        }
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters!");
            return;
        }
        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        try (Connection con = Connect.connectDB()) {

            PreparedStatement chk = con.prepareStatement(
                    "SELECT * FROM users WHERE username = ?"
            );
            chk.setString(1, email);
            ResultSet rs = chk.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Admin with this email already exists!");
                return;
            }

            PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO users(username, password, email, role) VALUES (?, ?, ?, 'Admin')"
            );
            pst.setString(1, email);
            pst.setString(2, pass);
            pst.setString(3, email);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Admin Created Successfully!");
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
