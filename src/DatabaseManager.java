import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager{
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "spoof_detector_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root"; // IMPORTANT: CHANGE THIS!
    private static final String DB_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void initializeDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS detection_logs (" +
                                "id INT PRIMARY KEY AUTO_INCREMENT," +
                                "domain VARCHAR(255) NOT NULL," +
                                "expected_ip VARCHAR(45) NOT NULL," +
                                "actual_ip VARCHAR(45) NOT NULL," +
                                "is_spoofed BOOLEAN NOT NULL," +
                                "check_timestamp TIMESTAMP NOT NULL" +
                                ");";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            System.err.println("Database initialization error. Is the MySQL server running?");
            e.printStackTrace();
        }
    }

    public static void saveLog(DetectionLog log) {
        String sql = "INSERT INTO detection_logs(domain, expected_ip, actual_ip, is_spoofed, check_timestamp) VALUES(?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, log.getDomain());
            pstmt.setString(2, log.getExpectedIp());
            pstmt.setString(3, log.getActualIp());
            pstmt.setBoolean(4, log.isSpoofed());
            pstmt.setTimestamp(5, Timestamp.valueOf(log.getTimestamp()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<DetectionLog> loadLogs() {
        String sql = "SELECT * FROM detection_logs ORDER BY check_timestamp DESC";
        List<DetectionLog> logs = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(new DetectionLog(
                    rs.getInt("id"),
                    rs.getString("domain"),
                    rs.getString("expected_ip"),
                    rs.getString("actual_ip"),
                    rs.getBoolean("is_spoofed"),
                    rs.getTimestamp("check_timestamp").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public static void clearLogs() {
        String sql = "DELETE FROM detection_logs";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}