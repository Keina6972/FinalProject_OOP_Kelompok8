package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.kelompok8.frontend.cards.PlayerStats;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.Locale;

public class VictoryState extends GameState {

    private final PlayerStats playerStats;

    private final BitmapFont titleFont;
    private final BitmapFont infoFont;

    private final GlyphLayout layout;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public VictoryState(
        GameStateManager gsm,
        PlayerStats playerStats
    ) {
        super(gsm);

        this.playerStats = playerStats;

        this.titleFont = new BitmapFont();
        this.infoFont = new BitmapFont();

        this.layout = new GlyphLayout();

        titleFont.getData().setScale(3f);
        infoFont.getData().setScale(1.3f);

        titleFont.setColor(Color.GOLD);
        infoFont.setColor(Color.WHITE);

        System.out.println("[GAME] VICTORY!");
    }

    // ==================================================
    // UPDATE
    // ==================================================

    @Override
    public void update(float dt) {

        if (
            Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
                Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
        ) {

            Gdx.app.exit();
        }
    }

    // ==================================================
    // RENDER
    // ==================================================

    @Override
    public void render(
        SpriteBatch batch,
        ShapeRenderer shape
    ) {

        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;

        // ==============================================
        // BACKGROUND
        // ==============================================

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(
            0.04f,
            0.02f,
            0.08f,
            1f
        );

        shape.rect(
            0,
            0,
            screenW,
            screenH
        );

        shape.end();

        batch.begin();

        // ==============================================
        // TITLE
        // ==============================================

        String title = "VICTORY!";

        layout.setText(titleFont, title);

        titleFont.setColor(Color.GOLD);

        titleFont.draw(
            batch,
            title,
            (screenW - layout.width) / 2f,
            screenH * 0.75f
        );

        // ==============================================
        // SUBTITLE
        // ==============================================

        String subtitle = "ALL BOSSES DEFEATED";

        layout.setText(infoFont, subtitle);

        infoFont.setColor(Color.WHITE);

        infoFont.draw(
            batch,
            subtitle,
            (screenW - layout.width) / 2f,
            screenH * 0.62f
        );

        // ==============================================
        // PLAYER NAME
        // ==============================================

        String playerName =
            "PLAYER: " + playerStats.getPlayerName();

        layout.setText(infoFont, playerName);

        infoFont.draw(
            batch,
            playerName,
            (screenW - layout.width) / 2f,
            screenH * 0.48f
        );

        // ==============================================
        // REMAINING HP
        // ==============================================

        String hpText = String.format(
            Locale.US,
            "REMAINING HP: %.0f / %.0f",
            playerStats.getCurrentHp(),
            playerStats.getMaxHp()
        );

        layout.setText(infoFont, hpText);

        infoFont.draw(
            batch,
            hpText,
            (screenW - layout.width) / 2f,
            screenH * 0.40f
        );

        // ==============================================
        // TOTAL TIME
        // ==============================================

        String timeText = String.format(
            Locale.US,
            "TOTAL TIME: %.1f SECONDS",
            playerStats.getElapsedTime()
        );

        layout.setText(infoFont, timeText);

        infoFont.draw(
            batch,
            timeText,
            (screenW - layout.width) / 2f,
            screenH * 0.32f
        );

        // ==============================================
        // EXIT INSTRUCTION
        // ==============================================

        String instruction = "PRESS ENTER TO EXIT";

        layout.setText(infoFont, instruction);

        infoFont.setColor(Color.LIGHT_GRAY);

        infoFont.draw(
            batch,
            instruction,
            (screenW - layout.width) / 2f,
            screenH * 0.15f
        );

        batch.end();
    }

    // ==================================================
    // DISPOSE
    // ==================================================

    @Override
    public void dispose() {

        titleFont.dispose();
        infoFont.dispose();
    }
}
