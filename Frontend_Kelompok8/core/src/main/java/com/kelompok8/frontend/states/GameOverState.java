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
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;

public class GameOverState extends GameState {

    private static final String[] OPTIONS = {"RETRY", "MAIN MENU"};

    private final AnimatedMenuBackground animatedBg;
    private final GlyphLayout layout;
    private final Rectangle[] optionBounds = new Rectangle[OPTIONS.length];

    private int selectedIndex = 0;
    private int prevHoveredIndex = -1;
    private boolean transitionStarted = false;

    public GameOverState(GameStateManager gsm) {
        super(gsm);
        this.animatedBg = new AnimatedMenuBackground();
        this.layout = new GlyphLayout();

        float btnW = 240f;
        float btnH = 54f;
        float gap = 18f;
        float startX = (WorldConfig.WORLD_WIDTH - btnW) / 2f;
        float firstY = WorldConfig.WORLD_HEIGHT * 0.44f;

        for (int i = 0; i < OPTIONS.length; i++) {
            optionBounds[i] = new Rectangle(
                startX,
                firstY - i * (btnH + gap),
                btnW,
                btnH
            );
        }
    }

    @Override
    public void onEnter() {
        AudioManager.getInstance().playGameOverBgm();
    }

    @Override
    public void update(float dt) {
        animatedBg.update(dt, gsm.getMouseWorldPos());

        if (transitionStarted || gsm.isTransitioning()) {
            return;
        }

        Vector2 mouse = gsm.getMouseWorldPos();

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedIndex = (selectedIndex - 1 + OPTIONS.length) % OPTIONS.length;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.55f, 0.04f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedIndex = (selectedIndex + 1) % OPTIONS.length;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.55f, 0.04f);
        }

        int hoveredIndex = -1;
        for (int i = 0; i < OPTIONS.length; i++) {
            if (optionBounds[i].contains(mouse.x, mouse.y)) {
                hoveredIndex = i;
                break;
            }
        }

        if (hoveredIndex != -1 && hoveredIndex != prevHoveredIndex) {
            selectedIndex = hoveredIndex;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.55f, 0.04f);
        }
        prevHoveredIndex = hoveredIndex;

        boolean clicked = hoveredIndex != -1 && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            transitionStarted = true;
            AudioManager.getInstance().play(SoundType.UI_CONFIRM, 0.75f, 0.03f);
            AudioManager.getInstance().fadeOutBgm(0.45f);

            if (selectedIndex == 0) {
                gsm.transitionTo(
                    new PlayState(gsm),
                    ScreenTransition.Style.ABYSS_FADE,
                    0.45f,
                    0.45f
                );
            } else {
                gsm.transitionTo(
                    new MenuState(gsm),
                    ScreenTransition.Style.ABYSS_FADE,
                    0.45f,
                    0.45f
                );
            }
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;

        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();

        batch.begin();

        if (ui.gameOverBg != null) {
            batch.setColor(0.68f, 0.62f, 0.64f, 1f);
            animatedBg.render(batch, ui.gameOverBg, screenW, screenH);
            batch.setColor(Color.WHITE);
        }

        BitmapFont titleFont = fonts.titleFont != null ? fonts.titleFont : fonts.headerFont;
        String title = "GAME OVER";
        layout.setText(titleFont, title);
        titleFont.setColor(GothicUI.BLOOD_CRIMSON);
        titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.72f);

        BitmapFont btnFont = fonts.bodyFont;
        for (int i = 0; i < OPTIONS.length; i++) {
            Rectangle b = optionBounds[i];
            boolean isSelected = (i == selectedIndex);

            NinePatch patch = isSelected ? ui.btnHoverPatch : ui.btnNormalPatch;
            if (patch != null) {
                if (isSelected) {
                    batch.setColor(0.92f, 0.14f, 0.16f, 0.50f);
                    patch.draw(batch, b.x - 4f, b.y - 3f, b.width + 8f, b.height + 6f);
                    batch.setColor(1.0f, 0.82f, 0.80f, 1f);
                } else {
                    batch.setColor(0.76f, 0.76f, 0.82f, 1f);
                }
                patch.draw(batch, b.x, b.y, b.width, b.height);
                batch.setColor(Color.WHITE);
            }

            String label = OPTIONS[i];
            layout.setText(btnFont, label);
            btnFont.setColor(isSelected ? GothicUI.CRIMSON_ROSE : GothicUI.ASHEN_SILVER);
            btnFont.draw(
                batch,
                label,
                b.x + (b.width - layout.width) / 2f,
                b.y + (b.height + layout.height) / 2f - 2f
            );
        }

        drawHintBar(batch, fonts.smallFont, ui, screenW, screenH * 0.12f);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawHintBar(SpriteBatch batch, BitmapFont font, UIAssets ui, float screenW, float centerY) {
        if (ui.keyUp == null || ui.keyDown == null || ui.keyZ == null) {
            String fallback = "Up / Down: Select   |   Z / Enter: Confirm";
            layout.setText(font, fallback);
            font.setColor(GothicUI.MUTED_SILVER);
            font.draw(batch, fallback, (screenW - layout.width) / 2f, centerY);
            return;
        }

        float iconSize = 22f;
        float keyGap = 3f;
        float labelGap = 7f;
        float groupGap = 24f;

        String selectLabel = "Select";
        String confirmLabel = "Confirm";

        layout.setText(font, selectLabel);
        float selectW = layout.width;
        layout.setText(font, confirmLabel);
        float confirmW = layout.width;

        float totalW = (iconSize * 2 + keyGap + labelGap + selectW)
            + groupGap
            + (iconSize + labelGap + confirmW);

        float cursorX = (screenW - totalW) / 2f;
        float iconY = centerY - iconSize / 2f;

        font.setColor(GothicUI.MUTED_SILVER);

        TextureRegion[] navKeys = {ui.keyUp, ui.keyDown};
        for (int i = 0; i < navKeys.length; i++) {
            batch.draw(navKeys[i], cursorX, iconY, iconSize, iconSize);
            cursorX += iconSize + (i == 0 ? keyGap : labelGap);
        }
        layout.setText(font, selectLabel);
        font.draw(batch, selectLabel, cursorX, centerY + layout.height / 2f);
        cursorX += selectW + groupGap;

        batch.draw(ui.keyZ, cursorX, iconY, iconSize, iconSize);
        cursorX += iconSize + labelGap;
        layout.setText(font, confirmLabel);
        font.draw(batch, confirmLabel, cursorX, centerY + layout.height / 2f);
    }

    @Override
    public void dispose() {
        animatedBg.dispose();
    }
}
