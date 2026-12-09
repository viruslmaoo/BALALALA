package com.cracktier;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/** Tiny client for https://cracktier.onrender.com/api. Every call is async, so it never freezes the game. */
public final class Api {
    public static final String BASE = "https://cracktier.onrender.com/api";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private Api() {}

    /** GET /api + path. Completes with the JSON, with null on 404, or exceptionally on any other error. */
    public static CompletableFuture<JsonObject> get(String path) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(30)) // free Render can be slow to wake up
                .GET().build();
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(res -> {
            if (res.statusCode() == 404) return null;
            if (res.statusCode() != 200) throw new RuntimeException("HTTP " + res.statusCode());
            return JsonParser.parseString(res.body()).getAsJsonObject();
        });
    }
}
