package uk.ac.aston.cs3mdd.cinemap.ui.watchlist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import uk.ac.aston.cs3mdd.cinemap.R;
import uk.ac.aston.cs3mdd.cinemap.data.AppDatabase;
import uk.ac.aston.cs3mdd.cinemap.data.WatchlistMovie;
import uk.ac.aston.cs3mdd.cinemap.databinding.FragmentWatchlistBinding;
import uk.ac.aston.cs3mdd.cinemap.ui.home.Movie;
import uk.ac.aston.cs3mdd.cinemap.ui.home.MovieAdapter;

public class WatchlistFragment extends Fragment {

    private FragmentWatchlistBinding binding;
    private MovieAdapter adapter;
    private TextView emptyMessage;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentWatchlistBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        emptyMessage = root.findViewById(R.id.emptyMessage);

        setupRecyclerView();
        loadWatchlist();

        return root;
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter(new ArrayList<>(), movie -> {
            // Open movie details when clicked
            Bundle bundle = new Bundle();
            bundle.putInt("movieId", movie.getId());
            bundle.putString("movieTitle", movie.getTitle());
            bundle.putString("posterPath", movie.getPosterPath());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_watchlist_to_movieDetailsFragment, bundle);

        }, true); // true = show delete button

        // Handle bin click
        adapter.setOnDeleteClickListener(movie -> {
            new Thread(() -> {
                AppDatabase db = AppDatabase.getDatabase(requireContext());
                db.watchlistDao().deleteById(movie.getId());

                requireActivity().runOnUiThread(() -> {
                    int position = adapter.getMovieList().indexOf(movie);
                    adapter.removeMovieAt(position);
                    Toast.makeText(requireContext(), "Removed from watchlist", Toast.LENGTH_SHORT).show();
                    emptyMessage.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
                });
            }).start();
        });

        binding.watchlistRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.watchlistRecycler.setAdapter(adapter);
    }

    private void loadWatchlist() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(requireContext());
            List<WatchlistMovie> watchlist = db.watchlistDao().getAll();

            List<Movie> movieList = new ArrayList<>();
            for (WatchlistMovie m : watchlist) {
                movieList.add(new Movie(
                        m.getTitle(),
                        "",                // genre placeholder
                        0,                 // year placeholder
                        m.getPosterPath(),
                        m.getMovieId()
                ));
            }

            requireActivity().runOnUiThread(() -> {
                adapter.updateList(movieList);
                emptyMessage.setVisibility(movieList.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
