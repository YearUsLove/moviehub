package ru.moviehub;

import ru.moviehub.server.MovieHubServer;

public class MovieHubApp {
    public static void main(String[] args) {
        MovieHubServer server = new MovieHubServer();
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        System.out.println("MovieHub API готов к работе!");
    }
}