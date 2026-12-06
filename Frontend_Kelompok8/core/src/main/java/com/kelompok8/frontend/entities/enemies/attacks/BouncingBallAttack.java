package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BouncingBallAttack implements BossAttack {
    private enum Phase { WINDUP, BOUNCING, DONE }
    private enum BlockPhase { WAITING, RISING, HOLDING, RETRACTING, DONE }

    private static final float WINDUP_TIME = 0.35f;

    private static final float GRAVITY = -1000f;
    private static final float INITIAL_LAUNCH_VY = 680f;
    private static final float BOUNCE_VY = 800f;
    private static final float MIN_VX = 200f;
    private static final float MAX_VX = 300f;

    private static final float WAVE_SPEED = 680f;
    private static final float WAVE_HEIGHT = 44f;
    private static final float WAVE_DAMAGE = 15f;
    private static final float BLOCK_WIDTH = 22f;
    private static final float BLOCK_STEP = 26f;
    private static final float RISE_TIME = 0.08f;
    private static final float HOLD_TIME = 0.06f;
    private static final float RETRACT_TIME = 0.15f;
    private float bounceElapsed;

    private Boss2Assets assets;
    private boolean hasSprite = false;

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

    private static class Shockwave {
        final List<WaveBlock> blocks = new ArrayList<>();
        boolean hasHit = false;
    }

    private final List<Shockwave> waves = new ArrayList<>();
    private final Rectangle blockHitbox = new Rectangle();

    private Enemy owner;
    private Player target;
    private Phase phase = Phase.DONE;

    private float timer;
    private float vx;
    private float vy;

    @Override
    public void start(Enemy owner, Player target) {
        this.owner = owner;
        this.target = target;
        this.bounceElapsed = 0f;
        this.waves.clear();

        if (owner.getY() < WorldConfig.GROUND_Y) {
            owner.setY(WorldConfig.GROUND_Y);
        }

        float dir = (target != null && target.getCenterX() >= owner.getCenterX()) ? 1f : -1f;
        this.vx = dir * MathUtils.random(MIN_VX, MAX_VX);
        this.vy = 0f;

        this.phase = Phase.WINDUP;
        this.timer = WINDUP_TIME;
    }

    @Override
    public void update(float dt) {
        if (phase == Phase.DONE) return;

        if (owner == null || !owner.isActive()) {
            waves.clear();
            phase = Phase.DONE;
            return;
        }

        updateWaves(dt);

        if (phase == Phase.WINDUP) {
            timer -= dt;
            if (timer <= 0f) {
                phase = Phase.BOUNCING;
                vy = INITIAL_LAUNCH_VY;
            }
            return;
        }

        bounceElapsed += dt;
        vy += GRAVITY * dt;

        float nextX = owner.getX() + vx * dt;
        float nextY = owner.getY() + vy * dt;
        float maxX = WorldConfig.WORLD_WIDTH - owner.getWidth();

        if (nextX <= 0f) {
            nextX = 0f;
            vx = Math.abs(vx);
        } else if (nextX >= maxX) {
            nextX = maxX;
            vx = -Math.abs(vx);
        }

        if (nextY <= WorldConfig.GROUND_Y) {
            nextY = WorldConfig.GROUND_Y;
            vy = BOUNCE_VY;

            float dir = (vx >= 0f) ? 1f : -1f;
            vx = dir * MathUtils.random(MIN_VX, MAX_VX);

            AudioManager.getInstance().play(SoundType.BOSS_SLAM);

            spawnShockwave(nextX + owner.getWidth() / 2f);
        }

        owner.setX(nextX);
        owner.setY(nextY);
    }

    private void spawnShockwave(float impactX) {
        Shockwave wave = new Shockwave();
        float arenaW = WorldConfig.WORLD_WIDTH;

        wave.blocks.add(new WaveBlock(impactX, 0f));

        for (float x = impactX + BLOCK_STEP; x <= arenaW + BLOCK_WIDTH; x += BLOCK_STEP) {
            float delay = (x - impactX) / WAVE_SPEED;
            wave.blocks.add(new WaveBlock(x, delay));
        }

        for (float x = impactX - BLOCK_STEP; x >= -BLOCK_WIDTH; x -= BLOCK_STEP) {
            float delay = (impactX - x) / WAVE_SPEED;
            wave.blocks.add(new WaveBlock(x, delay));
        }

        waves.add(wave);
    }

    private void updateWaves(float dt) {
        Iterator<Shockwave> waveIt = waves.iterator();
        while (waveIt.hasNext()) {
            Shockwave wave = waveIt.next();
            boolean allDone = true;

            for (WaveBlock b : wave.blocks) {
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
                        b.height = WAVE_HEIGHT * (1f - (1f - riseProg) * (1f - riseProg));
                        checkBlockHit(wave, b);
                        if (b.timer <= 0f) {
                            b.phase = BlockPhase.HOLDING;
                            b.timer = HOLD_TIME;
                        }
                        break;

                    case HOLDING:
                        b.height = WAVE_HEIGHT;
                        checkBlockHit(wave, b);
                        if (b.timer <= 0f) {
                            b.phase = BlockPhase.RETRACTING;
                            b.timer = RETRACT_TIME;
                        }
                        break;

                    case RETRACTING:
                        float retractProg = 1f - Math.max(b.timer, 0f) / RETRACT_TIME;
                        b.height = WAVE_HEIGHT * (1f - retractProg);
                        if (b.height > 6f) checkBlockHit(wave, b);
                        if (b.timer <= 0f) {
                            b.phase = BlockPhase.DONE;
                            b.height = 0f;
                        }
                        break;

                    default:
                        break;
                }
            }

            if (allDone) {
                waveIt.remove();
            }
        }
    }

    private void checkBlockHit(Shockwave wave, WaveBlock b) {
        if (wave.hasHit || target == null || !target.isActive()) return;
        blockHitbox.set(b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
        if (blockHitbox.overlaps(target.getBounds())) {
            wave.hasHit = true;
            target.takeDamage(WAVE_DAMAGE);
        }
    }

    @Override
    public void setAssets(Boss2Assets assets) {
        this.assets = assets;
    }

    @Override
    public String getAnimationKey() {
        switch (phase) {
            case WINDUP: return "bounce_windup";
            case BOUNCING: return "bounce_ball";
            default: return null;
        }
    }

    @Override
    public float getAnimationTime() {
        if (phase == Phase.WINDUP) {
            return Math.max(0f, WINDUP_TIME - timer);
        }
        return bounceElapsed;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (phase == Phase.DONE || assets == null) return;

        TextureRegion blockTex = assets.getRegion("shockwave_block");
        if (blockTex != null) {
            for (Shockwave wave : waves) {
                for (WaveBlock b : wave.blocks) {
                    if (b.phase != BlockPhase.WAITING && b.phase != BlockPhase.DONE && b.height > 0f) {
                        batch.draw(blockTex, b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
                    }
                }
            }
            hasSprite = true;
        }
    }

    @Override
    public void render(ShapeRenderer shape) {
        if (phase == Phase.DONE || hasSprite) return;

        shape.setColor(Color.WHITE);
        for (Shockwave wave : waves) {
            for (WaveBlock b : wave.blocks) {
                if (b.phase != BlockPhase.WAITING && b.phase != BlockPhase.DONE && b.height > 0f) {
                    shape.rect(b.centerX - BLOCK_WIDTH / 2f, WorldConfig.GROUND_Y, BLOCK_WIDTH, b.height);
                }
            }
        }
    }

    @Override
    public boolean isFinished() {
        return phase == Phase.DONE || owner == null || !owner.isActive();
    }
}
