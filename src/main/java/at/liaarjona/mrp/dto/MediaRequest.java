
package at.liaarjona.mrp.dto;

import at.liaarjona.mrp.model.MediaType;

public class MediaRequest {

    private String title;
    private String description;
    private MediaType type;
    private String genre;
    private int releaseYear;
    private int ageRestriction;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public MediaType getType() {
        return type;
    }

    public String getGenre() {
        return genre;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public int getAgeRestriction() {
        return ageRestriction;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setType(MediaType type) {
        this.type = type;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public void setAgeRestriction(int ageRestriction) {
        this.ageRestriction = ageRestriction;
    }
}
