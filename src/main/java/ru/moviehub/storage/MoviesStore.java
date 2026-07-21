package ru.moviehub.storage;

import ru.moviehub.model.Movie;
import java.util.List;
import java.util.Optional;

public interface MoviesStore {
    Movie add(Movie movie);
    List<Movie> findAll();
    Optional<Movie> findById(Integer id);
    boolean delete(Integer id);
    List<Movie> findByYear(int year);
    void clear();
}