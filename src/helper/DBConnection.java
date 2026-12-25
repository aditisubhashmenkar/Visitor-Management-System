package helper;

import java.sql.*;

/** One place for the database settings. */
public class DBConnection {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/society_vms?useSSL=false&allowPublicKeyRetrieval=true");
    private static final String USER = "root";
    private static final String PASSWORD = "1111";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
