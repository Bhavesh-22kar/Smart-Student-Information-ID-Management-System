package admin;

import javax.swing.*;
import java.sql.*;

public class ViewPhoto extends JFrame {

    public ViewPhoto(String regNo) {

        setTitle("Student Photo");
        setSize(300, 350);
        setLocationRelativeTo(null);

        JLabel label = new JLabel();
        add(label);

        try (Connection con = DB.Connect.connectDB()) {

            PreparedStatement pst = con.prepareStatement(
                "SELECT photo FROM students WHERE regno=?");
            pst.setString(1, regNo);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                byte[] img = rs.getBytes("photo");
                label.setIcon(new ImageIcon(img));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        setVisible(true);
    }
}
