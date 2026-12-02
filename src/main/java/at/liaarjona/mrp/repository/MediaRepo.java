
package at.liaarjona.mrp.repository;

import at.liaarjona.mrp.database.DatabaseConnection;
import at.liaarjona.mrp.model.MediaEntry;
import at.liaarjona.mrp.model.MediaType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MediaRepo {

    public MediaEntry create(MediaEntry media) throws SQLException {

        String sql = """
                INSERT INTO media_entries
                (title, description, type, genre, release_year,
                 age_restriction, creator_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, media.getTitle());
            statement.setString(2, media.getDescription());
            statement.setString(3, media.getType().name()); //MediaType kein normaler String sondern Enum und mit .name() bekommt man den Enum-Wert als String
            statement.setString(4, media.getGenre());
            statement.setInt(5, media.getReleaseYear());
            statement.setInt(6, media.getAgeRestriction());
            statement.setInt(7, media.getCreatorId());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    int id = result.getInt("id");

                    return new MediaEntry(
                            id,
                            media.getTitle(),
                            media.getDescription(),
                            media.getType(),
                            media.getGenre(),
                            media.getReleaseYear(),
                            media.getAgeRestriction(),
                            media.getCreatorId()
                    );
                }
            }
        }

        throw new SQLException("Media entry could not be created.");
    }

    public Optional<MediaEntry> findById(int id) throws SQLException {

        String sql = """
                SELECT * FROM media_entries
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapMediaEntry(result));
                }
            }
        }

        return Optional.empty();
    }

    public List<MediaEntry> findAll() throws SQLException {

        String sql = """
                SELECT * FROM media_entries
                ORDER BY id
                """;

        List<MediaEntry> mediaEntries = new ArrayList<>();

        //hier alles gemeinsam im try-with-ressources drinnen weil es kein setString gibt wie bei den anderen Methoden
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                mediaEntries.add(mapMediaEntry(result));
            }
        }

        return mediaEntries;
    }

    public boolean update(MediaEntry media) throws SQLException {

        String sql = """
                UPDATE media_entries
                SET title = ?,
                    description = ?,
                    type = ?,
                    genre = ?,
                    release_year = ?,
                    age_restriction = ?
                WHERE id = ? AND creator_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, media.getTitle());
            statement.setString(2, media.getDescription());
            statement.setString(3, media.getType().name());
            statement.setString(4, media.getGenre());
            statement.setInt(5, media.getReleaseYear());
            statement.setInt(6, media.getAgeRestriction());
            statement.setInt(7, media.getId());
            statement.setInt(8, media.getCreatorId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int mediaId, int creatorId) throws SQLException {

        String sql = """
                DELETE FROM media_entries
                WHERE id = ? AND creator_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, mediaId);
            statement.setInt(2, creatorId);

            return statement.executeUpdate() > 0;
        }
    }

    private MediaEntry mapMediaEntry(ResultSet result) throws SQLException {

        return new MediaEntry(
                result.getInt("id"),
                result.getString("title"),
                result.getString("description"),
                MediaType.valueOf(result.getString("type")), //wandeln den Datenbank-String wieder in einen Java-Enum-Wert um
                result.getString("genre"),
                result.getInt("release_year"),
                result.getInt("age_restriction"),
                result.getInt("creator_id")
        );
    }
}
