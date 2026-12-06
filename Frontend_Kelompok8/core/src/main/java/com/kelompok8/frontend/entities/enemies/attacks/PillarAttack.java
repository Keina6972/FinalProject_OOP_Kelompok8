package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.List;

// rikzi : Serangan pillar kek Pure Vessel dari hollow knight
// Rodinal Mukhtar Aulya:
// Integrasi spritesheet dan sinkronisasi animasi Flame Pillars.
public class PillarAttack implements BossAttack {

    private enum Phase {
        WAITING,
        WARNING,
        RISING,
        HOLDING,
        RETRACTING,
        DONE
    }

    private static final float FLOOR_Y = WorldConfig.GROUND_Y;

    // Hitbox collision penuh dari lantai (GROUND_Y) sampai puncak layar (WORLD_HEIGHT).
    private static final float PILLAR_WIDTH = 42f;
    private static final float PILLAR_HEIGHT = WorldConfig.WORLD_HEIGHT - FLOOR_Y;

    // Ukuran canvas spritesheet & anchor baseline.
    private static final float FRAME_SIZE = 512f;
    private static final float BASELINE_OFFSET = 72f;
    private static final float SPRITE_SCALE = 0.35f;

    private static final float DRAW_WIDTH = FRAME_SIZE * SPRITE_SCALE;
    private static final float WARNING_DRAW_SIZE = FRAME_SIZE * SPRITE_SCALE;

    // Tinggi total sprite agar bagian pilar di atas lantai (440/512 dari frame) pas setinggi PILLAR_HEIGHT.
    private static final float FULL_DRAW_HEIGHT =
        PILLAR_HEIGHT * (FRAME_SIZE / (FRAME_SIZE - BASELINE_OFFSET));

    // Jarak antarpilar.
    private static final float SPACING = 144f;
    private static final float EDGE_MARGIN = 48f;

    // Durasi animasi berdasarkan spritesheet 12 FPS.
    private static final float RISE_TIME = 0.45f;
    private static final float RETRACT_TIME = 0.30f;

    private static final float WAVE_INTERVAL = 1.5f;
    private static final float RECOVERY_TIME = 0.8f;

    private static final float SOUND_LEAD_TIME = 0.25f;

    private static final String WARNING_ANIMATION = "pillar_warning";
    private static final String ERUPT_ANIMATION = "pillar_erupt";
    private static final String FADE_ANIMATION = "pillar_fade";

    private static class Pillar {

        final float centerX;

        Phase phase = Phase.WAITING;

        float timer;
        float animationTime = 0f;

        float height = 0f;
        float progress = 0f;

        boolean hasDamagedTarget = false;

        boolean hasPlayedSound = false;

        Pillar(float centerX, float delay) {
            this.centerX = centerX;
            this.timer = delay;
        }
    }

    private final int waves;

    private final float warnTime;
    private final float holdTime;
    private final float damage;

    private final List<Pillar> pillars = new ArrayList<>();

    private Player target;
    private Boss1Assets bossAssets;

    private boolean finished = true;

    private float recoveryTimer;

    public PillarAttack(
        int waves,
        float warnTime,
        float holdTime,
        float damage
    ) {

        this.waves = Math.max(1, waves);

        this.warnTime = Math.max(0.01f, warnTime);
        this.holdTime = Math.max(0.01f, holdTime);

        this.damage = damage;
    }

    @Override
    public void start(Enemy owner, Player target) {

        this.target = target;

        if (owner instanceof MiniBossA) {
            bossAssets = ((MiniBossA) owner).getBossAssets();
        }

        pillars.clear();

        finished = false;

        recoveryTimer = RECOVERY_TIME;

        float worldWidth = WorldConfig.WORLD_WIDTH;

        // Posisi awal diacak.
        float baseOffset = MathUtils.random(0f, SPACING);

        for (int w = 0; w < waves; w++) {

            // Gelombang ganjil digeser setengah jarak.
            float shift = (w % 2 == 1)
                ? SPACING / 2f
                : 0f;

            float delay = w * WAVE_INTERVAL;

            float startX = baseOffset + shift;

            for (
                float x = startX;
                x <= worldWidth - EDGE_MARGIN;
                x += SPACING
            ) {

                if (x >= EDGE_MARGIN) {
                    pillars.add(new Pillar(x, delay));
                }
            }
        }
    }

    @Override
    public void update(float dt) {

        if (finished) return;

        boolean allDone = true;
        boolean waveSoundTriggeredThisFrame = false;

        for (Pillar p : pillars) {
            Phase prevPhase = p.phase;

            updatePillar(p, dt);

            if (!p.hasPlayedSound && (
                (p.phase == Phase.WARNING && p.timer <= SOUND_LEAD_TIME) ||
                    p.phase == Phase.RISING
            )) {
                p.hasPlayedSound = true;
                waveSoundTriggeredThisFrame = true;
            }

            if (p.phase != Phase.DONE) {
                allDone = false;
            }
        }

        if (waveSoundTriggeredThisFrame) {
            AudioManager.getInstance().play(SoundType.BOSS_PILLAR);
        }

        if (allDone) {

            recoveryTimer -= dt;

            if (recoveryTimer <= 0f) {
                finished = true;
            }
        }
    }

