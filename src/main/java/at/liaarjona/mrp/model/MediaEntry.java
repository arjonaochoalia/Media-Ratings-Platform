package at.liaarjona.mrp.model;

public class MediaEntry {
    private int id;
    private String title;
    private String description;
    private MediaType type;
    private String genre;
    private int releaseYear;
    private int ageRestriction;
    private int creatorId;

    public MediaEntry(String title, String description,
                      MediaType type, String genre,
                      int releaseYear, int ageRestriction,
                      int creatorId) {

        this.title = title;
        this.description = description;
        this.type = type;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.ageRestriction = ageRestriction;
        this.creatorId = creatorId;
    }

    public MediaEntry(int id, String title, String description,
                      MediaType type, String genre, int releaseYear,
                      int ageRestriction, int creatorId) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.ageRestriction = ageRestriction;
        this.creatorId = creatorId;
    }

    public int getId() {
        return id;
    }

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

    public int getCreatorId() {
        return creatorId;
    }
}
