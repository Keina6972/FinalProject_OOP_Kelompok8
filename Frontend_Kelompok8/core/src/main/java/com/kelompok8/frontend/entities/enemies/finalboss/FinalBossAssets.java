package com.kelompok8.frontend.entities.enemies.finalboss;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.kelompok8.frontend.Assets.GameAssetManager;

import java.util.HashMap;
import java.util.Map;

public class FinalBossAssets {

    private final GameAssetManager assetManager;

    private final Map<String, Animation<TextureRegion>> animations =
        new HashMap<>();

    private final Map<String, TextureRegion> firstFrames =
        new HashMap<>();

    public FinalBossAssets(GameAssetManager assetManager) {

        if (assetManager == null) {
            throw new IllegalArgumentException(
                "GameAssetManager tidak boleh null."
            );
        }

        this.assetManager = assetManager;
    }

    // ==================================================
    // ALL ANIMATIONS
    // ==================================================

    public void loadAllAnimations() {

        loadPhase1Animations();

        loadPhase2Animations();

        validateRequiredAnimations();

        System.out.println(
            "[FINAL BOSS ASSETS] All animations loaded: "
                + animations.size()
        );
    }

    // ==================================================
    // PHASE 1 ANIMATIONS
    // ==================================================

    public void loadPhase1Animations() {

        loadPhase1MovementAnimations();

        loadPhase1AttackAnimations();
    }

    // ==================================================
    // PHASE 1 MOVEMENT
    // ==================================================

    public void loadPhase1MovementAnimations() {

        // IDLE V1

        loadGridAnimation(
            "IDLE_V1",
            "FinalBossV1/IdelV1.png",
            4, 2, 8,
            0.12f,
            Animation.PlayMode.LOOP
        );

        // MOVE V1

        loadGridAnimation(
            "MOVE_V1",
            "FinalBossV1/MoveV1.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.LOOP
        );

        // DASH V1

        loadGridAnimation(
            "DASH_V1",
            "FinalBossV1/DashV1.png",
            6, 2, 12,
            0.07f,
            Animation.PlayMode.NORMAL
        );
    }

    // ==================================================
    // PHASE 1 ATTACK
    // ==================================================

