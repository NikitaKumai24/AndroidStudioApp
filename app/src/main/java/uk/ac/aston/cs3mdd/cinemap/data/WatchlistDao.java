package uk.ac.aston.cs3mdd.cinemap.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchlistDao {

    @Insert
    void insert(WatchlistMovie movie);

    @Delete
    void delete(WatchlistMovie movie);

    @Query("SELECT * FROM watchlist")
    List<WatchlistMovie> getAll();

    @Query("SELECT * FROM watchlist WHERE movieId = :movieId LIMIT 1")
    WatchlistMovie findById(int movieId);

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    void deleteById(int movieId);

    @Query("UPDATE watchlist SET watched = :watched WHERE movieId = :id")
    void updateWatchedStatus(int id, boolean watched);



}

