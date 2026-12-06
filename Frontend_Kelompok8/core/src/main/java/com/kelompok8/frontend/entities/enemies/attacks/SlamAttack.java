package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.List;

public class SlamAttack implements BossAttack {
    private enum Phase { WINDUP, SLAM, RECOVERY, DONE }
    private enum BlockPhase { WAITING, RISING, HOLDING, RETRACTING, DONE }

    private static final Color WARNING_COLOR = new Color(0.55f, 0.12f, 0.18f, 1f);
    private static final Color SLAM_COLOR = Color.SCARLET;

    private static final float BLOCK_WIDTH = 24f;
    private static final float BLOCK_STEP = 28f;
    private static final float RISE_TIME = 0.09f;
    private static final float HOLD_TIME = 0.06f;
    private static final float RETRACT_TIME = 0.16f;

    private static class WaveBlock {
        final float centerX;
        BlockPhase phase = BlockPhase.WAITING;
        float timer;
        float height = 0f;

        WaveBlock(float centerX, float delay) {
            this.centerX = centerX;
            this.timer = delay;
        }
    }

    private final float windupTime;
    private final float hopHeight;
    private final float slamSpeed;
    private final float waveSpeed;
    private final float waveHeight;
    private final float recoveryTime;
    private final float damage;

    private final List<WaveBlock> blocks = new ArrayList<>();
    private final Rectangle blockHitbox = new Rectangle();

    private Phase phase = Phase.DONE;
    private float timer;
    private float phaseTime;
    private float startY;
    private float apexY;
    private boolean hasHit;

    private Enemy owner;
    private Player target;

    private Boss2Assets assets;
    private boolean hasSprite = false;

    public SlamAttack(float windupTime, float hopHeight, float slamSpeed, float waveSpeed, float waveHeight, float recoveryTime, float damage) {
        this.windupTime = windupTime;
        this.hopHeight = hopHeight;
        this.slamSpeed = slamSpeed;
        this.waveSpeed = waveSpeed;
        this.waveHeight = waveHeight;
        this.recoveryTime = recoveryTime;
        this.damage = damage;
    }

    @Override
    public void start(Enemy owner, Player target) {
        this.owner = owner;
        this.target = target;
        this.startY = owner.getY();
        this.hasHit = false;
        this.blocks.clear();

        boolean airborne = startY > WorldConfig.GROUND_Y + 5f;
        this.apexY = airborne ? startY : WorldConfig.GROUND_Y + hopHeight;

        enter(Phase.WINDUP, windupTime);
    }

    @Override
    public void update(float dt) {
        if (phase == Phase.DONE) return;
        timer -= dt;
        phaseTime += dt;

        float maxX = Math.max(0f, WorldConfig.WORLD_WIDTH - owner.getWidth());
        float maxY = Math.max(WorldConfig.GROUND_Y + 120f, WorldConfig.WORLD_HEIGHT - owner.getHeight());

        switch (phase) {
            case WINDUP:
                float p = Math.min(1f, phaseTime / Math.max(windupTime, 0.0001f));
                float eased = 1f - (1f - p) * (1f - p);
                owner.setY(startY + (apexY - startY) * eased);
                if (timer <= 0f) {
                    enter(Phase.SLAM, 0f);
                }
                break;

            case SLAM:
                float nextY = owner.getY() - slamSpeed * dt;
                owner.setY(Math.max(WorldConfig.GROUND_Y, nextY));

                if (!hasHit && target.isActive() && owner.getBounds().overlaps(target.getBounds())) {
                    hasHit = true;
                    target.takeDamage(damage);
                }

                if (owner.getY() <= WorldConfig.GROUND_Y) {
                    owner.setY(WorldConfig.GROUND_Y);
                    AudioManager.getInstance().play(SoundType.BOSS_SLAM);
                    spawnShockwave(owner.getCenterX());
                    enter(Phase.RECOVERY, recoveryTime);
                }
                break;

            case RECOVERY:
                boolean allBlocksDone = updateBlocks(dt);
                if (timer <= 0f && allBlocksDone) {
                    blocks.clear();
                    phase = Phase.DONE;
                }
                break;

            default:
                break;
        }
    }

