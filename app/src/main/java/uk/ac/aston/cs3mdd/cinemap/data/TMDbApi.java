package uk.ac.aston.cs3mdd.cinemap.data;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import uk.ac.aston.cs3mdd.cinemap.ui.home.MovieDetails;
import uk.ac.aston.cs3mdd.cinemap.ui.home.MovieResponse;

public interface TMDbApi {

    // Fetch popular movies (used in HomeFragment)
    @GET("movie/popular")
    Call<MovieResponse> getPopularMovies(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("page") int page
    );

    // Fetch single movie details (used in MovieDetailsFragment)
    @GET("movie/{movie_id}")
    Call<MovieDetails> getMovieDetails(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey,
            @Query("language") String language
    );
}
