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
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;

public class MenuState extends GameState {
    private final GlyphLayout layout;
    private final Rectangle playButtonBounds;
    private final Rectangle leaderboardButtonBounds;
    private int selectedOption = 0; // 0 = PLAY, 1 = LEADERBOARD
    private boolean wasHoveredPlay = false;
    private boolean wasHoveredLeaderboard = false;

    public MenuState(GameStateManager gsm) {
        super(gsm);
        this.layout = new GlyphLayout();

        float playWidth = 240f;
        float playHeight = 60f;
        float playX = (WorldConfig.WORLD_WIDTH - playWidth) / 2f;
        float playY = WorldConfig.WORLD_HEIGHT * 0.45f;
        this.playButtonBounds = new Rectangle(playX, playY, playWidth, playHeight);

        float lbWidth = 260f;
        float lbHeight = 56f;
        float lbX = (WorldConfig.WORLD_WIDTH - lbWidth) / 2f;
        float lbY = WorldConfig.WORLD_HEIGHT * 0.32f;
        this.leaderboardButtonBounds = new Rectangle(lbX, lbY, lbWidth, lbHeight);

        AudioManager.getInstance().playMenuBgm();
    }

    @Override
    public void update(float dt) {
        Vector2 mouse = gsm.getMouseWorldPos();

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedOption = (selectedOption == 0) ? 1 : 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        }

        boolean hoveredPlay = playButtonBounds.contains(mouse.x, mouse.y);
        boolean hoveredLeaderboard = leaderboardButtonBounds.contains(mouse.x, mouse.y);

        if (hoveredPlay && !wasHoveredPlay) {
            selectedOption = 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        } else if (hoveredLeaderboard && !wasHoveredLeaderboard) {
            selectedOption = 1;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        }

        wasHoveredPlay = hoveredPlay;
        wasHoveredLeaderboard = hoveredLeaderboard;

        boolean clicked = (hoveredPlay || hoveredLeaderboard) && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            AudioManager.getInstance().play(SoundType.UI_CLICK);
            if (selectedOption == 0) {
                AudioManager.getInstance().stopBgm();
                gsm.setState(new PlayState(gsm));
            } else {
                gsm.setState(new LeaderboardState(gsm));
            }
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;
        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();

        if (ui.btnNormalPatch == null) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(selectedOption == 0 ? Color.GOLD : Color.ROYAL);
            shape.rect(playButtonBounds.x, playButtonBounds.y, playButtonBounds.width, playButtonBounds.height);
            shape.setColor(selectedOption == 1 ? Color.GOLD : Color.ROYAL);
            shape.rect(leaderboardButtonBounds.x, leaderboardButtonBounds.y, leaderboardButtonBounds.width, leaderboardButtonBounds.height);
            shape.end();
        }

        batch.begin();

        if (ui.mainMenuBg != null) {
            batch.draw(ui.mainMenuBg, 0, 0, screenW, screenH);
        }

        // 1. Judul Game
        BitmapFont titleFont = fonts.titleFont;
        String title = "LAST PENANCE";
        layout.setText(titleFont, title);
        titleFont.setColor(Color.WHITE);
        titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.72f);

        // 2. Tombol PLAY & LEADERBOARD dengan NinePatch
        drawMenuButton(batch, fonts.buttonFont, ui, "PLAY", playButtonBounds, selectedOption == 0);
        drawMenuButton(batch, fonts.buttonFont, ui, "LEADERBOARD", leaderboardButtonBounds, selectedOption == 1);

        // 3. Panduan Kontrol dengan Ikon Keycap
        drawControlsBar(batch, fonts.smallFont, ui, screenW, screenH * 0.16f);

        batch.end();
    }

    private void drawMenuButton(SpriteBatch batch, BitmapFont font, UIAssets ui,
                                String text, Rectangle rect, boolean isSelected) {
        NinePatch activePatch = isSelected ? ui.btnHoverPatch : ui.btnNormalPatch;
        if (activePatch != null) {
            activePatch.draw(batch, rect.x, rect.y, rect.width, rect.height);
        }

        layout.setText(font, text);
        font.setColor(isSelected ? Color.GOLD : Color.WHITE);
        font.draw(
            batch,
            text,
            rect.x + (rect.width - layout.width) / 2f,
            rect.y + (rect.height + layout.height) / 2f - 2f
        );
    }

    private void drawControlsBar(SpriteBatch batch, BitmapFont font, UIAssets ui, float screenW, float centerY) {
        if (ui.keyUp == null) {
            String fallback = "Arrow Keys: Move / Aim   |   Z: Jump   |   X: Shoot   |   Tab: Switch Weapon   |   Shift: Dash";
            layout.setText(font, fallback);
            font.setColor(Color.LIGHT_GRAY);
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

        float moveGroupW = (iconSize * 4 + keyGap * 3) + labelGap + labelWidths[0];
        float zGroupW = iconSize + labelGap + labelWidths[1];
        float xGroupW = iconSize + labelGap + labelWidths[2];
        float tabGroupW = iconSize + labelGap + labelWidths[3];
        float shiftGroupW = iconSize + labelGap + labelWidths[4];

        float totalW = moveGroupW + zGroupW + xGroupW + tabGroupW + shiftGroupW + (groupGap * 4);
        float cursorX = (screenW - totalW) / 2f;
        float iconY = centerY - iconSize / 2f;

        font.setColor(Color.LIGHT_GRAY);

        TextureRegion[] arrows = {ui.keyLeft, ui.keyDown, ui.keyUp, ui.keyRight};
        for (int i = 0; i < arrows.length; i++) {
            batch.draw(arrows[i], cursorX, iconY, iconSize, iconSize);
            cursorX += iconSize + (i < arrows.length - 1 ? keyGap : labelGap);
        }
        cursorX = drawControlLabel(batch, font, labels[0], cursorX, centerY) + groupGap;

        cursorX = drawSingleKeyGroup(batch, font, ui.keyZ, labels[1], cursorX, iconY, centerY, iconSize, labelGap) + groupGap;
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
    }
}
