package at.liaarjona.mrp.model;

import java.time.LocalDateTime;

public class Rating {
    private int id;
    private int userId;
    private int mediaId;
    private int stars;
    private String comment;
    private LocalDateTime createdAt;
    private boolean confirmed;

    public Rating(int id, int userId, int mediaId,
                  int stars, String comment,
                  LocalDateTime createdAt, boolean confirmed) {

        this.id = id;
        this.userId = userId;
        this.mediaId = mediaId;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
        this.confirmed = confirmed;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getMediaId() {
        return mediaId;
    }

    public int getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
