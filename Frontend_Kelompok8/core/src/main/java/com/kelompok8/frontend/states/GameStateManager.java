package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.network.AuthResult;
import com.kelompok8.frontend.network.ScoreboardFacade;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.Stack;

public class GameStateManager {
    private final Stack<GameState> states;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Vector2 mouseWorldPos = new Vector2();
    private final ScoreboardFacade scoreboard;
    private final ScreenTransition transition;
    private String playerName = "Player";
    private String userId = null;
    private String authToken = null;

    public GameStateManager() {
        this.states = new Stack<>();
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WorldConfig.WORLD_WIDTH, WorldConfig.WORLD_HEIGHT, camera);
        this.viewport.apply(true);
        this.scoreboard = new ScoreboardFacade();
        this.transition = new ScreenTransition();
    }

    public ScoreboardFacade getScoreboard() {
        return scoreboard;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = (playerName == null || playerName.trim().isEmpty()) ? "Player" : playerName.trim();
    }

    public boolean isLoggedIn() {
        return authToken != null && !authToken.isEmpty() && scoreboard.hasAuthToken();
    }

    public String getAuthToken() {
        return authToken;
    }

    public String getUserId() {
        return userId;
    }

    public void setAuthSession(AuthResult result) {
        if (result == null || result.getToken() == null || result.getToken().trim().isEmpty()) {
            clearAuthSession();
            return;
        }
        this.authToken = result.getToken().trim();
        this.userId = result.getUserId();
        setPlayerName(result.getUsername());
        scoreboard.setAuthToken(this.authToken);
    }

    public void clearAuthSession() {
        this.authToken = null;
        this.userId = null;
        this.playerName = "Player";
        scoreboard.clearAuthToken();
    }

    public ScoreboardFacade.BackendMode toggleBackendMode() {
        clearAuthSession();
        return scoreboard.toggleMode();
    }

    public boolean isTransitioning() {
        return transition.isActive();
    }

    public void push(GameState state) {
        states.push(state);
        if (state != null) {
            state.onEnter();
        }
    }

    public void pop() {
        if (!states.isEmpty()) {
            states.pop().dispose();
        }
    }

    public void setState(GameState state) {
        transition.cancel();
        swapStateImmediate(state);
    }

    public void transitionTo(GameState nextState) {
        transitionTo(nextState, ScreenTransition.Style.ABYSS_FADE, 0.42f, 0.42f);
    }

    public void transitionTo(GameState nextState, ScreenTransition.Style style,
                             float fadeOutDuration, float fadeInDuration) {
        transition.start(nextState, style, fadeOutDuration, fadeInDuration);
    }

    private void swapStateImmediate(GameState state) {
        if (!states.isEmpty()) {
            states.pop().dispose();
        }
        if (state != null) {
            states.push(state);
            state.onEnter();
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public Vector2 getMouseWorldPos() {
        mouseWorldPos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouseWorldPos);
        return mouseWorldPos;
    }

    public Viewport getViewport() {
        return viewport;
    }

    public void update(float dt) {
        AudioManager.getInstance().update(dt);
        transition.update(dt);

        if (transition.consumeReadyToSwap()) {
            swapStateImmediate(transition.takeNextState());
        }

        if (!states.isEmpty()) {
            states.peek().update(dt);
        }
    }

    public void render(SpriteBatch batch, ShapeRenderer shape) {
        viewport.apply();
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shape.setProjectionMatrix(camera.combined);

        if (!states.isEmpty()) {
            states.peek().render(batch, shape);
        }

        transition.render(shape);
    }

    public void dispose() {
        transition.cancel();
        while (!states.isEmpty()) {
            states.pop().dispose();
        }
    }
}
