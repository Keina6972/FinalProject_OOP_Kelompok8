package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.network.ScoreboardFacade;
import com.kelompok8.frontend.ui.AnimatedLogo;
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;

public class MenuState extends GameState {
    private static final int OPTION_ACCOUNT = 0;
    private static final int OPTION_PLAY = 1;
    private static final int OPTION_LEADERBOARD = 2;
    private static final int OPTION_SERVER = 3;
    private static final int OPTION_COUNT = 4;

    private final GlyphLayout layout;
    private final Rectangle accountButtonBounds;
    private final Rectangle playButtonBounds;
    private final Rectangle leaderboardButtonBounds;
    private final Rectangle serverButtonBounds;
    private final AnimatedLogo animatedLogo;
    private final AnimatedMenuBackground animatedBg;

    private int selectedOption = OPTION_PLAY;
    private boolean wasHoveredAccount = false;
    private boolean wasHoveredPlay = false;
    private boolean wasHoveredLeaderboard = false;
    private boolean wasHoveredServer = false;

    private String playNotice = null;
    private float playNoticeTimer = 0f;

    public MenuState(GameStateManager gsm) {
        super(gsm);
        this.layout = new GlyphLayout();
        this.animatedLogo = new AnimatedLogo();
        this.animatedBg = new AnimatedMenuBackground();

        float screenW = WorldConfig.WORLD_WIDTH;

        float accWidth = 380f;
        float accHeight = 48f;
        this.accountButtonBounds = new Rectangle((screenW - accWidth) / 2f, 396f, accWidth, accHeight);

        float playWidth = 260f;
        float playHeight = 52f;
        this.playButtonBounds = new Rectangle((screenW - playWidth) / 2f, 330f, playWidth, playHeight);

        float lbWidth = 300f;
        float lbHeight = 50f;
        this.leaderboardButtonBounds = new Rectangle((screenW - lbWidth) / 2f, 266f, lbWidth, lbHeight);

        float srvWidth = 300f;
        float srvHeight = 44f;
        this.serverButtonBounds = new Rectangle((screenW - srvWidth) / 2f, 208f, srvWidth, srvHeight);

        AudioManager.getInstance().playMenuBgm();
    }

