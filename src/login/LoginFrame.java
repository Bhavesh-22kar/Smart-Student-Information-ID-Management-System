package login;

import DB.Connect;
import admin.AdminDashboard;
import student.FillDetails;
import user.NewUserRegistration;
import reset.ForgotPassword;

import javax.swing.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;

    public LoginFrame() {
        setTitle("Login Portal");
        setSize(420, 420);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel u = new JLabel("Username (Email):");
        u.setBounds(40, 50, 120, 30);
        add(u);

        userField = new JTextField();
        userField.setBounds(170, 50, 200, 30);
        add(userField);

        JLabel p = new JLabel("Password:");
        p.setBounds(40, 110, 120, 30);
        add(p);

        passField = new JPasswordField();
        passField.setBounds(170, 110, 200, 30);
        add(passField);

        JLabel r = new JLabel("Select Role:");
        r.setBounds(40, 170, 120, 30);
        add(r);

        roleBox = new JComboBox<>(new String[]{"Admin", "User"});
        roleBox.setBounds(170, 170, 200, 30);
        add(roleBox);

        JButton login = new JButton("Login");
        login.setBounds(170, 220, 100, 35);
        add(login);

        JButton register = new JButton("Create New User");
        register.setBounds(110, 270, 200, 30);
        add(register);

        JButton forgot = new JButton("Forgot Password?");
        forgot.setBounds(110, 310, 200, 30);
        add(forgot);

        login.addActionListener(e -> checkLogin());
        register.addActionListener(e -> new NewUserRegistration());
        forgot.addActionListener(e -> new ForgotPassword());

        setVisible(true);
    }

private void checkLogin() {
    String uname = userField.getText().trim();
    String pass = new String(passField.getPassword()).trim();
    String role = roleBox.getSelectedItem().toString();

    if (uname.isEmpty() || pass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter username and password.");
        return;
    }

    if (!uname.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
        return;
    }

    if (pass.length() < 4) {
        JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
        return;
    }

    try (Connection con = Connect.connectDB()) {

        PreparedStatement pst1 = con.prepareStatement(
                "SELECT * FROM users WHERE username = ?"
        );
        pst1.setString(1, uname);
        ResultSet rs1 = pst1.executeQuery();

        if (!rs1.next()) {
            JOptionPane.showMessageDialog(this, "Email not registered!");
            return;
        }

        String dbPass = rs1.getString("password");
        String dbRole = rs1.getString("role");

        if (!dbPass.equals(pass)) {
            JOptionPane.showMessageDialog(this, "Incorrect password!");
            return;
        }

        if (!dbRole.equals(role)) {
            JOptionPane.showMessageDialog(this,
                "Invalid role selected!\nThis account belongs to: " + dbRole);
            return;
        }

        JOptionPane.showMessageDialog(this, "Login Successful!");

        if (role.equals("Admin")) {
            new AdminDashboard();
        } else {
            new FillDetails(uname);
        }

        dispose();

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
