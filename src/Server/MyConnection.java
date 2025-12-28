package Server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyConnection {

    // SQL credentials - được cập nhật từ Client
    public static String sqlUser = "sa";
    public static String sqlPass = "123";

    public Connection getConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String URL = "jdbc:sqlserver://localhost:1433;databaseName=KIEMTRALTM;user=" + sqlUser + ";password=" + sqlPass + ";encrypt=false;trustServerCertificate=true";
            Connection con = DriverManager.getConnection(URL);
            return con;
        } catch (ClassNotFoundException | SQLException ex) {
            System.err.println("SQL Connection Error: " + ex.getMessage());
            return null;
        }
    }
}
