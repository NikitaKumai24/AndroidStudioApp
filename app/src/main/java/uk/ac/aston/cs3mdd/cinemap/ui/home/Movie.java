package uk.ac.aston.cs3mdd.cinemap.ui.home;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Movie {

    private final String genre;
    private final int year;

    public Movie(String title, String genre, int year, String posterPath, int id) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.posterPath = posterPath;
        this.id = id;
    }

    private String title;

    @SerializedName("genre_ids")
    private List<Integer> genreIds;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("overview")
    private String overview;

    @SerializedName("id")
    private int id;

    public int getId() {
        return id;
    }

    // ======== Getters ========
    public String getTitle() {
        return title;
    }

    public List<Integer> getGenreIds() {
        return genreIds;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getOverview() {
        return overview;
    }
    public String getYear() {
        if (releaseDate != null && releaseDate.length() >= 4) {
            return releaseDate.substring(0, 4);
        }
        return "";
    }

    public String getGenres() {
        if (genreIds == null || genreIds.isEmpty()) {
            return "-";
        }
        return GenreMapper.getGenres(genreIds);
    }



}
