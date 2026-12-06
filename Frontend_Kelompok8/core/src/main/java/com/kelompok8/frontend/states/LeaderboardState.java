package com.kelompok8.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.network.ScoreEntry;
import com.kelompok8.frontend.ui.AnimatedMenuBackground;
import com.kelompok8.frontend.ui.FontManager;
import com.kelompok8.frontend.ui.GothicUI;
import com.kelompok8.frontend.ui.ScreenTransition;
import com.kelompok8.frontend.ui.UIAssets;
import com.kelompok8.frontend.utils.ScoreGrade;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LeaderboardState extends GameState {
    private static final int TOP_LIMIT = 5;

    private final GlyphLayout layout;
    private final AnimatedMenuBackground animatedBg;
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
        this.animatedBg = new AnimatedMenuBackground();

        float panelW = 760f;
        float panelH = 380f;
        float panelX = (WorldConfig.WORLD_WIDTH - panelW) / 2f;
        float panelY = WorldConfig.WORLD_HEIGHT * 0.23f;
        this.panelBounds = new Rectangle(panelX, panelY, panelW, panelH);

        float btnW = 220f;
        float btnH = 54f;
        float btnGap = 32f;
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
        animatedBg.update(dt, gsm.getMouseWorldPos());

        if (gsm.isTransitioning()) {
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
            gsm.transitionTo(
                new MenuState(gsm),
                ScreenTransition.Style.ABYSS_FADE,
                0.30f,
                0.30f
            );
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedOption = (selectedOption == 0) ? 1 : 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        Vector2 mouse = gsm.getMouseWorldPos();
        boolean hoveredBack = backButton.contains(mouse.x, mouse.y);
        boolean hoveredRefresh = refreshButton.contains(mouse.x, mouse.y);

        if (hoveredBack && !wasHoveredBack) {
            selectedOption = 0;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        } else if (hoveredRefresh && !wasHoveredRefresh) {
            selectedOption = 1;
            AudioManager.getInstance().play(SoundType.UI_HOVER, 0.35f, 0.05f);
        }

        wasHoveredBack = hoveredBack;
        wasHoveredRefresh = hoveredRefresh;

        boolean clicked = (hoveredBack || hoveredRefresh) && Gdx.input.justTouched();
        boolean confirmed = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.Z);

        if (clicked || confirmed) {
            if (clicked) {
                selectedOption = hoveredBack ? 0 : 1;
            }

            if (selectedOption == 0) {
                AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
                gsm.transitionTo(
                    new MenuState(gsm),
                    ScreenTransition.Style.ABYSS_FADE,
                    0.30f,
                    0.30f
                );
            } else if (!loading) {
                AudioManager.getInstance().play(SoundType.UI_CLICK, 0.60f, 0.03f);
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

        // Layer 1: Animated background
        batch.begin();
        if (ui.mainMenuBg != null) {
            animatedBg.render(batch, ui.mainMenuBg, screenW, screenH);
        }
        batch.end();

        // Layer 2: Panel Dark Obsidian + Border Iron/Crimson + Garis pemisah header
        GothicUI.drawPanel(shape, panelBounds, 1f);
        float headerLineY = panelBounds.y + panelBounds.height - 72f;
        GothicUI.drawDivider(shape, panelBounds.x + 36f, headerLineY, panelBounds.width - 72f, 1f);

        // Layer 3: Judul, isi tabel, dan tombol gothic
        batch.begin();

        String title = "LEADERBOARD (" + gsm.getScoreboard().getMode().getDisplayName() + ")";
        layout.setText(fonts.titleFont, title);
        fonts.titleFont.setColor(GothicUI.ASHEN_SILVER);
        fonts.titleFont.draw(batch, title, (screenW - layout.width) / 2f, screenH * 0.875f);

        drawTable(batch, fonts);

        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, "BACK", backButton, selectedOption == 0, 1f);
        GothicUI.drawButton(batch, fonts.buttonFont, layout, ui, "REFRESH", refreshButton, selectedOption == 1, 1f);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void drawTable(SpriteBatch batch, FontManager fonts) {
        BitmapFont headerFont = fonts.bodyFont;
        BitmapFont rowFont = fonts.bodyFont;

        float colRankX = panelBounds.x + 46f;
        float colNameX = panelBounds.x + 132f;
        float colTimeX = panelBounds.x + 390f;
        float colHpX = panelBounds.x + 528f;
        float colGradeX = panelBounds.x + 634f;
        float headerY = panelBounds.y + panelBounds.height - 42f;

        headerFont.setColor(GothicUI.LANTERN_AMBER);
        headerFont.draw(batch, "RANK", colRankX, headerY);
        headerFont.draw(batch, "PLAYER", colNameX, headerY);
        headerFont.draw(batch, "TIME", colTimeX, headerY);
        headerFont.draw(batch, "HP", colHpX, headerY);
        headerFont.draw(batch, "GRADE", colGradeX, headerY);

        layout.setText(headerFont, "GRADE");
        float gradeColCenterX = colGradeX + (layout.width / 2f);

        if (loading) {
            drawCenteredPanelMessage(batch, rowFont, "Loading leaderboard...", GothicUI.MUTED_SILVER);
            return;
        }
        if (errorMessage != null) {
            drawCenteredPanelMessage(batch, rowFont, errorMessage, GothicUI.CRIMSON_ROSE);
            return;
        }
        if (entries.isEmpty()) {
            drawCenteredPanelMessage(batch, rowFont, "No scores recorded yet.", GothicUI.MUTED_SILVER);
            return;
        }

        float firstRowY = headerY - 58f;
        float rowStep = 50f;
        int count = Math.min(entries.size(), TOP_LIMIT);
        String currentPlayer = gsm.getPlayerName();

        for (int i = 0; i < count; i++) {
            ScoreEntry entry = entries.get(i);
            float y = firstRowY - (i * rowStep);

            String rawName = (entry.getPlayerName() == null) ? "" : entry.getPlayerName().trim();
            boolean isCurrentPlayer = currentPlayer != null && !currentPlayer.isEmpty()
                && rawName.equalsIgnoreCase(currentPlayer.trim());

            Color rowColor;
            if (isCurrentPlayer) {
                rowColor = GothicUI.CRIMSON_ROSE;
            } else if (i == 0) {
                rowColor = GothicUI.LANTERN_AMBER;
            } else {
                rowColor = GothicUI.ASHEN_SILVER;
            }

            String rankText = "#" + (i + 1);
            String nameText = formatName(entry.getPlayerName());
            String timeText = String.format(Locale.US, "%.2fs", entry.getCompletionTime());
            String hpText = String.format(Locale.US, "%.0f", entry.getRemainingHp());
            ScoreGrade grade = ScoreGrade.fromRemainingHp(entry.getRemainingHp());
            String gradeText = grade.getLabel();

            rowFont.setColor(rowColor);
            rowFont.draw(batch, rankText, colRankX, y);
            rowFont.draw(batch, nameText, colNameX, y);
            rowFont.draw(batch, timeText, colTimeX, y);
            rowFont.draw(batch, hpText, colHpX, y);

            layout.setText(rowFont, gradeText);
            rowFont.setColor(grade.getColor());
            rowFont.draw(batch, gradeText, gradeColCenterX - (layout.width / 2f), y);
        }
    }

    private void drawCenteredPanelMessage(SpriteBatch batch, BitmapFont font, String text, Color color) {
        layout.setText(font, text);
        font.setColor(color);
        font.draw(
            batch,
            text,
            panelBounds.x + (panelBounds.width - layout.width) / 2f,
            panelBounds.y + (panelBounds.height + layout.height) / 2f - 14f
        );
    }

    private String formatName(String rawName) {
        String name = (rawName == null || rawName.trim().isEmpty()) ? "Player" : rawName.trim();
        return name.length() > 16 ? name.substring(0, 15) + "." : name;
    }

    @Override
    public void dispose() {
        disposed = true;
        animatedBg.dispose();
    }
}
