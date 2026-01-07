package reset;
import DB.Connect;
import javax.swing.*;
import java.sql.*;

public class ForgotPassword extends JFrame {
    JTextField txtUser, txtEmail;
    
    public ForgotPassword() {
        setTitle("Recover Password");
        setSize(360,240);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);


        JLabel l1 = new JLabel("Username:"); 
        l1.setBounds(30,30,100,30); 
        add(l1);
        
        txtUser = new JTextField();
        txtUser.setBounds(130,30,180,30);
        add(txtUser);
        
        JLabel l2 = new JLabel("Email:"); 
        l2.setBounds(30,80,100,30); 
        add(l2);
        
        txtEmail = new JTextField(); 
        txtEmail.setBounds(130,80,180,30); 
        add(txtEmail);
        
        JButton btn = new JButton("Get Password"); 
        btn.setBounds(110,130,120,30); 
        add(btn);
        btn.addActionListener(e -> recoverPass());
        setVisible(true);
    }

    void recoverPass() {
        String username = txtUser.getText().trim();
        String email = txtEmail.getText().trim();
        if (username.isEmpty() || email.isEmpty()) { 
            JOptionPane.showMessageDialog(this, "Both fields required!");
            return; 
        }
        try (Connection con = Connect.connectDB()) {
            PreparedStatement pst = con.prepareStatement("SELECT password FROM users WHERE username=? AND email=?");
            pst.setString(1, username); 
            pst.setString(2, email);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String pass = rs.getString("password");
                JOptionPane.showMessageDialog(this, "Your Password: " + pass);
            } else JOptionPane.showMessageDialog(this, "Invalid details!");
        } catch (Exception e) { e.printStackTrace(); 
            JOptionPane.showMessageDialog(this, "Database error."); }
    }
}
