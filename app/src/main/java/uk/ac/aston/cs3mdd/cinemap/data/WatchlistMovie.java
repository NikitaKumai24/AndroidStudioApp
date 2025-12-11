package uk.ac.aston.cs3mdd.cinemap.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "watchlist")
public class WatchlistMovie {

    @PrimaryKey
    private int movieId; // TMDb movie ID

    private String title;
    private String posterPath;

    private boolean watched;


    public WatchlistMovie(int movieId, String title, String posterPath) {
        this.movieId = movieId;
        this.title = title;
        this.posterPath = posterPath;
        this.watched = false; // default
    }

    public int getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public boolean isWatched() {
        return watched;
    }

    public void setWatched(boolean watched) {
        this.watched = watched;
    }
}







