package ru.moviehub.server;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.moviehub.model.ErrorResponse;
import ru.moviehub.model.Movie;
import ru.moviehub.storage.MoviesStore;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public abstract class BaseHttpHandler implements HttpHandler {
    protected static final String CT_JSON = "application/json; charset=UTF-8";
    protected final MoviesStore store;
    protected final Gson gson;

    public BaseHttpHandler(MoviesStore store) {
        this.store = store;
        this.gson = new Gson();
    }

    protected void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", CT_JSON);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void sendNoContent(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Content-Type", CT_JSON);
        ex.sendResponseHeaders(204, -1);
    }

    protected void sendError(HttpExchange ex, int status, ErrorResponse error) throws IOException {
        sendJson(ex, status, gson.toJson(error));
    }

    protected String toJson(List<Movie> movies) {
        return gson.toJson(movies);
    }

    protected String toJson(Movie movie) {
        return gson.toJson(movie);
    }
}