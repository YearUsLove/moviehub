package ru.moviehub.server;

import com.sun.net.httpserver.HttpServer;
import ru.moviehub.storage.InMemoryMoviesStore;
import ru.moviehub.storage.MoviesStore;

import java.io.IOException;
import java.net.InetSocketAddress;

public class MovieHubServer {
    private final HttpServer server;
    private final MoviesStore store;

    public MovieHubServer() {
        try {
            store = new InMemoryMoviesStore();
            server = HttpServer.create(new InetSocketAddress(8080), 0);

            // Единый обработчик для всех запросов к /movies
            server.createContext("/movies", new MoviesHandler(store));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать HTTP-сервер", e);
        }
    }

    public void start() {
        server.start();
        System.out.println("MovieHub сервер запущен на http://localhost:8080");
    }

    public void stop() {
        server.stop(0);
        System.out.println("MovieHub сервер остановлен");
    }

    public MoviesStore getStore() {
        return store;
    }
}