package admin;
import DB.Connect;
import javax.swing.*;
import java.sql.*;

public class UpdateForm extends JFrame {
    JTextField fullName, dob, email, contact, blood, stream;
    JComboBox<String> genderBox;
    String regNo;
    
    public UpdateForm(String regNo) {
        this.regNo = regNo;
        
        setTitle("Update Student : " + regNo); 
        setSize(420,420); setLayout(null); 
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); 
        setLocationRelativeTo(null);
        
        int y = 20;
        addLabel("Full Name:",30,y); 
        fullName = addField(160,y);
        y+=40;

        addLabel("DOB:",30,y); 
        dob = addField(160,y); 
        y+=40;

        addLabel("Gender:",30,y); 
        genderBox = new JComboBox<>(new String[]{"Male","Female","Other"}); 
        genderBox.setBounds(160,y,200,30); 
        add(genderBox); 
        y+=40;

        addLabel("Email:",30,y); 
        email = addField(160,y); 
        y+=40;

        addLabel("Contact No:",30,y); 
        contact = addField(160,y); 
        y+=40;

        addLabel("Blood Group:",30,y); 
        blood = addField(160,y); 
        y+=40;

        addLabel("Stream:",30,y); 
        stream = addField(160,y); 
        y+=40;

        JButton btnUpdate = new JButton("Save Changes"); 
        btnUpdate.setBounds(130,y+10,150,30); 
        add(btnUpdate);

        btnUpdate.addActionListener(e -> updateStudent());
        loadExistingData();
        setVisible(true);
    }
    void loadExistingData(){
        try (Connection con = Connect.connectDB()){
            PreparedStatement pst = con.prepareStatement("SELECT * FROM students WHERE regno=?"); 
            pst.setString(1, regNo);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()){
                fullName.setText(rs.getString("fullname")); 
                dob.setText(rs.getString("dob")); 
                genderBox.setSelectedItem(rs.getString("gender"));
                email.setText(rs.getString("email")); 
                contact.setText(rs.getString("contact"));
                blood.setText(rs.getString("bloodgroup")); 
                stream.setText(rs.getString("stream"));

            } else { JOptionPane.showMessageDialog(this,"Record not found!"); 
            dispose(); 
        }
        } catch (Exception e){ 
            e.printStackTrace(); 
            JOptionPane.showMessageDialog(this,"Error loading data."); 
            dispose(); }
    }
    void updateStudent(){
        try (Connection con = Connect.connectDB()){
            PreparedStatement pst = con.prepareStatement("UPDATE students SET fullname=?, dob=?, gender=?, email=?, contact=?, bloodgroup=?, stream=? WHERE regno=?");
            pst.setString(1, fullName.getText().trim()); 
            pst.setString(2, dob.getText().trim()); 
            pst.setString(3, genderBox.getSelectedItem().toString());
            pst.setString(4, email.getText().trim()); 
            pst.setString(5, contact.getText().trim()); 
            pst.setString(6, blood.getText().trim()); 
            pst.setString(7, stream.getText().trim());
            pst.setString(8, regNo);
            pst.executeUpdate(); 
            JOptionPane.showMessageDialog(this,"Record Updated Successfully!"); 
            dispose();
        } catch (Exception e){ e.printStackTrace(); JOptionPane.showMessageDialog(this,"Error updating record."); }
    }
    JLabel addLabel(String text,int x,int y){ 
        JLabel l=new JLabel(text); 
        l.setBounds(x,y,120,30); 
        add(l); 
        return l;
    }
    JTextField addField(int x,int y){ 
        JTextField t=new JTextField();
        t.setBounds(x,y,200,30); 
        add(t); 
        return t;
    }
}
