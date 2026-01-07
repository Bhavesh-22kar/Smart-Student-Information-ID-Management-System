package DB;
import java.sql.*;
public class Connect {
    public static Connection connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb", "root", "");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