    @Override
    public void update(float dt) {
        animatedBg.update(dt, gsm.getMouseWorldPos());
        animatedLogo.update(dt);
        if (playNoticeTimer > 0f) {
            playNoticeTimer = Math.max(0f, playNoticeTimer - dt);
            if (playNoticeTimer <= 0f) {
                playNotice = null;
            }
        }

        if (animatedLogo.isExiting()) {
            if (animatedLogo.isExitFinished() && !gsm.isTransitioning()) {
                gsm.transitionTo(
                    new PlayState(gsm),
                    ScreenTransition.Style.ABYSS_FADE,
                    0.45f,
                    0.45f
                );
            }
            return;
        }

        if (gsm.isTransitioning()) {
            return;
        }

        Vector2 mouse = gsm.getMouseWorldPos();
        boolean hoveredAccount = accountButtonBounds.contains(mouse.x, mouse.y);
        boolean hoveredPlay = playButtonBounds.contains(mouse.x, mouse.y);
        boolean hoveredLeaderboard = leaderboardButtonBounds.contains(mouse.x, mouse.y);
        boolean hoveredServer = serverButtonBounds.contains(mouse.x, mouse.y);

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedOption = (selectedOption - 1 + OPTION_COUNT) % OPTION_COUNT;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedOption = (selectedOption + 1) % OPTION_COUNT;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        if (hoveredAccount && !wasHoveredAccount) {
            selectedOption = OPTION_ACCOUNT;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (hoveredPlay && !wasHoveredPlay) {
            selectedOption = OPTION_PLAY;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (hoveredLeaderboard && !wasHoveredLeaderboard) {
            selectedOption = OPTION_LEADERBOARD;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (hoveredServer && !wasHoveredServer) {
            selectedOption = OPTION_SERVER;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        wasHoveredAccount = hoveredAccount;
        wasHoveredPlay = hoveredPlay;
        wasHoveredLeaderboard = hoveredLeaderboard;
        wasHoveredServer = hoveredServer;

        boolean clicked = (hoveredAccount || hoveredPlay || hoveredLeaderboard || hoveredServer)
            && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            if (clicked) {
                if (hoveredAccount) selectedOption = OPTION_ACCOUNT;
                else if (hoveredPlay) selectedOption = OPTION_PLAY;
                else if (hoveredLeaderboard) selectedOption = OPTION_LEADERBOARD;
                else if (hoveredServer) selectedOption = OPTION_SERVER;
            }

            if (selectedOption == OPTION_ACCOUNT) {
                AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
                if (gsm.isLoggedIn()) {
                    gsm.clearAuthSession();
                } else {
                    gsm.transitionTo(
                        new AuthState(gsm),
                        ScreenTransition.Style.ABYSS_FADE,
                        0.30f,
                        0.30f
                    );
                }
            } else if (selectedOption == OPTION_PLAY) {
                if (!gsm.isLoggedIn()) {
                    AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
                    playNotice = "Please login or register first!";
                    playNoticeTimer = 3.0f;
                } else {
                    AudioManager.getInstance().play(SoundType.UI_PLAY_START, 0.80f, 0.02f);
                    AudioManager.getInstance().fadeOutBgm(0.65f);
                    animatedLogo.startExit();
                }
            } else if (selectedOption == OPTION_LEADERBOARD) {
                AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
                gsm.transitionTo(
                    new LeaderboardState(gsm),
                    ScreenTransition.Style.ABYSS_FADE,
                    0.30f,
                    0.30f
                );
            } else {
                AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
                gsm.toggleBackendMode();
            }
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;
        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();
        float uiAlpha = animatedLogo.getUiAlpha();

        if (ui.btnNormalPatch == null) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(selectedOption == OPTION_ACCOUNT ? Color.GOLD : Color.DARK_GRAY);
            shape.rect(accountButtonBounds.x, accountButtonBounds.y, accountButtonBounds.width, accountButtonBounds.height);
            shape.setColor(selectedOption == OPTION_PLAY ? Color.GOLD : Color.ROYAL);
            shape.rect(playButtonBounds.x, playButtonBounds.y, playButtonBounds.width, playButtonBounds.height);
            shape.setColor(selectedOption == OPTION_LEADERBOARD ? Color.GOLD : Color.ROYAL);
            shape.rect(leaderboardButtonBounds.x, leaderboardButtonBounds.y, leaderboardButtonBounds.width, leaderboardButtonBounds.height);
            shape.setColor(selectedOption == OPTION_SERVER ? Color.GOLD : Color.DARK_GRAY);
            shape.rect(serverButtonBounds.x, serverButtonBounds.y, serverButtonBounds.width, serverButtonBounds.height);
            shape.end();
        }

        batch.begin();

        if (ui.mainMenuBg != null) {
            animatedBg.render(batch, ui.mainMenuBg, screenW, screenH);
        }

        // 1. Logo Game Teranimasi (IN -> IDLE -> OUT)
        if (ui.gameLogo != null) {
            animatedLogo.render(batch, ui.gameLogo, screenW / 2f, screenH * 0.79f, 350f);
        } else {
            BitmapFont titleFont = fonts.titleFont;
            String title = "LAST PENANCE";
            layout.setText(titleFont, title);
            titleFont.setColor(1f, 1f, 1f, uiAlpha);
            titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.77f);
        }

        // 2. Tombol Akun (Login / Register atau Logout)
        String accountLabel = gsm.isLoggedIn()
            ? "LOGOUT (" + gsm.getPlayerName() + ")"
            : "LOGIN / REGISTER";
        drawMenuButton(batch, fonts.bodyFont, ui, accountLabel, accountButtonBounds, selectedOption == OPTION_ACCOUNT, uiAlpha);

        // 3. Tombol PLAY, LEADERBOARD & SERVER MODE
        drawMenuButton(batch, fonts.buttonFont, ui, "PLAY", playButtonBounds, selectedOption == OPTION_PLAY, uiAlpha);
        drawMenuButton(batch, fonts.buttonFont, ui, "LEADERBOARD", leaderboardButtonBounds, selectedOption == OPTION_LEADERBOARD, uiAlpha);

        ScoreboardFacade.BackendMode mode = gsm.getScoreboard().getMode();
        String serverLabel = "SERVER: " + mode.getDisplayName();
        drawMenuButton(batch, fonts.smallFont, ui, serverLabel, serverButtonBounds, selectedOption == OPTION_SERVER, uiAlpha);

        if (playNotice != null && playNoticeTimer > 0f) {
            float fadeAlpha = Math.min(1f, playNoticeTimer / 0.6f) * uiAlpha;
            layout.setText(fonts.smallFont, playNotice);
            fonts.smallFont.setColor(1.0f, 0.48f, 0.44f, fadeAlpha);
            fonts.smallFont.draw(batch, playNotice, (screenW - layout.width) / 2f, 176f);
        }

        // 4. Panduan Kontrol dengan Ikon Keycap
        drawControlsBar(batch, fonts.smallFont, ui, screenW, screenH * 0.15f, uiAlpha);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawMenuButton(SpriteBatch batch, BitmapFont font, UIAssets ui,
                                String text, Rectangle rect, boolean isSelected, float alpha) {
        NinePatch activePatch = isSelected ? ui.btnHoverPatch : ui.btnNormalPatch;
        if (activePatch != null) {
            if (isSelected) {
                batch.setColor(0.92f, 0.14f, 0.16f, 0.55f * alpha);
                activePatch.draw(batch, rect.x - 4f, rect.y - 3f, rect.width + 8f, rect.height + 6f);
                batch.setColor(1.0f, 0.78f, 0.76f, alpha);
            } else {
                batch.setColor(0.76f, 0.76f, 0.82f, alpha);
            }
            activePatch.draw(batch, rect.x, rect.y, rect.width, rect.height);
        }

        layout.setText(font, text);
        if (isSelected) {
            font.setColor(1.0f, 0.48f, 0.44f, alpha);
        } else {
            font.setColor(0.894f, 0.875f, 0.875f, alpha);
        }
        font.draw(
            batch,
            text,
            rect.x + (rect.width - layout.width) / 2f,
            rect.y + (rect.height + layout.height) / 2f - 2f
        );
    }

    private void drawControlsBar(SpriteBatch batch, BitmapFont font, UIAssets ui,
                                 float screenW, float centerY, float alpha) {
        if (ui.keyUp == null) {
            String fallback = "Arrow Keys: Move / Aim   |   Z / Space: Jump   |   X: Shoot   |   Tab: Switch Weapon   |   Shift: Dash";
            layout.setText(font, fallback);
            font.setColor(Color.LIGHT_GRAY.r, Color.LIGHT_GRAY.g, Color.LIGHT_GRAY.b, alpha);
            font.draw(batch, fallback, (screenW - layout.width) / 2f, centerY);
            return;
        }

        float iconSize = 24f;
        float keyGap = 3f;
        float labelGap = 7f;
        float groupGap = 22f;

        String[] labels = {"Move", "Jump", "Shoot", "Switch Weapon", "Dash"};
        float[] labelWidths = new float[labels.length];
        for (int i = 0; i < labels.length; i++) {
            layout.setText(font, labels[i]);
            labelWidths[i] = layout.width;
        }

        String slash = "/";
        layout.setText(font, slash);
        float slashW = layout.width;
        float slashGap = 4f;

        float moveGroupW = (iconSize * 4 + keyGap * 3) + labelGap + labelWidths[0];
        float jumpGroupW = (ui.keySpace != null)
            ? (iconSize + slashGap + slashW + slashGap + iconSize + labelGap + labelWidths[1])
            : (iconSize + labelGap + labelWidths[1]);
        float xGroupW = iconSize + labelGap + labelWidths[2];
        float tabGroupW = iconSize + labelGap + labelWidths[3];
        float shiftGroupW = iconSize + labelGap + labelWidths[4];

        float totalW = moveGroupW + jumpGroupW + xGroupW + tabGroupW + shiftGroupW + (groupGap * 4);
        float cursorX = (screenW - totalW) / 2f;
        float iconY = centerY - iconSize / 2f;

        batch.setColor(1f, 1f, 1f, alpha);
        font.setColor(Color.LIGHT_GRAY.r, Color.LIGHT_GRAY.g, Color.LIGHT_GRAY.b, alpha);

        TextureRegion[] arrows = {ui.keyLeft, ui.keyDown, ui.keyUp, ui.keyRight};
        for (int i = 0; i < arrows.length; i++) {
            batch.draw(arrows[i], cursorX, iconY, iconSize, iconSize);
            cursorX += iconSize + (i < arrows.length - 1 ? keyGap : labelGap);
        }
        cursorX = drawControlLabel(batch, font, labels[0], cursorX, centerY) + groupGap;

        batch.draw(ui.keyZ, cursorX, iconY, iconSize, iconSize);
        cursorX += iconSize;
        if (ui.keySpace != null) {
            cursorX += slashGap;
            cursorX = drawControlLabel(batch, font, slash, cursorX, centerY) + slashGap;
            batch.draw(ui.keySpace, cursorX, iconY, iconSize, iconSize);
            cursorX += iconSize;
        }
        cursorX = drawControlLabel(batch, font, labels[1], cursorX + labelGap, centerY) + groupGap;

        cursorX = drawSingleKeyGroup(batch, font, ui.keyX, labels[2], cursorX, iconY, centerY, iconSize, labelGap) + groupGap;
        cursorX = drawSingleKeyGroup(batch, font, ui.keyTab, labels[3], cursorX, iconY, centerY, iconSize, labelGap) + groupGap;
        drawSingleKeyGroup(batch, font, ui.keyShift, labels[4], cursorX, iconY, centerY, iconSize, labelGap);
    }

    private float drawSingleKeyGroup(SpriteBatch batch, BitmapFont font, TextureRegion key, String label,
                                     float startX, float iconY, float centerY, float iconSize, float labelGap) {
        batch.draw(key, startX, iconY, iconSize, iconSize);
        return drawControlLabel(batch, font, label, startX + iconSize + labelGap, centerY);
    }

    private float drawControlLabel(SpriteBatch batch, BitmapFont font, String text, float x, float centerY) {
        layout.setText(font, text);
        font.draw(batch, text, x, centerY + layout.height / 2f);
        return x + layout.width;
    }

    @Override
    public void dispose() {
        animatedBg.dispose();
        Gdx.input.setInputProcessor(null);
    }
}
