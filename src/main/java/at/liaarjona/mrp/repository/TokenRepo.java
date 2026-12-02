package at.liaarjona.mrp.repository;

import at.liaarjona.mrp.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class TokenRepo {

    public void save(
            String tokenHash,
            int userId,
            LocalDateTime expiresAt
    ) throws SQLException {

        String sql = """
                INSERT INTO auth_tokens
                (token_hash, user_id, expires_at)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tokenHash);
            statement.setInt(2, userId);
            statement.setTimestamp(3, Timestamp.valueOf(expiresAt));

            statement.executeUpdate();
        }
    }

    public Optional<Integer> findValidUserId(String tokenHash)
            throws SQLException {

        String sql = """
            SELECT user_id
            FROM auth_tokens
            WHERE token_hash = ?
            AND expires_at > CURRENT_TIMESTAMP
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, tokenHash);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(rs.getInt("user_id"));
                }

                return Optional.empty();
            }
        }
    }
}