package ru.moviehub.storage;

import ru.moviehub.model.Movie;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class InMemoryMoviesStore implements MoviesStore {
    private final Map<Integer, Movie> movies = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    @Override
    public Movie add(Movie movie) {
        int newId = idGenerator.incrementAndGet();
        movie.setId(newId);
        movies.put(newId, movie);
        return movie;
    }

    @Override
    public List<Movie> findAll() {
        return new ArrayList<>(movies.values());
    }

    @Override
    public Optional<Movie> findById(Integer id) {
        return Optional.ofNullable(movies.get(id));
    }

    @Override
    public boolean delete(Integer id) {
        return movies.remove(id) != null;
    }

    @Override
    public List<Movie> findByYear(int year) {
        return movies.values().stream()
                .filter(movie -> movie.getYear() == year)
                .collect(Collectors.toList());
    }

    @Override
    public void clear() {
        movies.clear();
    }
}