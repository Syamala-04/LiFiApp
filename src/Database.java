import java.sql.*;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:LiFiConnect.db";
    private static Connection conn;

    public static Connection getConnection() {
        try {
            if (conn == null) {
                conn = DriverManager.getConnection(DB_URL);
                createTables();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }

    private static void createTables() {
        String userTable = "CREATE TABLE IF NOT EXISTS user_info (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "car_no TEXT NOT NULL," +
                "contact_no TEXT NOT NULL);";

        String logTable = "CREATE TABLE IF NOT EXISTS transmission_log (" +
                "log_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sender_name TEXT NOT NULL," +
                "message TEXT NOT NULL," +
                "status TEXT," +
                "time TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(userTable);
            stmt.execute(logTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
