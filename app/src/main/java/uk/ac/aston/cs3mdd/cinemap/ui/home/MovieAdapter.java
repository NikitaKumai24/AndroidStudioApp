package uk.ac.aston.cs3mdd.cinemap.ui.home;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import uk.ac.aston.cs3mdd.cinemap.R;
import uk.ac.aston.cs3mdd.cinemap.data.AppDatabase;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private OnMovieClickListener clickListener;
    private OnDeleteClickListener deleteListener;
    private boolean showDeleteButton;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Movie movie);
    }

    public MovieAdapter(List<Movie> movieList, OnMovieClickListener clickListener, boolean showDeleteButton) {
        this.movieList = movieList;
        this.clickListener = clickListener;
        this.showDeleteButton = showDeleteButton;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie m = movieList.get(position);
        holder.title.setText(m.getTitle());

        if (!showDeleteButton) { // Home
            holder.genre.setVisibility(View.VISIBLE);
            holder.genre.setText(m.getGenres() + " • " + m.getYear());
        } else { // Watchlist
            holder.genre.setVisibility(View.GONE);
        }



        String imageUrl = "https://image.tmdb.org/t/p/w500" + m.getPosterPath();
        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .into(holder.poster);

        holder.itemView.setOnClickListener(v -> clickListener.onMovieClick(m));

        if (showDeleteButton) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(m);
                }
            });
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }
    }



    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void updateList(List<Movie> newList) {
        this.movieList = newList;
        notifyDataSetChanged();
    }

    public List<Movie> getMovieList() {
        return movieList;
    }

    public Movie getMovieAt(int position) {
        return movieList.get(position);
    }

    public void removeMovieAt(int position) {
        movieList.remove(position);
        notifyItemRemoved(position);
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView title, genre;
        ImageView poster, deleteButton;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.movieTitle);
            genre = itemView.findViewById(R.id.movieGenre);
            poster = itemView.findViewById(R.id.moviePoster);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
