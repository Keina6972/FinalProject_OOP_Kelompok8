package com.kelompok8.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScoreboardFacade {
    private static final String BASE_URL = "http://localhost:8080/api";
    private static final int TIMEOUT_MS = 3000;
    private static final String OFFLINE_MESSAGE = "Scoreboard offline";

    private final Json json;

    public ScoreboardFacade() {
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
    }

    private static class ScoreSubmission {
        private String playerName;
        private double completionTime;
        private double remainingHp;

        private ScoreSubmission() {}

        private ScoreSubmission(String playerName, double completionTime, double remainingHp) {
            this.playerName = playerName;
            this.completionTime = completionTime;
            this.remainingHp = remainingHp;
        }
    }

    public void checkHealth(Consumer<Boolean> onResult) {
        send(
            get("/health"),
            (status, body) -> {
                if (onResult != null) {
                    onResult.accept(status == HttpStatus.SC_OK);
                }
            },
            error -> {
                if (onResult != null) {
                    onResult.accept(false);
                }
            }
        );
    }

    public void submitScore(String playerName, double completionTime, double remainingHp,
                            Consumer<ScoreEntry> onSaved, Consumer<String> onError) {
        String safeName = (playerName == null || playerName.trim().isEmpty()) ? "Player" : playerName.trim();
        double safeTime = Math.max(0.01, completionTime);
        double safeHp = Math.max(0.0, remainingHp);

        HttpRequest request = new HttpRequestBuilder()
            .newRequest()
            .method(HttpMethods.POST)
            .url(BASE_URL + "/scores")
            .header("Content-Type", "application/json")
            .content(json.toJson(new ScoreSubmission(safeName, safeTime, safeHp)))
            .timeout(TIMEOUT_MS)
            .build();

        send(
            request,
            (status, body) -> {
                if (status == HttpStatus.SC_CREATED || status == HttpStatus.SC_OK) {
                    ScoreEntry saved = (body != null && !body.trim().isEmpty())
                        ? json.fromJson(ScoreEntry.class, body)
                        : null;
                    if (onSaved != null) {
                        onSaved.accept(saved);
                    }
                } else {
                    notifyError(onError, "Submit failed (HTTP " + status + ")");
                }
            },
            onError
        );
    }

    @SuppressWarnings("unchecked")
    public void fetchLeaderboard(int limit, Consumer<List<ScoreEntry>> onLoaded, Consumer<String> onError) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        send(
            get("/scores/leaderboard?limit=" + safeLimit),
            (status, body) -> {
                if (status == HttpStatus.SC_OK) {
                    List<ScoreEntry> result = new ArrayList<>();
                    if (body != null && !body.trim().isEmpty()) {
                        Array<ScoreEntry> entries = json.fromJson(Array.class, ScoreEntry.class, body);
                        if (entries != null) {
                            for (ScoreEntry entry : entries) {
                                if (entry != null) {
                                    result.add(entry);
                                }
                            }
                        }
                    }
                    if (onLoaded != null) {
                        onLoaded.accept(result);
                    }
                } else {
                    notifyError(onError, "Leaderboard failed (HTTP " + status + ")");
                }
            },
            onError
        );
    }

    private interface ResponseHandler {
        void handle(int status, String body);
    }

    private HttpRequest get(String path) {
        return new HttpRequestBuilder()
            .newRequest()
            .method(HttpMethods.GET)
            .url(BASE_URL + path)
            .timeout(TIMEOUT_MS)
            .build();
    }

    private void send(HttpRequest request, ResponseHandler onResponse, Consumer<String> onError) {
        if (Gdx.net == null) {
            onRenderThread(() -> notifyError(onError, OFFLINE_MESSAGE));
            return;
        }

        Gdx.net.sendHttpRequest(request, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String body = response.getResultAsString();
                onRenderThread(() -> {
                    try {
                        onResponse.handle(status, body);
                    } catch (RuntimeException e) {
                        notifyError(onError, "Unreadable reply from backend");
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                System.out.println("[ScoreboardFacade] Backend unreachable: " + t.getMessage());
                onRenderThread(() -> notifyError(onError, OFFLINE_MESSAGE));
            }

            @Override
            public void cancelled() {
                onRenderThread(() -> notifyError(onError, OFFLINE_MESSAGE));
            }
        });
    }

    private void onRenderThread(Runnable task) {
        if (Gdx.app != null) {
            Gdx.app.postRunnable(task);
        } else {
            task.run();
        }
    }

    private void notifyError(Consumer<String> onError, String message) {
        if (onError != null) {
            onError.accept(message);
        }
    }
}
