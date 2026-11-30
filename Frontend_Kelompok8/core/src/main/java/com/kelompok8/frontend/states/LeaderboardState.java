package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.network.ScoreEntry;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LeaderboardState extends GameState {
    private static final int TOP_LIMIT = 5;

    private final GlyphLayout layout;
    private final Rectangle panelBounds;
    private final Rectangle backButton;
    private final Rectangle refreshButton;

    private final List<ScoreEntry> entries = new ArrayList<>();
    private boolean loading = true;
    private String errorMessage = null;
    private boolean disposed = false;

    private int selectedOption = 0;
    private boolean wasHoveredBack = false;
    private boolean wasHoveredRefresh = false;

    public LeaderboardState(GameStateManager gsm) {
        super(gsm);
        this.layout = new GlyphLayout();

        float panelW = 760f;
        float panelH = 380f;
        float panelX = (WorldConfig.WORLD_WIDTH - panelW) / 2f;
        float panelY = WorldConfig.WORLD_HEIGHT * 0.23f;
        this.panelBounds = new Rectangle(panelX, panelY, panelW, panelH);

        float btnW = 200f;
        float btnH = 54f;
        float btnGap = 28f;
        float totalBtnW = (btnW * 2f) + btnGap;
        float startX = (WorldConfig.WORLD_WIDTH - totalBtnW) / 2f;
        float btnY = WorldConfig.WORLD_HEIGHT * 0.10f;

        this.backButton = new Rectangle(startX, btnY, btnW, btnH);
        this.refreshButton = new Rectangle(startX + btnW + btnGap, btnY, btnW, btnH);

        loadLeaderboard();
    }

    private void loadLeaderboard() {
        loading = true;
        errorMessage = null;
        gsm.getScoreboard().fetchLeaderboard(
            TOP_LIMIT,
            loaded -> {
                if (disposed) return;
                loading = false;
                entries.clear();
                if (loaded != null) {
                    entries.addAll(loaded);
                }
            },
            err -> {
                if (disposed) return;
                loading = false;
                errorMessage = err;
            }
        );
    }

    @Override
    public void update(float dt) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            AudioManager.getInstance().play(SoundType.UI_CLICK);
            gsm.setState(new MenuState(gsm));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedOption = (selectedOption == 0) ? 1 : 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        }

        Vector2 mouse = gsm.getMouseWorldPos();
        boolean hoveredBack = backButton.contains(mouse.x, mouse.y);
        boolean hoveredRefresh = refreshButton.contains(mouse.x, mouse.y);

        if (hoveredBack && !wasHoveredBack) {
            selectedOption = 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        } else if (hoveredRefresh && !wasHoveredRefresh) {
            selectedOption = 1;
            AudioManager.getInstance().play(SoundType.UI_HOVER);
        }

        wasHoveredBack = hoveredBack;
        wasHoveredRefresh = hoveredRefresh;

        boolean clicked = (hoveredBack || hoveredRefresh) && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            AudioManager.getInstance().play(SoundType.UI_CLICK);
            if (selectedOption == 0) {
                gsm.setState(new MenuState(gsm));
            } else if (!loading) {
                loadLeaderboard();
            }
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shape) {
        float screenW = WorldConfig.WORLD_WIDTH;
        float screenH = WorldConfig.WORLD_HEIGHT;
        FontManager fonts = FontManager.getInstance();
        UIAssets ui = UIAssets.getInstance();

        if (ui.cardFramePatch == null || ui.btnNormalPatch == null) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            if (ui.cardFramePatch == null) {
                shape.setColor(0.12f, 0.12f, 0.16f, 0.92f);
                shape.rect(panelBounds.x, panelBounds.y, panelBounds.width, panelBounds.height);
            }
            if (ui.btnNormalPatch == null) {
                shape.setColor(selectedOption == 0 ? Color.GOLD : Color.ROYAL);
                shape.rect(backButton.x, backButton.y, backButton.width, backButton.height);
                shape.setColor(selectedOption == 1 ? Color.GOLD : Color.ROYAL);
                shape.rect(refreshButton.x, refreshButton.y, refreshButton.width, refreshButton.height);
            }
            shape.end();
        }

        batch.begin();

        if (ui.mainMenuBg != null) {
            batch.draw(ui.mainMenuBg, 0, 0, screenW, screenH);
        }

        String title = "LEADERBOARD";
        layout.setText(fonts.titleFont, title);
        fonts.titleFont.setColor(Color.GOLD);
        fonts.titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.87f);

        if (ui.cardFramePatch != null) {
            ui.cardFramePatch.draw(batch, panelBounds.x, panelBounds.y, panelBounds.width, panelBounds.height);
        }

        drawTable(batch, fonts);

        drawOptionButton(batch, fonts.buttonFont, ui, "BACK", backButton, selectedOption == 0);
        drawOptionButton(batch, fonts.buttonFont, ui, "REFRESH", refreshButton, selectedOption == 1);

        batch.end();
    }

    private void drawTable(SpriteBatch batch, FontManager fonts) {
        BitmapFont headerFont = fonts.bodyFont;
        BitmapFont rowFont = fonts.bodyFont;

        float colRankX = panelBounds.x + 56f;
        float colNameX = panelBounds.x + 150f;
        float colTimeX = panelBounds.x + 440f;
        float colHpX = panelBounds.x + 600f;
        float headerY = panelBounds.y + panelBounds.height - 46f;

        headerFont.setColor(Color.GOLD);
        headerFont.draw(batch, "RANK", colRankX, headerY);
        headerFont.draw(batch, "PLAYER", colNameX, headerY);
        headerFont.draw(batch, "TIME", colTimeX, headerY);
        headerFont.draw(batch, "HP", colHpX, headerY);

        if (loading) {
            drawCenteredPanelMessage(batch, rowFont, "Loading leaderboard...", Color.LIGHT_GRAY);
            return;
        }
        if (errorMessage != null) {
            drawCenteredPanelMessage(batch, rowFont, errorMessage, Color.ORANGE);
            return;
        }
        if (entries.isEmpty()) {
            drawCenteredPanelMessage(batch, rowFont, "No scores recorded yet.", Color.LIGHT_GRAY);
            return;
        }

        float firstRowY = headerY - 56f;
        float rowStep = 50f;
        int count = Math.min(entries.size(), TOP_LIMIT);
        for (int i = 0; i < count; i++) {
            ScoreEntry entry = entries.get(i);
            float y = firstRowY - (i * rowStep);
            Color rowColor = (i == 0) ? Color.GOLD : Color.WHITE;

            String rankText = "#" + (i + 1);
            String nameText = formatName(entry.getPlayerName());
            String timeText = String.format(Locale.US, "%.2fs", entry.getCompletionTime());
            String hpText = String.format(Locale.US, "%.0f", entry.getRemainingHp());

            rowFont.setColor(rowColor);
            rowFont.draw(batch, rankText, colRankX, y);
            rowFont.draw(batch, nameText, colNameX, y);
            rowFont.draw(batch, timeText, colTimeX, y);
            rowFont.draw(batch, hpText, colHpX, y);
        }
    }

    private void drawCenteredPanelMessage(SpriteBatch batch, BitmapFont font, String text, Color color) {
        layout.setText(font, text);
        font.setColor(color);
        font.draw(
            batch,
            text,
            panelBounds.x + (panelBounds.width - layout.width) / 2f,
            panelBounds.y + (panelBounds.height + layout.height) / 2f - 10f
        );
    }

    private String formatName(String rawName) {
        String name = (rawName == null || rawName.trim().isEmpty()) ? "Player" : rawName.trim();
        return name.length() > 16 ? name.substring(0, 15) + "." : name;
    }

    private void drawOptionButton(SpriteBatch batch, BitmapFont font, UIAssets ui,
                                  String text, Rectangle rect, boolean isSelected) {
        NinePatch patch = isSelected ? ui.btnHoverPatch : ui.btnNormalPatch;
        if (patch != null) {
            patch.draw(batch, rect.x, rect.y, rect.width, rect.height);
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

    @Override
    public void dispose() {
        disposed = true;
    }
}
