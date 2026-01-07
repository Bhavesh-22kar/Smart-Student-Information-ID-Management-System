package admin;

import DB.Connect;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.common.PDRectangle;


import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class IDCardGenerator {

    public static void generate(String regNo) {

        try (Connection con = Connect.connectDB()) {

            PreparedStatement pst = con.prepareStatement(
                    "SELECT fullname, regno, stream, bloodgroup, photo FROM students WHERE regno=?");
            pst.setString(1, regNo);
            ResultSet rs = pst.executeQuery();

            if (!rs.next()) return;

            PDDocument document = new PDDocument();
            PDPage page = new PDPage(new PDRectangle(350, 220));
            document.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(document, page);

            cs.setLineWidth(2);
            cs.addRect(10, 10, 330, 200);
            cs.stroke();

            cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
            cs.beginText();
            cs.newLineAtOffset(80, 185);
            cs.showText("STUDENT ID CARD");
            cs.endText();

            byte[] photoBytes = rs.getBytes("photo");
            if (photoBytes != null) {
                PDImageXObject photo = PDImageXObject.createFromByteArray(
                        document, photoBytes, "photo");

                cs.drawImage(photo, 20, 70, 80, 100);
            }

            cs.setFont(PDType1Font.HELVETICA, 10);

            cs.beginText();
            cs.newLineAtOffset(120, 150);
            cs.showText("Name: " + rs.getString("fullname"));

            cs.newLineAtOffset(0, -15);
            cs.showText("Reg No: " + rs.getString("regno"));

            cs.newLineAtOffset(0, -15);
            cs.showText("Stream: " + rs.getString("stream"));

            cs.newLineAtOffset(0, -15);
            cs.showText("Blood Group: " + rs.getString("bloodgroup"));

            cs.endText();

            cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 8);
            cs.beginText();
            cs.newLineAtOffset(90, 25);
            cs.showText("Smart Student Information & ID Management System");
            cs.endText();

            cs.close();
            File file = new File("ID_" + regNo + ".pdf");
            document.save(file);
            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