    private void spawnShockwave(float impactX) {
        blocks.clear();
        float screenW = Gdx.graphics.getWidth();

        blocks.add(new WaveBlock(impactX, 0f));

        for (float x = impactX + BLOCK_STEP; x <= screenW + BLOCK_WIDTH; x += BLOCK_STEP) {
            float delay = (x - impactX) / waveSpeed;
            blocks.add(new WaveBlock(x, delay));
        }

        for (float x = impactX - BLOCK_STEP; x >= -BLOCK_WIDTH; x -= BLOCK_STEP) {
            float delay = (impactX - x) / waveSpeed;
            blocks.add(new WaveBlock(x, delay));
        }
    }

    private boolean updateBlocks(float dt) {
        boolean allDone = true;

        for (WaveBlock b : blocks) {
            if (b.phase == BlockPhase.DONE) continue;
            allDone = false;
            b.timer -= dt;

            switch (b.phase) {
                case WAITING:
                    if (b.timer <= 0f) {
                        b.phase = BlockPhase.RISING;
                        b.timer = RISE_TIME;
                    }
                    break;

                case RISING:
                    float riseProg = 1f - Math.max(b.timer, 0f) / RISE_TIME;
                    b.height = waveHeight * (1f - (1f - riseProg) * (1f - riseProg));
                    checkBlockHit(b);
                    if (b.timer <= 0f) {
                        b.phase = BlockPhase.HOLDING;
                        b.timer = HOLD_TIME;
                    }
                    break;

                case HOLDING:
                    b.height = waveHeight;
                    checkBlockHit(b);
                    if (b.timer <= 0f) {
                        b.phase = BlockPhase.RETRACTING;
                        b.timer = RETRACT_TIME;
                    }
                    break;

                case RETRACTING:
                    float retractProg = 1f - Math.max(b.timer, 0f) / RETRACT_TIME;
                    b.height = waveHeight * (1f - retractProg);
                    if (b.height > 6f) checkBlockHit(b);
                    if (b.timer <= 0f) {
                        b.phase = BlockPhase.DONE;
                        b.height = 0f;
                    }
                    break;

                default:
                    break;
            }
        }

        return allDone;
    }

    private void checkBlockHit(WaveBlock b) {
        if (hasHit || target == null || !target.isActive()) return;
        blockHitbox.set(b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
        if (blockHitbox.overlaps(target.getBounds())) {
            hasHit = true;
            target.takeDamage(damage);
        }
    }

    private void enter(Phase next, float duration) {
        phase = next;
        timer = duration;
        phaseTime = 0f;
    }

    @Override
    public void setAssets(Boss2Assets assets) {
        this.assets = assets;
    }

    @Override
    public String getAnimationKey() {
        switch (phase) {
            case WINDUP: return "slam_windup";
            case SLAM: return "slam_fall";
            case RECOVERY: return phaseTime < 0.30f ? "slam_recovery" : "idle";
            default: return null;
        }
    }

    @Override
    public float getAnimationTime() {
        return phaseTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (phase == Phase.DONE || assets == null) return;

        TextureRegion blockTex = assets.getRegion("shockwave_block");
        if (blockTex != null) {
            for (WaveBlock b : blocks) {
                if (b.phase != BlockPhase.WAITING && b.phase != BlockPhase.DONE && b.height > 0f) {
                    batch.draw(blockTex, b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
                }
            }
            hasSprite = true;
        }
    }

    @Override
    public void render(ShapeRenderer shape) {
        if (phase == Phase.DONE || hasSprite) return;

        if (phase == Phase.WINDUP) {
            shape.setColor(WARNING_COLOR);
            shape.rect(owner.getCenterX() - 60f, WorldConfig.GROUND_Y, 120f, 6f);
        } else if (phase == Phase.SLAM) {
            shape.setColor(SLAM_COLOR);
            shape.rect(owner.getX() + 8f, owner.getY() + owner.getHeight(), owner.getWidth() - 16f, 35f);
        }

        shape.setColor(Color.WHITE);
        for (WaveBlock b : blocks) {
            if (b.phase != BlockPhase.WAITING && b.phase != BlockPhase.DONE && b.height > 0f) {
                shape.rect(b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
            }
        }
    }

    @Override
    public boolean isFinished() {
        return phase == Phase.DONE;
    }
}
