package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class Boss2Assets implements Disposable {

    private static final String SHEET_PATH = "Bos 2/boss2.png";
    private static final int CELL_WIDTH = 266;
    private static final int CELL_HEIGHT = 175;

    private static final String DEATH_SHEET_PATH = "Bos 2/boss2_death.png";
    private static final int DEATH_COLS = 4;
    private static final int DEATH_ROWS = 4;
    private static final int DEATH_FRAMES = 16;

    private static final String BG_PATH = "Bos 2/boss2bg.png";
    private static final String GROUND_PATH = "Bos 2/boss2ground.png";

    private Texture background;
    private Texture ground;
    private Texture sheet;
    private Texture deathSheet;

    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, TextureRegion> firstFrames = new HashMap<>();

    public Boss2Assets() {
        loadAll();
    }

    public void loadAll() {
        if (!animations.isEmpty()) return;

        if (!Gdx.files.internal(SHEET_PATH).exists()) {
            Gdx.app.error("Boss2Assets", "Spritesheet not found: " + SHEET_PATH);
            return;
        }

        sheet = new Texture(Gdx.files.internal(SHEET_PATH));
        sheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        TextureRegion[][] grid = TextureRegion.split(sheet, CELL_WIDTH, CELL_HEIGHT);
        if (grid.length < 6 || grid[0].length < 13) {
            Gdx.app.error("Boss2Assets", "Ukuran grid boss2.png tidak sesuai (harus 6x13 sel 266x175).");
            return;
        }

        if (Gdx.files.internal(BG_PATH).exists()) {
            background = new Texture(Gdx.files.internal(BG_PATH));
            background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            Gdx.app.error("Boss2Assets", "Background not found: " + BG_PATH);
        }

        if (Gdx.files.internal(GROUND_PATH).exists()) {
            ground = new Texture(Gdx.files.internal(GROUND_PATH));
            ground.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            // Aktifkan Repeat jika gambar ground berupa tile kecil yang diulang horizontal
            ground.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        } else {
            Gdx.app.error("Boss2Assets", "Ground not found: " + GROUND_PATH);
        }

        if (Gdx.files.internal(DEATH_SHEET_PATH).exists()) {
            deathSheet = new Texture(Gdx.files.internal(DEATH_SHEET_PATH));
            deathSheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

            int deathCellW = deathSheet.getWidth() / DEATH_COLS;
            int deathCellH = deathSheet.getHeight() / DEATH_ROWS;
            TextureRegion[][] deathGrid = TextureRegion.split(deathSheet, deathCellW, deathCellH);

            TextureRegion[] deathFrames = new TextureRegion[DEATH_FRAMES];
            int idx = 0;
            for (int r = 0; r < DEATH_ROWS && idx < DEATH_FRAMES; r++) {
                for (int c = 0; c < DEATH_COLS && idx < DEATH_FRAMES; c++) {
                    deathFrames[idx++] = new TextureRegion(deathGrid[r][c]);
                }
            }
            Animation<TextureRegion> deathAnim = new Animation<>(1f / 12f, deathFrames);
            deathAnim.setPlayMode(Animation.PlayMode.NORMAL);
            animations.put("death", deathAnim);
            firstFrames.put("death", deathFrames[0]);
        } else {
            Gdx.app.error("Boss2Assets", "Death sheet not found: " + DEATH_SHEET_PATH);
        }

        register(grid, "idle", 4, 0, 6, 10f, true);
        register(grid, "walk", 4, 6, 7, 10f, true);

        register(grid, "dash_above_windup", 3, 0, 3, 18f, false);
        register(grid, "dash_above", 3, 3, 4, 16f, true);
        register(grid, "dash_above_brake", 3, 7, 4, 18f, false);

        register(grid, "omni_windup", 3, 0, 3, 16f, false);
        register(grid, "omni_dash", 3, 3, 4, 18f, true);

        register(grid, "slash_windup", 0, 0, 4, 9f, false);
        register(grid, "slash_active", 0, 4, 3, 10f, false);
        register(grid, "slash_recovery", 0, 7, 2, 5f, false);

        register(grid, "slam_windup", 1, 0, 3, 7f, false);
        register(grid, "slam_fall", 1, 3, 1, 10f, true);
        register(grid, "slam_recovery", 1, 4, 2, 8f, false);

        register(grid, "bounce_windup", 2, 0, 5, 14f, false);
        register(grid, "bounce_ball", 2, 5, 3, 14f, true);

        register(grid, "slash_fx", 5, 0, 8, 26f, false);
        register(grid, "omni_slash_fx", 5, 0, 8, 55f, false);

        TextureRegion spikeCell = grid[1][6];
        TextureRegion shockwaveSpike = new TextureRegion(spikeCell, 78, 55, 110, 115);
        Animation<TextureRegion> shockwaveAnim = new Animation<>(1f, shockwaveSpike);
        animations.put("shockwave_block", shockwaveAnim);
        firstFrames.put("shockwave_block", shockwaveSpike);
    }

    private void register(
        TextureRegion[][] grid,
        String key,
        int row,
        int startCol,
        int count,
        float fps,
        boolean loop
    ) {
        TextureRegion[] frames = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new TextureRegion(grid[row][startCol + i]);
        }

        Animation<TextureRegion> anim = new Animation<>(
            1f / fps,
            frames
        );
        anim.setPlayMode(loop ? Animation.PlayMode.LOOP : Animation.PlayMode.NORMAL);

        animations.put(key, anim);
        firstFrames.put(key, frames[0]);
    }

    public TextureRegion getFrame(String key, float stateTime) {
        Animation<TextureRegion> anim = animations.get(key);
        return anim != null ? anim.getKeyFrame(stateTime) : null;
    }

    public Animation<TextureRegion> getAnimation(String key) {
        return animations.get(key);
    }

    public TextureRegion getRegion(String key) {
        return firstFrames.get(key);
    }

    public Texture getBackground() {
        return background;
    }

    public Texture getGround() {
        return ground;
    }

    public boolean isAnimationFinished(String key, float stateTime) {
        Animation<TextureRegion> anim = animations.get(key);
        return anim == null || anim.isAnimationFinished(stateTime);
    }

    @Override
    public void dispose() {
        if (sheet != null) {
            sheet.dispose();
            sheet = null;
        }
        if (deathSheet != null) {
            deathSheet.dispose();
            deathSheet = null;
        }
        if (background != null) {
            background.dispose();
            background = null;
        }
        if (ground != null) {
            ground.dispose();
            ground = null;
        }

        animations.clear();
        firstFrames.clear();
    }
}
