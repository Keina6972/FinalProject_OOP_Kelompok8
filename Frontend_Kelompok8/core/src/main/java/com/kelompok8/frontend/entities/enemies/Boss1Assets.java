package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;
import java.util.Map;

public class Boss1Assets {

    private static final int FRAME_WIDTH = 512;
    private static final int FRAME_HEIGHT = 512;

    private static final String ROOT = "Bos 1 Phase 2/";

    private static final String BG_PATH = ROOT + "boss1bg.png";
    private static final String GROUND_PATH = ROOT + "boss1ground.png";

    private Texture background;
    private Texture ground;

    private static final String PLATFORM_PATH = ROOT + "platform.png";
    private Texture platformSheet;
    private TextureRegion[] platformVariants;

    private final Map<String, Texture> textures = new HashMap<>();
    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, TextureRegion> firstFrames = new HashMap<>();

    public Boss1Assets() {
        loadAll();
    }

    // Rodinal Mukhtar Aulya:
    // Mendaftarkan seluruh animasi karakter Boss 1.
    public void loadAll() {

        if (!animations.isEmpty()) return;

        // CHARACTER IDLE
        register("idle", "character/p2_idle.png", 8, 10f, true);

        // CHARACTER MOVEMENT
        register("dash_forward", "character/p2_dash_forward.png", 8, 10f, true);
        register("dash_backward", "character/p2_dash_backward.png", 8, 10f, true);

        // CHARACTER ATTACKS
        register("fire_orb", "character/p2_fire_orb.png", 10, 10f, true);
        register("magic_circle", "character/p2_magic_circle.png", 12, 10f, true);
        register("flame_volley", "character/p2_flame_volley.png", 12, 10f, true);
        register("flame_pillars", "character/p2_flame_pillars.png", 12, 10f, true);

        // CHARACTER BEAM
        register("beam_start", "character/p2_beam_start.png", 8, 10f, false);
        register("beam_loop", "character/p2_beam_loop.png", 8, 10f, true);
        register("beam_end", "character/p2_beam_end.png", 8, 10f, false);

        // CHARACTER SPECIAL
        register("special", "character/p2_special.png", 16, 10f, false);

        // CHARACTER DAMAGE AND DEATH
        register("damage", "character/p2_damage.png", 8, 10f, false);
        register("death", "character/p2_death.png", 16, 10f, false);

        // FIRE ORB EFFECTS
        register("fire_orb_form", "effects/fire_orb_form.png", 6, 12f, false);
        register("fire_orb_fly", "effects/fire_orb_fly.png", 8, 12f, true);
        register("fire_orb_impact", "effects/fire_orb_impact.png", 8, 12f, false);

        // MAGIC CIRCLE EFFECTS
        register("circle_form", "effects/circle_form.png", 8, 12f, false);
        register("circle_charge", "effects/circle_charge.png", 8, 12f, true);
        register("circle_fly", "effects/circle_fly.png", 8, 12f, true);
        register("circle_impact", "effects/circle_impact.png", 10, 12f, false);
        register("circle_fade", "effects/circle_fade.png", 6, 12f, false);

        // BEAM EFFECTS
        // Rodinal Mukhtar Aulya:
        // Ukuran frame disesuaikan dengan spritesheet asli.
        register(
            "fx_beam_start",
            "effects/beam_start.png",
            6,
            12f,
            false
        );

        register(
            "fx_beam_loop",
            "effects/beam_loop.png",
            8,
            12f,
            true
        );

        register(
            "fx_beam_end",
            "effects/beam_end.png",
            6,
            12f,
            false
        );

        // PILLAR EFFECTS
        register("pillar_warning", "effects/pillar_warning.png", 8, 12f, false);
        register("pillar_erupt", "effects/pillar_erupt.png", 10, 22f, false);
        register("pillar_fade", "effects/pillar_fade.png", 8, 20f, false);

        // ADDITIONAL EFFECTS
        register("dash_trail", "effects/dash_trail.png", 8, 12f, false);
        register("death_embers", "effects/death_embers.png", 8, 12f, false);

        if (Gdx.files.internal(BG_PATH).exists()) {
            background = new Texture(Gdx.files.internal(BG_PATH));
            background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            Gdx.app.error("Boss1Assets", "Background not found: " + BG_PATH);
        }

        if (Gdx.files.internal(GROUND_PATH).exists()) {
            ground = new Texture(Gdx.files.internal(GROUND_PATH));
            ground.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        } else {
            Gdx.app.error("Boss1Assets", "Ground not found: " + GROUND_PATH);
        }

        if (Gdx.files.internal(PLATFORM_PATH).exists()) {
            platformSheet = new Texture(Gdx.files.internal(PLATFORM_PATH));
            platformSheet.setFilter(
                Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear
            );

            int cols = 3;
            int rows = 2;
            int cellW = platformSheet.getWidth() / cols;
            int cellH = platformSheet.getHeight() / rows;

            TextureRegion[][] grid = TextureRegion.split(platformSheet, cellW, cellH);
            platformVariants = new TextureRegion[rows * cols];

            int idx = 0;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    platformVariants[idx++] = grid[r][c];
                }
            }
        } else {
            Gdx.app.error("Boss1Assets", "Platform not found: " + PLATFORM_PATH);
        }
    }

    // Rodinal Mukhtar Aulya:
    // Register default untuk animasi dengan frame 512x512.
    private void register(
        String key,
        String path,
        int frameCount,
        float fps,
        boolean loop
    ) {
        register(
            key,
            path,
            frameCount,
            fps,
            loop,
            FRAME_WIDTH,
            FRAME_HEIGHT
        );
    }

    // Rodinal Mukhtar Aulya:
    // Register animasi dengan ukuran frame khusus.
    private void register(
        String key,
        String path,
        int frameCount,
        float fps,
        boolean loop,
        int frameWidth,
        int frameHeight
    ) {

        String fullPath = ROOT + path;

        if (!Gdx.files.internal(fullPath).exists()) {
            Gdx.app.error(
                "Boss1Assets",
                "Asset not found: " + fullPath
            );
            return;
        }

        Texture texture = new Texture(
            Gdx.files.internal(fullPath)
        );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Memisahkan spritesheet berdasarkan ukuran frame.
        TextureRegion[][] split = TextureRegion.split(
            texture,
            frameWidth,
            frameHeight
        );

        if (
            split.length == 0 ||
                split[0].length < frameCount
        ) {

            Gdx.app.error(
                "Boss1Assets",
                "Invalid spritesheet: " + fullPath
            );

            texture.dispose();
            return;
        }

        textures.put(key, texture);

        TextureRegion[] frames = new TextureRegion[frameCount];

        for (int i = 0; i < frameCount; i++) {
            frames[i] = new TextureRegion(split[0][i]);
        }

        Animation<TextureRegion> animation = new Animation<>(
            1f / fps,
            frames
        );

        animation.setPlayMode(
            loop
                ? Animation.PlayMode.LOOP
                : Animation.PlayMode.NORMAL
        );

        animations.put(key, animation);
        firstFrames.put(key, frames[0]);
    }

    public TextureRegion getFrame(String key, float stateTime) {

        Animation<TextureRegion> animation = animations.get(key);

        if (animation == null) return null;

        return animation.getKeyFrame(stateTime);
    }

    public Animation<TextureRegion> getAnimation(String key) {
        return animations.get(key);
    }

    public TextureRegion getRegion(String key) {
        return firstFrames.get(key);
    }

    public TextureRegion getPlatformVariant(int index) {
        if (platformVariants == null || platformVariants.length == 0) {
            return null;
        }
        int safeIndex = Math.floorMod(index, platformVariants.length);
        return platformVariants[safeIndex];
    }

    public Texture getBackground() {
        return background;
    }

    public Texture getGround() {
        return ground;
    }

    public float getDuration(String key) {

        Animation<TextureRegion> animation = animations.get(key);

        if (animation == null) return 0f;

        return animation.getAnimationDuration();
    }

    public boolean isAnimationFinished(String key, float stateTime) {

        Animation<TextureRegion> animation = animations.get(key);

        if (animation == null) return true;

        return animation.isAnimationFinished(stateTime);
    }

    public boolean hasAnimation(String key) {
        return animations.containsKey(key);
    }

    public void dispose() {

        for (Texture texture : textures.values()) {
            texture.dispose();
        }

        if (background != null) {
            background.dispose();
            background = null;
        }

        if (ground != null) {
            ground.dispose();
            ground = null;
        }

        if (platformSheet != null) {
            platformSheet.dispose();
            platformSheet = null;
            platformVariants = null;
        }

        textures.clear();
        animations.clear();
        firstFrames.clear();
    }
}