    public void loadPhase1AttackAnimations() {

        // SHOOT V1

        loadGridAnimation(
            "SHOOT_V1",
            "FinalBossV1/ShootV1.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // BULLET V1

        loadGridAnimation(
            "BULLET_V1",
            "FinalBossV1/BulletV1.png",
            8, 1, 8,
            0.07f,
            Animation.PlayMode.LOOP
        );

        // WINGS ATTACK V1

        loadGridAnimation(
            "WINGS_ATTACK_V1",
            "FinalBossV1/Wings Attack.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // DEATH V1

        loadGridAnimation(
            "DEATH_V1",
            "FinalBossV1/MatiV1.png",
            8, 1, 8,
            0.12f,
            Animation.PlayMode.NORMAL
        );
    }

    // ==================================================
    // PHASE 2 ANIMATIONS
    // ==================================================

    public void loadPhase2Animations() {

        loadPhase2MovementAnimations();

        loadPhase2AttackAnimations();

        loadPhase2EffectAnimations();
    }

    // ==================================================
    // PHASE 2 MOVEMENT
    // ==================================================

    public void loadPhase2MovementAnimations() {

        // AWAKENING V2

        loadGridAnimation(
            "AWAKENING_V2",
            "FinalBossV2/KebangkitanV2.png",
            8, 3, 24,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // IDLE V2

        loadGridAnimation(
            "IDLE_V2",
            "FinalBossV2/IdelV2.png",
            8, 1, 8,
            0.12f,
            Animation.PlayMode.LOOP
        );

        // MOVE V2

        loadGridAnimation(
            "MOVE_V2",
            "FinalBossV2/MoveV2.png",
            8, 1, 8,
            0.08f,
            Animation.PlayMode.LOOP
        );

        // DASH V2

        loadGridAnimation(
            "DASH_V2",
            "FinalBossV2/DashV2.png",
            8, 3, 24,
            0.07f,
            Animation.PlayMode.NORMAL
        );

        // DIVE V2

        loadGridAnimation(
            "DIVE_V2",
            "FinalBossV2/MenukikV2.png",
            8, 2, 16,
            0.07f,
            Animation.PlayMode.NORMAL
        );

        // TAKE OFF V2

        loadGridAnimation(
            "TAKE_OFF_V2",
            "FinalBossV2/TaakeOffV2.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // DEATH V2

        loadGridAnimation(
            "DEATH_V2",
            "FinalBossV2/MatiV2.png",
            8, 3, 24,
            0.10f,
            Animation.PlayMode.NORMAL
        );
    }

    // ==================================================
    // PHASE 2 ATTACK
    // ==================================================

    public void loadPhase2AttackAnimations() {

        // CHARGE ENERGY V2

        loadGridAnimation(
            "CHARGE_ENERGY_V2",
            "FinalBossV2/ChargeEnergyV2.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // SLASH ATTACK V2

        loadGridAnimation(
            "SLASH_ATTACK_V2",
            "FinalBossV2/SlashAnimationV2.png",
            8, 1, 8,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // SLASH PROJECTILE V2

        loadGridAnimation(
            "SLASH_PROJECTILE_V2",
            "FinalBossV2/SlashV2.png",
            8, 1, 8,
            0.08f,
            Animation.PlayMode.NORMAL
        );
    }

    // ==================================================
    // PHASE 2 EFFECTS
    // ==================================================

    public void loadPhase2EffectAnimations() {

        // ROAR V2

        loadGridAnimation(
            "ROAR_V2",
            "FinalBossV2/BerteriakV2.png",
            8, 4, 32,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // SHOCKWAVE V2

        loadGridAnimation(
            "SHOCKWAVE_V2",
            "FinalBossV2/GelombangV2.png",
            8, 3, 24,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // METEOR ANIMATION V2

        loadGridAnimation(
            "METEOR_ANIMATION_V2",
            "FinalBossV2/MeteorAnimasiV2.png",
            8, 4, 32,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // METEOR PROJECTILE V2

        loadGridAnimation(
            "METEOR_PROJECTILE_V2",
            "FinalBossV2/MeteorV2.png",
            8, 3, 24,
            0.08f,
            Animation.PlayMode.LOOP
        );

        // PROJECTILE V2

        loadGridAnimation(
            "PROJECTILE_V2",
            "FinalBossV2/ProyectailV2.png",
            8, 1, 8,
            0.08f,
            Animation.PlayMode.LOOP
        );

        // ULTIMATE V2

        loadGridAnimation(
            "ULTIMATE_V2",
            "FinalBossV2/UltimateV2.png",
            8, 3, 24,
            0.08f,
            Animation.PlayMode.NORMAL
        );

        // ULTIMATE BEAM V2

        loadGridAnimation(
            "ULTIMATE_BEAM_V2",
            "FinalBossV2/UltimateBeamV2.png",
            8, 2, 16,
            0.08f,
            Animation.PlayMode.LOOP
        );
    }

    // ==================================================
    // GRID ANIMATION LOADER
    // ==================================================

    public void loadGridAnimation(
        String key,
        String path,
        int columns,
        int rows,
        int frameCount,
        float frameDuration,
        Animation.PlayMode playMode
    ) {

        if (animations.containsKey(key)) {
            return;
        }

        validateAnimationConfig(
            key,
            columns,
            rows,
            frameCount,
            frameDuration,
            playMode
        );

        Texture texture = assetManager.loadTexture(path);

        if (texture == null) {
            throw new IllegalStateException(
                "Texture tidak ditemukan: " + path
            );
        }

        if (
            texture.getWidth() < columns ||
                texture.getHeight() < rows
        ) {

            throw new IllegalStateException(
                "Ukuran spritesheet terlalu kecil: " + path
            );
        }

        TextureRegion[] frames =
            new TextureRegion[frameCount];

        for (int i = 0; i < frameCount; i++) {

            int row = i / columns;

            int column = i % columns;

            int x1 = Math.round(
                column * texture.getWidth() / (float) columns
            );

            int x2 = Math.round(
                (column + 1) * texture.getWidth() / (float) columns
            );

            int y1 = Math.round(
                row * texture.getHeight() / (float) rows
            );

            int y2 = Math.round(
                (row + 1) * texture.getHeight() / (float) rows
            );

            int frameWidth = x2 - x1;

            int frameHeight = y2 - y1;

            int libGdxY =
                texture.getHeight() - y2;

            if (frameWidth <= 0 || frameHeight <= 0) {

                throw new IllegalStateException(
                    "Ukuran frame tidak valid: " + key
                );
            }

            frames[i] = new TextureRegion(
                texture,
                x1,
                libGdxY,
                frameWidth,
                frameHeight
            );
        }

        registerAnimation(
            key,
            frames,
            frameDuration,
            playMode
        );

        System.out.println(
            "[FINAL BOSS ASSETS] Loaded: " + key
        );
    }

    // ==================================================
    // CUSTOM FRAME LOADER
    // ==================================================

    // FRAME DATA: {X, Y, WIDTH, HEIGHT}
    // KOORDINAT MENGGUNAKAN ORIGIN KIRI ATAS.

    public void loadCustomAnimation(
        String key,
        String path,
        int[][] frameData,
        float frameDuration,
        Animation.PlayMode playMode
    ) {

        if (animations.containsKey(key)) {
            return;
        }

        if (
            key == null ||
                key.trim().isEmpty() ||
                path == null ||
                path.trim().isEmpty()
        ) {

            throw new IllegalArgumentException(
                "Key dan path tidak boleh kosong."
            );
        }

        if (frameData == null || frameData.length == 0) {

            throw new IllegalArgumentException(
                "Frame data kosong: " + key
            );
        }

        if (
            frameDuration <= 0f ||
                playMode == null
        ) {

            throw new IllegalArgumentException(
                "Konfigurasi animasi tidak valid: " + key
            );
        }

        Texture texture = assetManager.loadTexture(path);

        if (texture == null) {

            throw new IllegalStateException(
                "Texture tidak ditemukan: " + path
            );
        }

        TextureRegion[] frames =
            new TextureRegion[frameData.length];

        for (int i = 0; i < frameData.length; i++) {

            if (
                frameData[i] == null ||
                    frameData[i].length != 4
            ) {

                throw new IllegalArgumentException(
                    "Format frame tidak valid: " + key
                );
            }

            int x = frameData[i][0];

            int y = frameData[i][1];

            int width = frameData[i][2];

            int height = frameData[i][3];

            if (
                x < 0 ||
                    y < 0 ||
                    width <= 0 ||
                    height <= 0 ||
                    x + width > texture.getWidth() ||
                    y + height > texture.getHeight()
            ) {

                throw new IllegalArgumentException(
                    "Koordinat frame di luar gambar: " + key
                );
            }

            int libGdxY =
                texture.getHeight() - y - height;

            frames[i] = new TextureRegion(
                texture,
                x,
                libGdxY,
                width,
                height
            );
        }

        registerAnimation(
            key,
            frames,
            frameDuration,
            playMode
        );

        System.out.println(
            "[FINAL BOSS ASSETS] Loaded custom: " + key
        );
    }

    // ==================================================
    // VALIDATION
    // ==================================================

    private void validateAnimationConfig(
        String key,
        int columns,
        int rows,
        int frameCount,
        float frameDuration,
        Animation.PlayMode playMode
    ) {

        if (
            key == null ||
                key.trim().isEmpty()
        ) {

            throw new IllegalArgumentException(
                "Animation key tidak boleh kosong."
            );
        }

        if (
            columns <= 0 ||
                rows <= 0 ||
                frameCount <= 0 ||
                frameCount > columns * rows
        ) {

            throw new IllegalArgumentException(
                "Konfigurasi grid tidak valid: " + key
            );
        }

        if (
            frameDuration <= 0f ||
                playMode == null
        ) {

            throw new IllegalArgumentException(
                "Durasi atau play mode tidak valid: " + key
            );
        }
    }

    // ==================================================
    // REQUIRED ANIMATION VALIDATION
    // ==================================================

    public void validateRequiredAnimations() {

        String[] requiredKeys = {

            // PHASE 1
            "IDLE_V1",
            "MOVE_V1",
            "DASH_V1",
            "SHOOT_V1",
            "BULLET_V1",
            "WINGS_ATTACK_V1",
            "DEATH_V1",

            // PHASE 2
            "AWAKENING_V2",
            "IDLE_V2",
            "MOVE_V2",
            "DASH_V2",
            "DIVE_V2",
            "TAKE_OFF_V2",
            "DEATH_V2",

            // PHASE 2 ATTACK
            "CHARGE_ENERGY_V2",
            "SLASH_ATTACK_V2",
            "SLASH_PROJECTILE_V2",

            // PHASE 2 EFFECTS
            "ROAR_V2",
            "SHOCKWAVE_V2",
            "METEOR_ANIMATION_V2",
            "METEOR_PROJECTILE_V2",
            "PROJECTILE_V2",
            "ULTIMATE_V2",
            "ULTIMATE_BEAM_V2"
        };

        for (String key : requiredKeys) {

            if (!animations.containsKey(key)) {

                throw new IllegalStateException(
                    "Animation Final Boss belum dimuat: " + key
                );
            }
        }

        System.out.println(
            "[FINAL BOSS ASSETS] Validation successful."
        );
    }

    // ==================================================
    // REGISTER ANIMATION
    // ==================================================

    private void registerAnimation(
        String key,
        TextureRegion[] frames,
        float frameDuration,
        Animation.PlayMode playMode
    ) {

        if (
            frames == null ||
                frames.length == 0
        ) {

            throw new IllegalArgumentException(
                "Frame animasi kosong: " + key
            );
        }

        Animation<TextureRegion> animation =
            new Animation<>(
                frameDuration,
                frames
            );

        animation.setPlayMode(playMode);

        animations.put(key, animation);

        firstFrames.put(key, frames[0]);
    }

    // ==================================================
    // ACCESSORS
    // ==================================================

    public Animation<TextureRegion> getAnimation(String key) {

        return animations.get(key);
    }

    public TextureRegion getFrame(
        String key,
        float stateTime
    ) {

        Animation<TextureRegion> animation =
            animations.get(key);

        if (animation == null) {
            return null;
        }

        return animation.getKeyFrame(stateTime);
    }

    public TextureRegion getFirstFrame(String key) {

        return firstFrames.get(key);
    }

    public float getDuration(String key) {

        Animation<TextureRegion> animation =
            animations.get(key);

        if (animation == null) {

            throw new IllegalStateException(
                "Animation belum dimuat: " + key
            );
        }

        return animation.getAnimationDuration();
    }

    public boolean isAnimationFinished(
        String key,
        float stateTime
    ) {

        Animation<TextureRegion> animation =
            animations.get(key);

        if (animation == null) {
            return false;
        }

        return animation.isAnimationFinished(stateTime);
    }

    public boolean hasAnimation(String key) {

        return animations.containsKey(key);
    }

    public void setPlayMode(
        String key,
        Animation.PlayMode playMode
    ) {

        Animation<TextureRegion> animation =
            animations.get(key);

        if (
            animation != null &&
                playMode != null
        ) {

            animation.setPlayMode(playMode);
        }
    }

    // ==================================================
    // CLEANUP
    // ==================================================

    // Texture tetap dikelola oleh GameAssetManager.

    public void clear() {

        animations.clear();

        firstFrames.clear();
    }
}
