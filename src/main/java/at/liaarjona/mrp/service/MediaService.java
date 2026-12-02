
package at.liaarjona.mrp.service;

import at.liaarjona.mrp.dto.MediaRequest;
import at.liaarjona.mrp.model.MediaEntry;
import at.liaarjona.mrp.repository.MediaRepo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MediaService {

    private final MediaRepo mediaRepo;

    public MediaService(MediaRepo mediaRepo) {
        this.mediaRepo = mediaRepo;
    }

    public MediaEntry create(int creatorId, MediaRequest request)
            throws SQLException {

        validateRequest(request);

        MediaEntry media = new MediaEntry(
                request.getTitle(),
                request.getDescription(),
                request.getType(),
                request.getGenre(),
                request.getReleaseYear(),
                request.getAgeRestriction(),
                creatorId
        );

        return mediaRepo.create(media);
    }

    public List<MediaEntry> getAllMedia() throws SQLException {
        return mediaRepo.findAll();
    }

    public Optional<MediaEntry> getMediaById(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Media ID must be positive.");
        }

        return mediaRepo.findById(id);
    }

    public boolean update(int creatorId, int mediaId, MediaRequest request)
            throws SQLException {

        validateRequest(request);

        MediaEntry media = new MediaEntry(
                mediaId,
                request.getTitle(),
                request.getDescription(),
                request.getType(),
                request.getGenre(),
                request.getReleaseYear(),
                request.getAgeRestriction(),
                creatorId
        );

        return mediaRepo.update(media);
    }

    public boolean delete(int creatorId, int mediaId) throws SQLException {
        return mediaRepo.delete(mediaId, creatorId);
    }

    private void validateRequest(MediaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Media data must not be empty.");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must not be empty.");
        }
        if (request.getType() == null) {
            throw new IllegalArgumentException("Media type must not be empty.");
        }
        if (request.getReleaseYear() <= 0) {
            throw new IllegalArgumentException("Release year must be positive.");
        }
        if (request.getAgeRestriction() < 0) {
            throw new IllegalArgumentException("Age restriction cannot be negative.");
        }
    }
}
