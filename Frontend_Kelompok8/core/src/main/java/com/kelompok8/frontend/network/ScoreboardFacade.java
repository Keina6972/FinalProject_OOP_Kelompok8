package com.kelompok8.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;

public class ScoreboardFacade {
    public enum BackendMode {
        LOCAL("LOCAL"),
        ONLINE("GLOBAL");

        private final String displayName;

        BackendMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private static final String DEFAULT_LOCAL_URL = "http://localhost:8080/api";
    private static final int LOCAL_TIMEOUT_MS = 5000;
    private static final int ONLINE_TIMEOUT_MS = 45000;
    private static final String OFFLINE_MESSAGE = "Scoreboard offline";
    private static final String ONLINE_NOT_CONFIGURED_MESSAGE = "Global server not configured";

    private final Json json;
    private BackendMode mode = BackendMode.LOCAL;
    private String localUrl = DEFAULT_LOCAL_URL;
    private String onlineUrl = "";
    private String authToken = null;

    public ScoreboardFacade() {
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
        loadConfiguration();
    }

    private static class AuthPayload {
        private String username;
        private String password;

        private AuthPayload() {}

        private AuthPayload(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    private static class ScoreSubmission {
        private double completionTime;
        private double remainingHp;

        private ScoreSubmission() {}

        private ScoreSubmission(double completionTime, double remainingHp) {
            this.completionTime = completionTime;
            this.remainingHp = remainingHp;
        }
    }

    private static class ApiError {
        private String error;

        private ApiError() {}
    }

    private void loadConfiguration() {
        if (Gdx.files == null) return;
        FileHandle file = Gdx.files.internal("backend.properties");
        if (!file.exists()) return;

        Properties props = new Properties();
        try (InputStream in = file.read()) {
            props.load(in);
            String configuredLocal = normalizeUrl(props.getProperty("backend.localUrl"));
            if (!configuredLocal.isEmpty()) {
                this.localUrl = configuredLocal;
            }
            this.onlineUrl = normalizeUrl(props.getProperty("backend.onlineUrl"));

            String configuredMode = props.getProperty("backend.mode");
            String modeLower = configuredMode != null ? configuredMode.trim().toLowerCase() : "";
            if ("online".equals(modeLower) || "global".equals(modeLower)) {
                this.mode = BackendMode.ONLINE;
            }
        } catch (IOException e) {
            System.out.println("[ScoreboardFacade] Failed to load backend.properties: " + e.getMessage());
        }
    }

    private String normalizeUrl(String rawUrl) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    public BackendMode getMode() {
        return mode;
    }

    public void setMode(BackendMode newMode) {
        if (newMode != null && newMode != this.mode) {
            this.mode = newMode;
            clearAuthToken();
        }
    }

    public BackendMode toggleMode() {
        setMode(mode == BackendMode.LOCAL ? BackendMode.ONLINE : BackendMode.LOCAL);
        return mode;
    }

    public boolean isOnlineConfigured() {
        return !onlineUrl.isEmpty();
    }

    public String getBaseUrl() {
        return (mode == BackendMode.ONLINE) ? onlineUrl : localUrl;
    }

    public void setAuthToken(String authToken) {
        this.authToken = (authToken == null || authToken.trim().isEmpty()) ? null : authToken.trim();
    }

    public void clearAuthToken() {
        this.authToken = null;
    }

    public boolean hasAuthToken() {
        return authToken != null && !authToken.isEmpty();
    }

    public void checkHealth(Consumer<Boolean> onResult) {
        sendRequest(HttpMethods.GET, "/health", null, false,
            (status, body) -> {
                if (onResult != null) onResult.accept(status == HttpStatus.SC_OK);
            },
            error -> {
                if (onResult != null) onResult.accept(false);
            });
    }

    public void register(String username, String password,
                         Consumer<AuthResult> onSuccess, Consumer<String> onError) {
        sendAuthRequest("/auth/register", username, password, onSuccess, onError, "Register failed");
    }

    public void login(String username, String password,
                      Consumer<AuthResult> onSuccess, Consumer<String> onError) {
        sendAuthRequest("/auth/login", username, password, onSuccess, onError, "Login failed");
    }

    private void sendAuthRequest(String path, String username, String password,
                                 Consumer<AuthResult> onSuccess, Consumer<String> onError,
                                 String errorPrefix) {
        String safeUser = username == null ? "" : username.trim();
        String safePass = password == null ? "" : password;
        sendRequest(HttpMethods.POST, path, new AuthPayload(safeUser, safePass), false,
            (status, body) -> {
                if (status == HttpStatus.SC_CREATED || status == HttpStatus.SC_OK) {
                    AuthResult result = (body != null && !body.trim().isEmpty())
                        ? json.fromJson(AuthResult.class, body)
                        : null;
                    if (result != null && result.getToken() != null) {
                        setAuthToken(result.getToken());
                    }
                    if (onSuccess != null) onSuccess.accept(result);
                } else {
                    notifyError(onError, extractErrorMessage(body, errorPrefix + " (HTTP " + status + ")"));
                }
            },
            onError);
    }

    public void submitScore(double completionTime, double remainingHp,
                            Consumer<ScoreEntry> onSaved, Consumer<String> onError) {
        if (!hasAuthToken()) {
            onRenderThread(() -> notifyError(onError, "Login required to submit score"));
            return;
        }

        double safeTime = Math.max(0.01, completionTime);
        double safeHp = Math.max(0.0, remainingHp);

        sendRequest(HttpMethods.POST, "/scores", new ScoreSubmission(safeTime, safeHp), true,
            (status, body) -> {
                if (status == HttpStatus.SC_CREATED || status == HttpStatus.SC_OK) {
                    ScoreEntry saved = (body != null && !body.trim().isEmpty())
                        ? json.fromJson(ScoreEntry.class, body)
                        : null;
                    if (onSaved != null) onSaved.accept(saved);
                } else {
                    notifyError(onError, extractErrorMessage(body, "Submit failed (HTTP " + status + ")"));
                }
            },
            onError);
    }

    @SuppressWarnings("unchecked")
    public void fetchLeaderboard(int limit, Consumer<List<ScoreEntry>> onLoaded, Consumer<String> onError) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        sendRequest(HttpMethods.GET, "/scores/leaderboard?limit=" + safeLimit, null, false,
            (status, body) -> {
                if (status == HttpStatus.SC_OK) {
                    List<ScoreEntry> result = new ArrayList<>();
                    if (body != null && !body.trim().isEmpty()) {
                        Array<ScoreEntry> entries = json.fromJson(Array.class, ScoreEntry.class, body);
                        if (entries != null) {
                            for (ScoreEntry entry : entries) {
                                if (entry != null) result.add(entry);
                            }
                        }
                    }
                    if (onLoaded != null) onLoaded.accept(result);
                } else {
                    notifyError(onError, extractErrorMessage(body, "Leaderboard failed (HTTP " + status + ")"));
                }
            },
            onError);
    }

