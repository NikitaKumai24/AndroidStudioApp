package uk.ac.aston.cs3mdd.cinemap.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import uk.ac.aston.cs3mdd.cinemap.R;
import uk.ac.aston.cs3mdd.cinemap.data.AppDatabase;
import uk.ac.aston.cs3mdd.cinemap.data.WatchlistMovie;
import uk.ac.aston.cs3mdd.cinemap.data.TMDbApi;

public class MovieDetailsFragment extends Fragment {

    private static final String API_KEY = "997dd65fd92e25e6f73ff28027144cd4";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private int movieId;
    private String movieTitle;
    private String posterPath;

    private ImageView posterImage;
    private TextView titleText, descriptionText, releaseDateText;
    private Button addToWatchlistBtn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.movie_details_fragment, container, false);

        posterImage = view.findViewById(R.id.detailsPoster);
        titleText = view.findViewById(R.id.detailsTitle);
        descriptionText = view.findViewById(R.id.detailsDescription);
        releaseDateText = view.findViewById(R.id.detailsReleaseDate);
        addToWatchlistBtn = view.findViewById(R.id.addToWatchlistButton);

        // Read arguments
        Bundle args = getArguments();
        if (args != null) {
            movieId = args.getInt("movieId", -1);
            movieTitle = args.getString("movieTitle", "");
            posterPath = args.getString("posterPath", "");

            titleText.setText(movieTitle);

            if (posterPath != null && !posterPath.isEmpty()) {
                Glide.with(this)
                        .load("https://image.tmdb.org/t/p/w500" + posterPath)
                        .into(posterImage);
            }
        } else {
            Toast.makeText(requireContext(), "No movie data received", Toast.LENGTH_SHORT).show();
            return view;
        }

        // Fetch details
        if (movieId != -1) {
            fetchMovieDetails(movieId);
        } else {
            descriptionText.setText("No movie ID available.");
        }

        // Check if already in watchlist and update button state
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(requireContext());
            WatchlistMovie existing = db.watchlistDao().findById(movieId);

            requireActivity().runOnUiThread(() -> {
                if (existing != null) {
                    setButtonAddedState();
                } else {
                    setButtonDefaultState();
                }
            });
        }).start();

        // Handle click
        addToWatchlistBtn.setOnClickListener(v -> {
            new Thread(() -> {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                WatchlistMovie existing = db.watchlistDao().findById(movieId);

                if (existing != null) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Already in watchlist", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                WatchlistMovie movie = new WatchlistMovie(movieId, movieTitle, posterPath);
                db.watchlistDao().insert(movie);

                requireActivity().runOnUiThread(() -> {
                    setButtonAddedState();
                    Toast.makeText(requireContext(), "Added to watchlist", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });

        return view;
    }

    private void fetchMovieDetails(int id) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbApi api = retrofit.create(TMDbApi.class);

        api.getMovieDetails(id, API_KEY, "en-US")
                .enqueue(new Callback<MovieDetails>() {
                    @Override
                    public void onResponse(Call<MovieDetails> call, Response<MovieDetails> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            MovieDetails details = response.body();
                            releaseDateText.setText("Release Date: " + details.getReleaseDate());
                            descriptionText.setText(details.getOverview());
                        } else {
                            descriptionText.setText("Details not available.");
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieDetails> call, Throwable t) {
                        descriptionText.setText("Failed to load details.");
                    }
                });
    }

    private void setButtonAddedState() {
        addToWatchlistBtn.setText("Added");
        addToWatchlistBtn.setEnabled(false);
        addToWatchlistBtn.setAlpha(0.7f);
    }

    private void setButtonDefaultState() {
        addToWatchlistBtn.setText("Add to Watchlist");
        addToWatchlistBtn.setEnabled(true);
        addToWatchlistBtn.setAlpha(1f);
    }
}
