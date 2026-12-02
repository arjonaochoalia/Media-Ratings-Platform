
package at.liaarjona.mrp.repository;

import at.liaarjona.mrp.database.DatabaseConnection;
import at.liaarjona.mrp.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class UserRepo {

    public User create(String username, String passwordHash)
            throws SQLException {

        String sql = """
                INSERT INTO users (username, password_hash)
                VALUES (?, ?)
                RETURNING id, created_at
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, passwordHash);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    int id = result.getInt("id");
                    Timestamp timestamp = result.getTimestamp("created_at");

                    return new User(
                            id,
                            username,
                            passwordHash,
                            timestamp.toLocalDateTime()
                    );
                }
            }
        }

        throw new SQLException("User could not be created.");
    }

    public Optional<User> findByUsername(String username)
            throws SQLException {

        String sql = """
                SELECT id, username, password_hash, created_at
                FROM users
                WHERE username = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<User> findById(int id) throws SQLException {

        String sql = """
                SELECT id, username, password_hash, created_at
                FROM users
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }
        }

        return Optional.empty();
    }

    public boolean usernameExists(String username) throws SQLException {

        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM users WHERE username = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private User mapUser(ResultSet result) throws SQLException {

        return new User(
                result.getInt("id"),
                result.getString("username"),
                result.getString("password_hash"),
                result.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