    private interface ResponseHandler {
        void handle(int status, String body);
    }

    private void sendRequest(String method, String path, Object payload, boolean includeAuth,
                             ResponseHandler onResponse, Consumer<String> onError) {
        String baseUrl = getBaseUrl();
        if (baseUrl.isEmpty()) {
            onRenderThread(() -> notifyError(onError, ONLINE_NOT_CONFIGURED_MESSAGE));
            return;
        }
        if (Gdx.net == null) {
            onRenderThread(() -> notifyError(onError, OFFLINE_MESSAGE));
            return;
        }

        int timeoutMs = (mode == BackendMode.ONLINE) ? ONLINE_TIMEOUT_MS : LOCAL_TIMEOUT_MS;
        HttpRequestBuilder builder = new HttpRequestBuilder()
            .newRequest()
            .method(method)
            .url(baseUrl + path)
            .timeout(timeoutMs);

        if (payload != null) {
            builder.header("Content-Type", "application/json");
            builder.content(json.toJson(payload));
        }
        if (includeAuth && hasAuthToken()) {
            builder.header("Authorization", "Bearer " + authToken);
        }

        HttpRequest request = builder.build();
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

    private String extractErrorMessage(String body, String fallback) {
        if (body == null || body.trim().isEmpty()) return fallback;
        try {
            ApiError parsed = json.fromJson(ApiError.class, body);
            if (parsed != null && parsed.error != null && !parsed.error.trim().isEmpty()) {
                return parsed.error.trim();
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private void onRenderThread(Runnable task) {
        if (Gdx.app != null) Gdx.app.postRunnable(task);
        else task.run();
    }

    private void notifyError(Consumer<String> onError, String message) {
        if (onError != null) onError.accept(message);
    }
}