    private void updatePillar(Pillar p, float dt) {

        if (p.phase == Phase.DONE) return;

        p.timer -= dt;

        switch (p.phase) {

            case WAITING:

                if (p.timer <= 0f) {
                    enter(p, Phase.WARNING, warnTime);
                }

                break;

            case WARNING:

                p.animationTime += dt;

                p.progress = MathUtils.clamp(
                    1f - p.timer / warnTime,
                    0f,
                    1f
                );

                if (p.timer <= 0f) {
                    enter(p, Phase.RISING, RISE_TIME);
                }

                break;

            case RISING:

                p.animationTime += dt;

                p.progress = MathUtils.clamp(
                    1f - p.timer / RISE_TIME,
                    0f,
                    1f
                );

                float easedProgress =
                    1f - (1f - p.progress) * (1f - p.progress);

                p.height = PILLAR_HEIGHT * easedProgress;

                checkHit(p);

                if (p.timer <= 0f) {

                    p.height = PILLAR_HEIGHT;

                    enter(p, Phase.HOLDING, holdTime);
                }

                break;

            case HOLDING:
                p.animationTime += dt;
                p.height = PILLAR_HEIGHT;

                checkHit(p);

                break;

            case RETRACTING:

                p.animationTime += dt;

                p.progress = MathUtils.clamp(
                    1f - p.timer / RETRACT_TIME,
                    0f,
                    1f
                );

                p.height =
                    PILLAR_HEIGHT * (1f - p.progress);

                if (p.timer <= 0f) {

                    p.phase = Phase.DONE;
                    p.height = 0f;
                }

                break;

            default:
                break;
        }

        // Transisi HOLDING dipisahkan agar timer tetap konsisten.
        if (p.phase == Phase.HOLDING && p.timer <= 0f) {
            enter(p, Phase.RETRACTING, RETRACT_TIME);
        }
    }

    private void enter(
        Pillar p,
        Phase next,
        float duration
    ) {
        p.phase = next;
        p.timer = duration;
        p.progress = 0f;
        if (next != Phase.HOLDING) {
            p.animationTime = 0f;
        }
    }

    // =====================================================
    // COLLISION
    // =====================================================

    private void checkHit(Pillar p) {

        if (p.hasDamagedTarget) return;

        if (target == null || !target.isActive()) return;

        if (hitbox(p).overlaps(target.getBounds())) {

            target.takeDamage(damage);

            p.hasDamagedTarget = true;
        }
    }

    private Rectangle hitbox(Pillar p) {

        return new Rectangle(
            p.centerX - PILLAR_WIDTH / 2f,
            FLOOR_Y,
            PILLAR_WIDTH,
            p.height
        );
    }

    // =====================================================
    // SPRITE RENDERING
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (bossAssets == null) return;

        for (Pillar p : pillars) {

            switch (p.phase) {

                case WARNING:

                    drawAnimation(
                        batch,
                        WARNING_ANIMATION,
                        p,
                        WARNING_DRAW_SIZE
                    );

                    break;

                case RISING:
                case HOLDING:

                    drawAnimation(
                        batch,
                        ERUPT_ANIMATION,
                        p,
                        FULL_DRAW_HEIGHT
                    );

                    break;

                case RETRACTING:

                    drawAnimation(
                        batch,
                        FADE_ANIMATION,
                        p,
                        FULL_DRAW_HEIGHT
                    );

                    break;

                default:
                    break;
            }
        }
    }

    private void drawAnimation(
        SpriteBatch batch,
        String animationName,
        Pillar p,
        float drawHeight
    ) {

        TextureRegion frame = bossAssets.getFrame(
            animationName,
            p.animationTime
        );

        if (frame == null) return;

        float drawX = p.centerX - DRAW_WIDTH / 2f;

        // Menjaga pangkal pilar tetap menapak tepat di FLOOR_Y sesuai baseline frame asli (72/512).
        float drawY = FLOOR_Y - (BASELINE_OFFSET / FRAME_SIZE) * drawHeight;

        batch.draw(
            frame,
            drawX,
            drawY,
            DRAW_WIDTH,
            drawHeight
        );
    }

    // =====================================================
    // SHAPERENDERER FALLBACK
    // =====================================================

    @Override
    public void render(ShapeRenderer shape) {
        // Flame Pillars menggunakan SpriteBatch.
    }

    @Override
    public boolean isFinished() {
        return finished;
    }
}
