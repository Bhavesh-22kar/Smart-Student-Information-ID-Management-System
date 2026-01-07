package student;

import DB.Connect;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class FillDetails extends JFrame {

    private JTextField reg, name, email, contact, emergencyContact;
    private JComboBox<String> gender;
    private JComboBox<String> bloodGroupBox;
    private JComboBox<String> streamBox;
    private JTextArea address;
    private JLabel photoBox;
    private byte[] photoBytes = null;

    private JDateChooser dateChooser;

    public FillDetails(String username) {

        setTitle("Fill Student Details");
        setSize(560, 900);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setPreferredSize(new Dimension(540, 1400));

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBounds(0, 0, 560, 900);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        add(scrollPane);

        int y = 20;

        addLabel(panel, "Register No:", 40, y);
        reg = addField(panel, 220, y);
        reg.setText(generateRegNo());
        reg.setEditable(false);
        y += 45;

        addLabel(panel, "Full Name:", 40, y);
        name = addField(panel, 220, y);
        y += 45;

        addLabel(panel, "DOB:", 40, y);
        dateChooser = new JDateChooser();
        dateChooser.setBounds(220, y, 250, 30);
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setMaxSelectableDate(new java.util.Date());
        panel.add(dateChooser);
        y += 45;

        addLabel(panel, "Gender:", 40, y);
        gender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        gender.setBounds(220, y, 250, 30);
        panel.add(gender);
        y += 45;

        addLabel(panel, "Email:", 40, y);
        email = addField(panel, 220, y);
        if (username != null && username.contains("@")) {
            email.setText(username);
            email.setEditable(false);
        }
        y += 45;

        addLabel(panel, "Contact No:", 40, y);
        contact = addField(panel, 220, y);
        y += 45;

        addLabel(panel, "Emergency No:", 40, y);
        emergencyContact = addField(panel, 220, y);
        y += 45;

        addLabel(panel, "Address:", 40, y);
        address = new JTextArea();
        address.setLineWrap(true);
        address.setWrapStyleWord(true);
        JScrollPane spAddr = new JScrollPane(address);
        spAddr.setBounds(220, y, 250, 70);
        panel.add(spAddr);
        y += 90;

        addLabel(panel, "Blood Group:", 40, y);
        bloodGroupBox = new JComboBox<>(new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });
        bloodGroupBox.setBounds(220, y, 150, 30);
        panel.add(bloodGroupBox);
        y += 45;

        addLabel(panel, "Stream:", 40, y);
        streamBox = new JComboBox<>(new String[]{"MCA", "MBA", "BCA", "BCOM"});
        streamBox.setBounds(220, y, 150, 30);
        panel.add(streamBox);
        y += 55;

        addLabel(panel, "Photo:", 40, y);
        photoBox = new JLabel();
        photoBox.setBounds(220, y, 140, 150);
        photoBox.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.add(photoBox);

        JButton upload = new JButton("Upload Photo");
        upload.setBounds(220, y + 160, 140, 30);
        panel.add(upload);
        upload.addActionListener(e -> choosePhoto());

        y += 220;

        JButton submit = new JButton("Submit");
        submit.setBounds(130, y, 140, 40);
        submit.setBackground(new Color(0, 150, 50));
        submit.setForeground(Color.WHITE);
        panel.add(submit);
        submit.addActionListener(e -> saveToDatabase());

        JButton clear = new JButton("Clear");
        clear.setBounds(290, y, 140, 40);
        clear.setBackground(Color.RED);
        clear.setForeground(Color.WHITE);
        panel.add(clear);
        clear.addActionListener(e -> clearForm());

        setVisible(true);
    }


    private JLabel addLabel(JPanel panel, String t, int x, int y) {
        JLabel l = new JLabel(t);
        l.setBounds(x, y, 160, 30);
        panel.add(l);
        return l;
    }

    private JTextField addField(JPanel panel, int x, int y) {
        JTextField t = new JTextField();
        t.setBounds(x, y, 250, 30);
        panel.add(t);
        return t;
    }

    private String generateRegNo() {
        try (Connection con = Connect.connectDB();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM students")) {

            if (rs.next()) {
                int num = rs.getInt("total") + 1;
                return "REG" + String.format("%04d", num);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return "REG0001";
    }


    private void choosePhoto() {
        JFileChooser ch = new JFileChooser();
        if (ch.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = ch.getSelectedFile();
                FileInputStream fis = new FileInputStream(f);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[1024];
                int n;

                while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
                photoBytes = bos.toByteArray();

                ImageIcon ic = new ImageIcon(new ImageIcon(photoBytes)
                        .getImage().getScaledInstance(140, 150, Image.SCALE_SMOOTH));
                photoBox.setIcon(ic);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error loading photo!");
            }
        }
    }


    private boolean validateForm() {

        if (name.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required");
            return false;
        }

        if (dateChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Please select DOB");
            return false;
        }

        if (!email.getText().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Invalid email");
            return false;
        }

        if (!contact.getText().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Contact must be 10 digits");
            return false;
        }

        if (!emergencyContact.getText().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Emergency Contact must be 10 digits");
            return false;
        }

        if (address.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address is required");
            return false;
        }

        if (photoBytes == null) {
            JOptionPane.showMessageDialog(this, "Please upload a photo");
            return false;
        }

        return true;
    }

    private void saveToDatabase() {

        if (!validateForm()) return;

        try (Connection con = Connect.connectDB()) {

            String sql = "INSERT INTO students(regno, fullname, dob, gender, email, contact, emergency_contact, address, bloodgroup, stream, photo) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, reg.getText());
            pst.setString(2, name.getText());

            String dobStr = new SimpleDateFormat("yyyy-MM-dd").format(dateChooser.getDate());
            pst.setString(3, dobStr);

            pst.setString(4, gender.getSelectedItem().toString());
            pst.setString(5, email.getText());
            pst.setString(6, contact.getText());
            pst.setString(7, emergencyContact.getText());
            pst.setString(8, address.getText());
            pst.setString(9, bloodGroupBox.getSelectedItem().toString());
            pst.setString(10, streamBox.getSelectedItem().toString());
            pst.setBytes(11, photoBytes);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Registered Successfully!");
            clearForm();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving student: " + ex.getMessage());
        }
    }


    private void clearForm() {
        name.setText("");
        dateChooser.setDate(null);
        gender.setSelectedIndex(0);
        if (email.isEditable()) email.setText("");
        contact.setText("");
        emergencyContact.setText("");
        address.setText("");
        bloodGroupBox.setSelectedIndex(0);
        streamBox.setSelectedIndex(0);
        photoBox.setIcon(null);
        photoBytes = null;
        reg.setText(generateRegNo());
    }
}
