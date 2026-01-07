package admin;

import javax.swing.*;
import java.io.*;
import java.sql.*;

public class ChangePhoto {

    public static void updatePhoto(String regNo) {

        JFileChooser ch = new JFileChooser();
        if (ch.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;

        try (Connection con = DB.Connect.connectDB()) {

            File f = ch.getSelectedFile();
            FileInputStream fis = new FileInputStream(f);
            byte[] img = fis.readAllBytes();

            PreparedStatement pst = con.prepareStatement(
                "UPDATE students SET photo=? WHERE regno=?");
            pst.setBytes(1, img);
            pst.setString(2, regNo);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(null, "Photo Updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
