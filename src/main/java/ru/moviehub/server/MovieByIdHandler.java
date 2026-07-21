package ru.moviehub.server;

import com.sun.net.httpserver.HttpExchange;
import ru.moviehub.model.ErrorResponse;
import ru.moviehub.model.Movie;
import ru.moviehub.storage.MoviesStore;

import java.io.IOException;
import java.util.Optional;

public class MovieByIdHandler extends BaseHttpHandler {

    public MovieByIdHandler(MoviesStore store) {
        super(store);
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String idStr = path.substring("/movies/".length());

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            sendError(ex, 400, new ErrorResponse("Некорректный ID"));
            return;
        }

        if (method.equalsIgnoreCase("GET")) {
            handleGetById(ex, id);
        } else if (method.equalsIgnoreCase("DELETE")) {
            handleDeleteById(ex, id);
        } else {
            sendError(ex, 405, new ErrorResponse("Метод не поддерживается"));
        }
    }

    private void handleGetById(HttpExchange ex, int id) throws IOException {
        Optional<Movie> movie = store.findById(id);
        if (movie.isPresent()) {
            sendJson(ex, 200, toJson(movie.get()));
        } else {
            sendError(ex, 404, new ErrorResponse("Фильм не найден"));
        }
    }

    private void handleDeleteById(HttpExchange ex, int id) throws IOException {
        boolean deleted = store.delete(id);
        if (deleted) {
            sendNoContent(ex);
        } else {
            sendError(ex, 404, new ErrorResponse("Фильм не найден"));
        }
    }
}