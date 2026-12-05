package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.network.AuthResult;
import com.kelompok8.frontend.network.ScoreboardFacade;
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.function.Consumer;

public class AuthState extends GameState {
    private static final int FIELD_USERNAME = 0;
    private static final int FIELD_PASSWORD = 1;
    private static final int MAX_USERNAME_LENGTH = 16;
    private static final int MAX_PASSWORD_LENGTH = 32;

    private final GlyphLayout layout = new GlyphLayout();
    private final AnimatedMenuBackground animatedBg = new AnimatedMenuBackground();

    private final Rectangle panelBounds = new Rectangle(340f, 185f, 600f, 365f);
    private final Rectangle usernameBounds = new Rectangle(400f, 446f, 480f, 46f);
    private final Rectangle passwordBounds = new Rectangle(400f, 353f, 480f, 46f);
    private final Rectangle submitButton = new Rectangle(520f, 212f, 240f, 50f);
    private final Rectangle backButton = new Rectangle(370f, 90f, 210f, 50f);
    private final Rectangle switchModeButton = new Rectangle(610f, 90f, 300f, 50f);

    private final StringBuilder usernameBuffer = new StringBuilder();
    private final StringBuilder passwordBuffer = new StringBuilder();

    private boolean registerMode = false;
    private int activeField = FIELD_USERNAME;
    private boolean busy = false;
    private boolean disposed = false;
    private float cursorTimer = 0f;

    private String statusMessage = "Enter username & password";
    private Color statusColor = GothicUI.MUTED_SILVER;

    private int hoveredBottomIndex = -1;
    private boolean wasHoveredSubmit = false;

    public AuthState(GameStateManager gsm) {
        super(gsm);
    }

