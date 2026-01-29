package Database;

import java.sql.*;

public class ChatLogDAO {
    public static void saveMessage(String room, String username, String message) throws SQLException {
        String query = "INSERT INTO ChatLogs (room_name, username, message) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, room);
            stmt.setString(2, username);
            stmt.setString(3, message);
            stmt.executeUpdate();
        }
    }
}
