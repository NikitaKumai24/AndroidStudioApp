package uk.ac.aston.cs3mdd.cinemap.ui.home;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import uk.ac.aston.cs3mdd.cinemap.R;
import uk.ac.aston.cs3mdd.cinemap.data.TMDbApi;
import uk.ac.aston.cs3mdd.cinemap.databinding.FragmentHomeBinding;


public class HomeFragment extends Fragment {

    private static final String API_KEY = "997dd65fd92e25e6f73ff28027144cd4";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private FragmentHomeBinding binding;
    private MovieAdapter adapter;
    private List<Movie> movieList = new ArrayList<>();
    private String selectedGenre = "All";

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupRecyclerView();
        setupFilterChips();
        setupSearchBar();
        fetchMovies(); // Fetch real data

        return root;
    }

    private void fetchMovies() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbApi api = retrofit.create(TMDbApi.class);

        api.getPopularMovies(API_KEY, "en-US", 1)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            movieList = response.body().getResults();
                            adapter.updateList(movieList);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        t.printStackTrace();
                    }
                });
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter(movieList, movie -> {
            Bundle bundle = new Bundle();
            bundle.putInt("movieId", movie.getId());
            bundle.putString("movieTitle", movie.getTitle());
            bundle.putString("posterPath", movie.getPosterPath());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_home_to_movieDetailsFragment, bundle);

        }, false); // false means do NOT show delete button in Home

        binding.movieRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.movieRecycler.setAdapter(adapter);
    }




    private void setupFilterChips() {
        String[] genres = {"All", "Action", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi"};
        for (String genre : genres) {
            Chip chip = new Chip(getContext());
            chip.setText(genre);
            chip.setCheckable(true);
            if (genre.equals("All")) {
                chip.setChecked(true);
                selectedGenre = "All";
            }
            chip.setOnClickListener(v -> {
                selectedGenre = genre;
                filterMovies(binding.searchInput.getText().toString());
            });
            binding.filterChips.addView(chip);
        }
    }



    private void setupSearchBar() {
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMovies(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterMovies(String searchTerm) {
        searchTerm = searchTerm.trim().toLowerCase();
        List<Movie> filtered = new ArrayList<>();

        for (Movie m : movieList) {
            boolean matchesGenre = selectedGenre.equals("All")
                    || GenreMapper.hasGenre(m.getGenreIds(), selectedGenre);

            boolean matchesSearch = searchTerm.isEmpty()
                    || m.getTitle().toLowerCase().contains(searchTerm);

            if (matchesGenre && matchesSearch) {
                filtered.add(m);
            }
        }

        adapter.updateList(filtered);
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}
