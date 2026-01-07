package admin;

import DB.Connect;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearchReg;
    private JComboBox<String> filterStream, filterBlood, filterGender;

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(1200, 700);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel lblReg = new JLabel("Search RegNo:");
        lblReg.setBounds(20, 20, 100, 25);
        add(lblReg);

        txtSearchReg = new JTextField();
        txtSearchReg.setBounds(120, 20, 140, 25);
        add(txtSearchReg);

        filterStream = new JComboBox<>(new String[]{"All", "MCA", "MBA", "BCA", "BCOM"});
        filterStream.setBounds(280, 20, 100, 25);
        add(filterStream);

        filterBlood = new JComboBox<>(new String[]{"All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        filterBlood.setBounds(390, 20, 90, 25);
        add(filterBlood);

        filterGender = new JComboBox<>(new String[]{"All", "Male", "Female", "Other"});
        filterGender.setBounds(490, 20, 100, 25);
        add(filterGender);

        JButton btnFilter = new JButton("Apply");
        btnFilter.setBounds(600, 20, 80, 25);
        add(btnFilter);
        btnFilter.addActionListener(e -> loadData());

        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(690, 20, 80, 25);
        add(btnClear);
        btnClear.addActionListener(e -> {
            txtSearchReg.setText("");
            filterStream.setSelectedIndex(0);
            filterBlood.setSelectedIndex(0);
            filterGender.setSelectedIndex(0);
            loadData();
        });

        JButton btnViewPhoto = new JButton("View Photo");
        btnViewPhoto.setBounds(780, 20, 110, 25);
        add(btnViewPhoto);

        JButton btnChangePhoto = new JButton("Change Photo");
        btnChangePhoto.setBounds(900, 20, 120, 25);
        add(btnChangePhoto);

        JButton btnID = new JButton("Generate ID");
        btnID.setBounds(1030, 20, 120, 25);
        add(btnID);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(780, 50, 110, 25);
        add(btnUpdate);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(900, 50, 120, 25);
        add(btnDelete);

        model = new DefaultTableModel(new String[]{
                "RegNo", "Name", "DOB", "Gender", "Email",
                "Contact", "Emergency", "Blood", "Stream", "Address"
        }, 0);

        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 90, 1140, 560);
        add(sp);

        btnViewPhoto.addActionListener(e -> viewPhoto());
        btnChangePhoto.addActionListener(e -> changePhoto());
        btnUpdate.addActionListener(e -> openUpdateForm());
        btnDelete.addActionListener(e -> deleteStudent());
        btnID.addActionListener(e -> generateID());

        loadData();
        setVisible(true);
    }


    private String getSelectedRegNo() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return null;
        }
        return table.getValueAt(row, 0).toString();
    }

    private void viewPhoto() {
        String reg = getSelectedRegNo();
        if (reg == null) return;

        try (Connection con = Connect.connectDB();
        PreparedStatement pst = con.prepareStatement("SELECT photo FROM students WHERE regno=?"))
        {
            pst.setString(1, reg);
            ResultSet rs = pst.executeQuery();

            if (rs.next() && rs.getBytes("photo") != null) {
                ImageIcon icon = new ImageIcon(
                        new ImageIcon(rs.getBytes("photo"))
                                .getImage()
                                .getScaledInstance(300, 350, Image.SCALE_SMOOTH));

                JLabel lbl = new JLabel(icon);
                JOptionPane.showMessageDialog(this, lbl, "Student Photo", JOptionPane.PLAIN_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No photo found!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading photo.");
        }
    }

    private void changePhoto() {
        String reg = getSelectedRegNo();
        if (reg == null) return;
        ChangePhoto.updatePhoto(reg);
        loadData();
    }

    private void generateID() {
        String reg = getSelectedRegNo();
        if (reg == null) return;
        IDCardGenerator.generate(reg);
        JOptionPane.showMessageDialog(this, "ID Card Generated Successfully!");
    }

    private void deleteStudent() {
        String reg = getSelectedRegNo();
        if (reg == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete student " + reg + "?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = Connect.connectDB();
                PreparedStatement pst = con.prepareStatement("DELETE FROM students WHERE regno=?")) {

                pst.setString(1, reg);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Deleted!");
                loadData();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting student.");
            }
        }
    }

    private void openUpdateForm() {
        String reg = getSelectedRegNo();
        if (reg != null) new UpdateForm(reg);
    }

    public void loadData() {

        String search = txtSearchReg.getText().trim();
        String stream = filterStream.getSelectedItem().toString();
        String blood = filterBlood.getSelectedItem().toString();
        String gender = filterGender.getSelectedItem().toString();

        StringBuilder sql = new StringBuilder(
                "SELECT regno, fullname, dob, gender, email, contact, emergency_contact, bloodgroup, stream, address FROM students WHERE 1=1");

        if (!search.isEmpty()) sql.append(" AND regno LIKE ?");
        if (!stream.equals("All")) sql.append(" AND stream=?");
        if (!blood.equals("All")) sql.append(" AND bloodgroup=?");
        if (!gender.equals("All")) sql.append(" AND gender=?");

        try (Connection con = Connect.connectDB();
            PreparedStatement pst = con.prepareStatement(sql.toString())) {

            int i = 1;
            if (!search.isEmpty()) pst.setString(i++, "%" + search + "%");
            if (!stream.equals("All")) pst.setString(i++, stream);
            if (!blood.equals("All")) pst.setString(i++, blood);
            if (!gender.equals("All")) pst.setString(i++, gender);

            ResultSet rs = pst.executeQuery();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("regno"),
                        rs.getString("fullname"),
                        rs.getString("dob"),
                        rs.getString("gender"),
                        rs.getString("email"),
                        rs.getString("contact"),
                        rs.getString("emergency_contact"),
                        rs.getString("bloodgroup"),
                        rs.getString("stream"),
                        rs.getString("address")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data.");
        }
    }
}
