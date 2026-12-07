package com.github.qipioty.judobot.ijf;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class IjfApiClient {

    private static final String BASE_URL = "https://ijf.org/api/v2";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    private static final int CACHE_MAX_SIZE = 500;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final Map<String, CachedResponse> cache = new ConcurrentHashMap<>();

    private record CachedResponse(String body, Instant expiresAt) {
    }

    public String get(String path) {
        CachedResponse cached = cache.get(path);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return cached.body();
        }
        String body = fetch(path);
        if (cache.size() >= CACHE_MAX_SIZE) {
            cache.clear();
        }
        cache.put(path, new CachedResponse(body, Instant.now().plus(CACHE_TTL)));
        return body;
    }

    private String fetch(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IjfApiException(
                        "IJF API вернул статус " + response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new IjfApiException("Не удалось обратиться к IJF API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IjfApiException("Запрос к IJF API был прерван", e);
        }
    }
}