    @Override
    public void onEnter() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (busy || gsm.isTransitioning()) return false;
                if (keycode == Input.Keys.TAB) {
                    activeField = (activeField == FIELD_USERNAME) ? FIELD_PASSWORD : FIELD_USERNAME;
                    cursorTimer = 0f;
                    AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
                    return true;
                }
                if (keycode == Input.Keys.ENTER) {
                    if (activeField == FIELD_USERNAME && passwordBuffer.length() == 0) {
                        activeField = FIELD_PASSWORD;
                        cursorTimer = 0f;
                        AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
                    } else {
                        submitForm();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyTyped(char character) {
                if (busy || gsm.isTransitioning()) return false;
                if (character == '\b') {
                    StringBuilder target = (activeField == FIELD_USERNAME) ? usernameBuffer : passwordBuffer;
                    if (target.length() > 0) {
                        target.deleteCharAt(target.length() - 1);
                        AudioManager.getInstance().play(SoundType.UI_TYPE, 0.35f, 0.08f);
                    }
                    return true;
                }
                if (character == '\r' || character == '\n' || character == '\t') return true;

                if (activeField == FIELD_USERNAME) {
                    if (isAllowedUsernameChar(character) && usernameBuffer.length() < MAX_USERNAME_LENGTH) {
                        usernameBuffer.append(character);
                        AudioManager.getInstance().play(SoundType.UI_TYPE, 0.35f, 0.08f);
                    }
                } else if (character >= 32 && character <= 126 && passwordBuffer.length() < MAX_PASSWORD_LENGTH) {
                    passwordBuffer.append(character);
                    AudioManager.getInstance().play(SoundType.UI_TYPE, 0.35f, 0.08f);
                }
                return true;
            }
        });
    }

    private boolean isAllowedUsernameChar(char c) {
        return Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-';
    }

    @Override
    public void update(float dt) {
        animatedBg.update(dt, gsm.getMouseWorldPos());
        cursorTimer += dt;
        if (gsm.isTransitioning()) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && !busy) {
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            goBackToMenu();
            return;
        }

        Vector2 mouse = gsm.getMouseWorldPos();
        boolean hoveredSubmit = submitButton.contains(mouse.x, mouse.y);
        if (hoveredSubmit && !wasHoveredSubmit) AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        wasHoveredSubmit = hoveredSubmit;

        int currentBottomHover = -1;
        if (backButton.contains(mouse.x, mouse.y)) currentBottomHover = 0;
        else if (switchModeButton.contains(mouse.x, mouse.y)) currentBottomHover = 1;

        if (currentBottomHover != -1 && currentBottomHover != hoveredBottomIndex) {
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }
        hoveredBottomIndex = currentBottomHover;

        if (!Gdx.input.justTouched() || busy) return;

        if (usernameBounds.contains(mouse.x, mouse.y)) {
            activeField = FIELD_USERNAME;
            cursorTimer = 0f;
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.45f, 0.03f);
        } else if (passwordBounds.contains(mouse.x, mouse.y)) {
            activeField = FIELD_PASSWORD;
            cursorTimer = 0f;
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.45f, 0.03f);
        } else if (hoveredSubmit) {
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            submitForm();
        } else if (currentBottomHover == 0) {
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            goBackToMenu();
        } else if (currentBottomHover == 1) {
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            registerMode = !registerMode;
            statusMessage = registerMode ? "Create new account (min 6 char password)" : "Sign in with your account";
            statusColor = GothicUI.MUTED_SILVER;
        }
    }

    private void submitForm() {
        if (busy) return;
        String username = usernameBuffer.toString().trim();
        String password = passwordBuffer.toString();

        if (username.length() < 3) {
            setStatus("Username must be at least 3 characters", GothicUI.CRIMSON_ROSE);
            return;
        }
        if (registerMode && password.length() < 6) {
            setStatus("Password must be at least 6 characters", GothicUI.CRIMSON_ROSE);
            return;
        }
        if (!registerMode && password.isEmpty()) {
            setStatus("Password is required", GothicUI.CRIMSON_ROSE);
            return;
        }

        busy = true;
        setStatus(registerMode ? "Creating account..." : "Signing in...", GothicUI.LANTERN_AMBER);

        Consumer<AuthResult> onSuccess = result -> {
            if (disposed) return;
            busy = false;
            gsm.setAuthSession(result);
            AudioManager.getInstance().play(SoundType.UI_CONFIRM, 0.60f, 0.03f);
            goBackToMenu();
        };
        Consumer<String> onError = err -> {
            if (disposed) return;
            busy = false;
            setStatus(err, GothicUI.CRIMSON_ROSE);
        };

        if (registerMode) {
            gsm.getScoreboard().register(username, password, onSuccess, onError);
        } else {
            gsm.getScoreboard().login(username, password, onSuccess, onError);
        }
    }

    private void setStatus(String message, Color color) {
        this.statusMessage = message;
        this.statusColor = color;
    }

    private void goBackToMenu() {
        gsm.transitionTo(new MenuState(gsm), ScreenTransition.Style.ABYSS_FADE, 0.30f, 0.30f);
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();

        batch.begin();
        if (ui.mainMenuBg != null) {
            animatedBg.render(batch, ui.mainMenuBg, screenW, WorldConfig.WORLD_HEIGHT);
        }
        batch.end();

        GothicUI.drawPanel(shape, panelBounds, 1f);
        drawInputFieldBox(shape, usernameBounds, activeField == FIELD_USERNAME);
        drawInputFieldBox(shape, passwordBounds, activeField == FIELD_PASSWORD);

        batch.begin();

        String title = registerMode ? "REGISTER ACCOUNT" : "ACCOUNT LOGIN";
        layout.setText(fonts.titleFont, title);
        fonts.titleFont.setColor(GothicUI.ASHEN_SILVER);
        fonts.titleFont.draw(batch, title, (screenW - layout.width) / 2f, 638f);

        ScoreboardFacade.BackendMode mode = gsm.getScoreboard().getMode();
        String serverInfo = (mode == ScoreboardFacade.BackendMode.ONLINE && !gsm.getScoreboard().isOnlineConfigured())
            ? "SERVER: GLOBAL (URL NOT CONFIGURED)"
            : "SERVER: " + mode.getDisplayName();
        layout.setText(fonts.smallFont, serverInfo);
        fonts.smallFont.setColor(GothicUI.LANTERN_AMBER);
        fonts.smallFont.draw(batch, serverInfo, (screenW - layout.width) / 2f, 584f);

        fonts.smallFont.setColor(GothicUI.LANTERN_AMBER);
        fonts.smallFont.draw(batch, "USERNAME", usernameBounds.x, 515f);
        fonts.smallFont.draw(batch, "PASSWORD", passwordBounds.x, 422f);

        boolean showCursor = ((int) (cursorTimer * 2.2f) % 2 == 0) && !busy;
        String userCursor = (activeField == FIELD_USERNAME && showCursor) ? "|" : "";
        String passCursor = (activeField == FIELD_PASSWORD && showCursor) ? "|" : "";

        drawFieldText(batch, fonts.bodyFont, usernameBounds, usernameBuffer + userCursor,
            usernameBuffer.length() == 0 && activeField != FIELD_USERNAME ? "3-16 chars" : null,
            activeField == FIELD_USERNAME);
        drawFieldText(batch, fonts.bodyFont, passwordBounds, "*".repeat(passwordBuffer.length()) + passCursor,
            passwordBuffer.length() == 0 && activeField != FIELD_PASSWORD ? "min 6 chars" : null,
            activeField == FIELD_PASSWORD);

        if (statusMessage != null && !statusMessage.isEmpty()) {
            layout.setText(fonts.smallFont, statusMessage);
            fonts.smallFont.setColor(statusColor);
            fonts.smallFont.draw(batch, statusMessage, (screenW - layout.width) / 2f, 318f);
        }

        String submitText = busy ? "PLEASE WAIT..." : (registerMode ? "REGISTER" : "LOGIN");
        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, submitText, submitButton, wasHoveredSubmit, 1f);
        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, "BACK", backButton, hoveredBottomIndex == 0, 1f);
        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui,
            registerMode ? "GO TO LOGIN" : "GO TO REGISTER", switchModeButton, hoveredBottomIndex == 1, 1f);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawInputFieldBox(ShapeRenderer shape, Rectangle rect, boolean focused) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0.03f, 0.02f, 0.04f, 0.90f);
        shape.rect(rect.x, rect.y, rect.width, rect.height);
        shape.end();
        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(focused ? GothicUI.CRIMSON_ROSE : GothicUI.IRON_BORDER);
        shape.rect(rect.x, rect.y, rect.width, rect.height);
        shape.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawFieldText(SpriteBatch batch, BitmapFont font, Rectangle rect,
                               String value, String placeholder, boolean focused) {
        String text = (placeholder != null) ? placeholder : value;
        layout.setText(font, text);
        font.setColor(placeholder != null ? GothicUI.MUTED_SILVER
            : (focused ? GothicUI.ASHEN_SILVER : GothicUI.MUTED_SILVER));
        font.draw(batch, text, rect.x + 14f, rect.y + (rect.height + layout.height) / 2f - 2f);
    }

    @Override
    public void dispose() {
        disposed = true;
        animatedBg.dispose();
        Gdx.input.setInputProcessor(null);
    }
}
