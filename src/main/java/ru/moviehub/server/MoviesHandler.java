package ru.moviehub.server;

import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.moviehub.model.ErrorResponse;
import ru.moviehub.model.Movie;
import ru.moviehub.storage.MoviesStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MoviesHandler extends BaseHttpHandler {

    public MoviesHandler(MoviesStore store) {
        super(store);
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();

        if (path.equals("/movies")) {
            handleMovies(ex, method);
        } else if (path.startsWith("/movies/")) {
            handleById(ex, method, path);
        } else {
            sendJson(ex, 405, gson.toJson(new ErrorResponse("Метод не поддерживается")));
        }
    }

    private void handleById(HttpExchange ex, String method, String path) throws IOException {
        String idStr = path.substring("/movies/".length());
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            sendError(ex, 400, new ErrorResponse("Некорректный ID"));
            return;
        }

        if (method.equalsIgnoreCase("GET")) {
            Optional<Movie> movie = store.findById(id);
            if (movie.isPresent()) {
                sendJson(ex, 200, toJson(movie.get()));
            } else {
                sendError(ex, 404, new ErrorResponse("Фильм не найден"));
            }
        } else if (method.equalsIgnoreCase("DELETE")) {
            boolean deleted = store.delete(id);
            if (deleted) {
                sendNoContent(ex);
            } else {
                sendError(ex, 404, new ErrorResponse("Фильм не найден"));
            }
        } else {
            sendError(ex, 405, new ErrorResponse("Метод не поддерживается"));
        }
    }

    private void handleMovies(HttpExchange ex, String method) throws IOException {
        if (method.equalsIgnoreCase("GET")) {
            String query = ex.getRequestURI().getQuery();
            if (query != null && query.startsWith("year=")) {
                handleFilterByYear(ex, query);
            } else {
                sendJson(ex, 200, toJson(store.findAll()));
            }
        } else if (method.equalsIgnoreCase("POST")) {
            handlePost(ex);
        } else {
            sendJson(ex, 405, gson.toJson(new ErrorResponse("Метод не поддерживается")));
        }
    }

    private void handleFilterByYear(HttpExchange ex, String query) throws IOException {
        String yearParam = query.substring(5);
        try {
            int year = Integer.parseInt(yearParam);
            sendJson(ex, 200, toJson(store.findByYear(year)));
        } catch (NumberFormatException e) {
            sendError(ex, 400, new ErrorResponse("Некорректный параметр запроса - year"));
        }
    }

    private void handlePost(HttpExchange ex) throws IOException {
        String contentType = ex.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.contains("application/json")) {
            sendError(ex, 415, new ErrorResponse("Неподдерживаемый тип данных"));
            return;
        }

        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Movie movie;
        try {
            movie = gson.fromJson(body, Movie.class);
        } catch (JsonSyntaxException e) {
            sendError(ex, 422, new ErrorResponse("Некорректный JSON"));
            return;
        }

        List<String> errors = validate(movie);
        if (!errors.isEmpty()) {
            sendError(ex, 422, new ErrorResponse("Ошибка валидации", errors));
            return;
        }

        store.add(movie);
        sendJson(ex, 201, toJson(movie));
    }

    private List<String> validate(Movie movie) {
        List<String> errors = new ArrayList<>();
        if (movie.getTitle() == null || movie.getTitle().isBlank()) {
            errors.add("название не должно быть пустым");
        }
        if (movie.getTitle() != null && movie.getTitle().length() > 100) {
            errors.add("название не должно превышать 100 символов");
        }
        int currentYear = Year.now().getValue();
        if (movie.getYear() < 1888 || movie.getYear() > currentYear + 1) {
            errors.add("год должен быть между 1888 и " + (currentYear + 1));
        }
        return errors;
    }
}