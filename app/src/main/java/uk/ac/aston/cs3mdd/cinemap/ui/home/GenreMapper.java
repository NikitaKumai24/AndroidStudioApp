package uk.ac.aston.cs3mdd.cinemap.ui.home;

import java.util.*;

public class GenreMapper {
    private static final Map<Integer, String> GENRES = new HashMap<>();

    static {
        GENRES.put(28, "Action");
        GENRES.put(12, "Adventure");
        GENRES.put(16, "Animation");
        GENRES.put(35, "Comedy");
        GENRES.put(80, "Crime");
        GENRES.put(99, "Documentary");
        GENRES.put(18, "Drama");
        GENRES.put(10751, "Family");
        GENRES.put(14, "Fantasy");
        GENRES.put(36, "History");
        GENRES.put(27, "Horror");
        GENRES.put(10402, "Music");
        GENRES.put(9648, "Mystery");
        GENRES.put(10749, "Romance");
        GENRES.put(878, "Sci-Fi");
        GENRES.put(10770, "TV Movie");
        GENRES.put(53, "Thriller");
        GENRES.put(10752, "War");
        GENRES.put(37, "Western");
    }

    public static String getGenres(List<Integer> ids) {
        List<String> names = new ArrayList<>();
        for (Integer id : ids) {
            String name = GENRES.get(id);
            if (name != null) {
                names.add(name);
            }
        }
        return String.join(", ", names);
    }

    public static boolean hasGenre(List<Integer> genreIds, String genreName) {
        for (Integer id : genreIds) {
            String name = GENRES.get(id);
            if (name != null && name.equalsIgnoreCase(genreName)) {
                return true;
            }
        }
        return false;
    }

}
