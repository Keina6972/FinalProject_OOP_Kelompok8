package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.cards.PlayerStats;
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.ScoreGrade;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.Locale;

public class VictoryState extends GameState {

    private final PlayerStats playerStats;
    private final GlyphLayout layout;
    private final AnimatedMenuBackground animatedBg;
    private final Rectangle summaryPanel;
    private final Rectangle playAgainButton;
    private final Rectangle mainMenuButton;

    private int selectedOption = 0;
    private boolean wasHoveredPlayAgain = false;
    private boolean wasHoveredMainMenu = false;

    public VictoryState(GameStateManager gsm, PlayerStats playerStats) {
        super(gsm);
        this.playerStats = playerStats;
        this.layout = new GlyphLayout();
        this.animatedBg = new AnimatedMenuBackground();

        float panelW = 540f;
        float panelH = 256f;
        float panelX = (WorldConfig.WORLD_WIDTH - panelW) / 2f;
        float panelY = WorldConfig.WORLD_HEIGHT * 0.29f;
        this.summaryPanel = new Rectangle(panelX, panelY, panelW, panelH);

        float btnW = 230f;
        float btnH = 56f;
        float btnGap = 28f;
        float totalBtnW = (btnW * 2f) + btnGap;
        float startX = (WorldConfig.WORLD_WIDTH - totalBtnW) / 2f;
        float btnY = WorldConfig.WORLD_HEIGHT * 0.14f;

        this.playAgainButton = new Rectangle(startX, btnY, btnW, btnH);
        this.mainMenuButton = new Rectangle(startX + btnW + btnGap, btnY, btnW, btnH);
    }

    @Override
    public void onEnter() {
        AudioManager.getInstance().playVictoryBgm();
    }

    @Override
    public void update(float dt) {
        animatedBg.update(dt, gsm.getMouseWorldPos());

        if (gsm.isTransitioning()) {
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedOption = (selectedOption == 0) ? 1 : 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        Vector2 mouse = gsm.getMouseWorldPos();
        boolean hoveredPlayAgain = playAgainButton.contains(mouse.x, mouse.y);
        boolean hoveredMainMenu = mainMenuButton.contains(mouse.x, mouse.y);

        if (hoveredPlayAgain && !wasHoveredPlayAgain) {
            selectedOption = 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (hoveredMainMenu && !wasHoveredMainMenu) {
            selectedOption = 1;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        wasHoveredPlayAgain = hoveredPlayAgain;
        wasHoveredMainMenu = hoveredMainMenu;

        boolean clicked = (hoveredPlayAgain || hoveredMainMenu) && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            if (clicked) {
                selectedOption = hoveredPlayAgain ? 0 : 1;
            }
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            AudioManager.getInstance().fadeOutBgm(0.45f);

            if (selectedOption == 0) {
                gsm.transitionTo(new PlayState(gsm), ScreenTransition.Style.ABYSS_FADE, 0.45f, 0.45f);
            } else {
                gsm.transitionTo(new MenuState(gsm), ScreenTransition.Style.ABYSS_FADE, 0.45f, 0.45f);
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
        Texture bgTex = (ui.victoryBg != null) ? ui.victoryBg : ui.mainMenuBg;
        if (bgTex != null) {
            animatedBg.render(batch, bgTex, screenW, screenH);
        }
        batch.end();

        GothicUI.drawPanel(shape, summaryPanel, 1f);

        batch.begin();

        String title = "PENANCE FULFILLED";
        layout.setText(fonts.titleFont, title);
        fonts.titleFont.setColor(GothicUI.LANTERN_AMBER);
        fonts.titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.84f);

        String subtitle = "ALL BOSSES VANQUISHED";
        layout.setText(fonts.bodyFont, subtitle);
        fonts.bodyFont.setColor(GothicUI.CRIMSON_ROSE);
        fonts.bodyFont.draw(batch, subtitle, (screenW - layout.width) / 2f, screenH * 0.74f);

        BitmapFont infoFont = fonts.bodyFont;
        infoFont.setColor(GothicUI.ASHEN_SILVER);

        String playerName = "PENITENT: " + playerStats.getPlayerName();
        layout.setText(infoFont, playerName);
        infoFont.draw(batch, playerName, (screenW - layout.width) / 2f, summaryPanel.y + summaryPanel.height - 42f);

        String hpText = String.format(
            Locale.US,
            "REMAINING HP: %.0f / %.0f",
            playerStats.getCurrentHp(),
            playerStats.getMaxHp()
        );
        layout.setText(infoFont, hpText);
        infoFont.draw(batch, hpText, (screenW - layout.width) / 2f, summaryPanel.y + summaryPanel.height - 96f);

        String timeText = String.format(
            Locale.US,
            "TOTAL TIME: %.2fs",
            playerStats.getElapsedTime()
        );
        layout.setText(infoFont, timeText);
        infoFont.draw(batch, timeText, (screenW - layout.width) / 2f, summaryPanel.y + summaryPanel.height - 150f);

        ScoreGrade grade = ScoreGrade.fromRemainingHp(playerStats.getCurrentHp());
        String gradeText = "GRADE: " + grade.getLabel();
        layout.setText(infoFont, gradeText);
        infoFont.setColor(grade.getColor());
        infoFont.draw(batch, gradeText, (screenW - layout.width) / 2f, summaryPanel.y + summaryPanel.height - 204f);

        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, "PLAY AGAIN", playAgainButton, selectedOption == 0, 1f);
        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, "MAIN MENU", mainMenuButton, selectedOption == 1, 1f);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    @Override
    public void dispose() {
        animatedBg.dispose();
    }
}
