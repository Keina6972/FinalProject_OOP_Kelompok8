package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.utils.GeometryUtils;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class OmniSlashBarrageAttack implements BossAttack {
    private enum Phase { WINDUP_OUT, DASH_OUT, BARRAGE, DASH_IN, DONE }

    private static final float BARRAGE_DURATION = 5.0f;
    private static final float SPAWN_INTERVAL = 0.65f;
    private static final float TELEGRAPH_TIME = 0.75f;
    private static final float STRIKE_TIME = 0.14f;

    private static final float DASH_OUT_TIME = 0.22f;
    private static final float DASH_IN_TIME = 0.25f;
    private static final float OFF_ARENA_Y = WorldConfig.WORLD_HEIGHT + 160f;

    private static final float DASH_LENGTH = 16f;
    private static final float DASH_GAP = 10f;
    private static final float SLASH_THICKNESS = 22f;
    private static final float DAMAGE = 15f;

    private static final float BOSS_DRAW_HEIGHT = 165f;
    private static final float BOSS_DRAW_WIDTH = BOSS_DRAW_HEIGHT * (266f / 175f);

    private static final Color TELEGRAPH_COLOR = new Color(0.45f, 0.04f, 0.08f, 1f);
    private static final Color SLASH_COLOR = Color.SCARLET;
    private static final Color BOSS_SILHOUETTE_COLOR = new Color(0.75f, 0.10f, 0.25f, 1f);

    private Boss2Assets assets;
    private boolean hasSprite = false;

    private static class SlashLine {
        final float ax, ay;
        final float bx, by;
        float timer;
        boolean striking = false;
        boolean hasHit = false;

        SlashLine(float ax, float ay, float bx, float by, float telegraphTime) {
            this.ax = ax;
            this.ay = ay;
            this.bx = bx;
            this.by = by;
            this.timer = telegraphTime;
        }
    }

    private final List<SlashLine> slashes = new ArrayList<>();

    private Enemy owner;
    private Player target;
    private Phase phase = Phase.DONE;

    private float timer;
    private float elapsed;
    private float barrageTimer;
    private float spawnTimer;

    private float startX, startY;
    private float destX, destY;

    @Override
    public void start(Enemy owner, Player target) {
        this.owner = owner;
        this.target = target;
        this.slashes.clear();

        this.startX = owner.getX();
        this.startY = owner.getY();
        this.destX = startX;
        this.destY = OFF_ARENA_Y;

        this.phase = Phase.WINDUP_OUT;
        this.timer = 0.18f;
        this.elapsed = 0f;
    }

    @Override
    public void update(float dt) {
        if (phase == Phase.DONE) return;

        switch (phase) {
            case WINDUP_OUT:
                timer -= dt;
                if (timer <= 0f) {
                    phase = Phase.DASH_OUT;
                    elapsed = 0f;
                    AudioManager.getInstance().play(SoundType.BOSS_DASH);
                }
                break;

            case DASH_OUT:
                elapsed += dt;
                float uOut = Math.min(elapsed / DASH_OUT_TIME, 1f);
                float easedOut = 1f - (1f - uOut) * (1f - uOut);
                owner.setX(startX + (destX - startX) * easedOut);
                owner.setY(startY + (destY - startY) * easedOut);

                if (uOut >= 1f) {
                    owner.setY(OFF_ARENA_Y);
                    phase = Phase.BARRAGE;
                    barrageTimer = BARRAGE_DURATION;
                    spawnTimer = 0f;
                }
                break;

            case BARRAGE:
                if (barrageTimer > 0f) {
                    barrageTimer -= dt;
                    spawnTimer -= dt;
                    if (spawnTimer <= 0f) {
                        spawnSlashThroughPlayer();
                        spawnTimer = SPAWN_INTERVAL;
                    }
                }

                updateSlashes(dt);

                if (barrageTimer <= 0f && slashes.isEmpty()) {
                    beginDashIn();
                }
                break;

            case DASH_IN:
                elapsed += dt;
                float uIn = Math.min(elapsed / DASH_IN_TIME, 1f);
                float easedIn = 1f - (1f - uIn) * (1f - uIn);
                owner.setX(startX + (destX - startX) * easedIn);
                owner.setY(startY + (destY - startY) * easedIn);

                if (uIn >= 1f) {
                    owner.setX(destX);
                    owner.setY(WorldConfig.GROUND_Y);
                    phase = Phase.DONE;
                }
                break;

            default:
                break;
        }
    }

    private void spawnSlashThroughPlayer() {
        float w = WorldConfig.WORLD_WIDTH;
        float h = WorldConfig.WORLD_HEIGHT;
        float floor = WorldConfig.GROUND_Y;

        float cx = MathUtils.clamp(target.getCenterX(), 24f, w - 24f);
        float cy = MathUtils.clamp(target.getCenterY(), floor + 16f, h - 24f);

        float entryAngleDeg = MathUtils.random(20f, 160f);
        float rad = entryAngleDeg * MathUtils.degreesToRadians;
        float dx = -MathUtils.cos(rad);
        float dy = -MathUtils.sin(rad);

        float tMin = -Float.MAX_VALUE;
        float tMax = Float.MAX_VALUE;

        if (Math.abs(dx) > 1e-5f) {
            float tx1 = (0f - cx) / dx;
            float tx2 = (w - cx) / dx;
            tMin = Math.max(tMin, Math.min(tx1, tx2));
            tMax = Math.min(tMax, Math.max(tx1, tx2));
        }
        if (Math.abs(dy) > 1e-5f) {
            float ty1 = (floor - cy) / dy;
            float ty2 = (h - cy) / dy;
            tMin = Math.max(tMin, Math.min(ty1, ty2));
            tMax = Math.min(tMax, Math.max(ty1, ty2));
        }

        float ax = cx + tMin * dx;
        float ay = cy + tMin * dy;
        float bx = cx + tMax * dx;
        float by = cy + tMax * dy;

        slashes.add(new SlashLine(ax, ay, bx, by, TELEGRAPH_TIME));
    }

    private void updateSlashes(float dt) {
        Iterator<SlashLine> it = slashes.iterator();
        while (it.hasNext()) {
            SlashLine s = it.next();
            s.timer -= dt;

            if (!s.striking) {
                if (s.timer <= 0f) {
                    s.striking = true;
                    s.timer = STRIKE_TIME;
                    AudioManager.getInstance().play(SoundType.BOSS_DASH, 1.0f, 0.06f);
                }
            } else {
                if (!s.hasHit && target != null && target.isActive()) {
                    if (GeometryUtils.segmentHitsRect(s.ax, s.ay, s.bx, s.by, SLASH_THICKNESS / 2f, target.getBounds())) {
                        s.hasHit = true;
                        target.takeDamage(DAMAGE);
                    }
                }
                if (s.timer <= 0f) {
                    it.remove();
                }
            }
        }
    }

    private void beginDashIn() {
        float w = WorldConfig.WORLD_WIDTH;
        float landingX = (target.getCenterX() < w / 2f)
            ? w - owner.getWidth() - 140f
            : 140f;

        startX = landingX;
        startY = OFF_ARENA_Y;
        destX = landingX;
        destY = WorldConfig.GROUND_Y;

        owner.setX(startX);
        owner.setY(startY);

        phase = Phase.DASH_IN;
        elapsed = 0f;
        AudioManager.getInstance().play(SoundType.BOSS_DASH);
    }

    @Override
    public void setAssets(Boss2Assets assets) {
        this.assets = assets;
    }

    @Override
    public String getAnimationKey() {
        switch (phase) {
            case WINDUP_OUT: return "omni_windup";
            case DASH_OUT:
            case BARRAGE:
            case DASH_IN: return "omni_dash";
            default: return null;
        }
    }

    @Override
    public float getAnimationTime() {
        if (phase == Phase.WINDUP_OUT) {
            return Math.max(0f, 0.18f - timer);
        }
        return elapsed;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (phase == Phase.DONE || assets == null) return;

        if (assets.getRegion("omni_slash_fx") != null || assets.getRegion("dash_above") != null) {
            hasSprite = true;
        }

        for (SlashLine s : slashes) {
            if (!s.striking) continue;

            float strikeElapsed = Math.max(0f, STRIKE_TIME - s.timer);
            float dx = s.bx - s.ax;
            float dy = s.by - s.ay;
            float len = (float) Math.hypot(dx, dy);
            if (len < 1f) continue;

            float angleDeg = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
            float progress = 1f - MathUtils.clamp(s.timer / STRIKE_TIME, 0f, 1f);

            TextureRegion dashTex = assets.getFrame("dash_above", strikeElapsed);
            if (dashTex != null) {
                float bossCenterX = MathUtils.lerp(s.ax, s.bx, progress);
                float bossCenterY = MathUtils.lerp(s.ay, s.by, progress);

                // Flip horizontal jika arah tebasan ke kiri agar boss menghadap arah dash & tidak terbalik
                boolean movingRight = dx >= 0f;
                float scaleX = movingRight ? 1f : -1f;
                float bossRotation = movingRight ? angleDeg : angleDeg - 180f;

                batch.draw(
                    dashTex,
                    bossCenterX - BOSS_DRAW_WIDTH / 2f,
                    bossCenterY - BOSS_DRAW_HEIGHT / 2f,
                    BOSS_DRAW_WIDTH / 2f,
                    BOSS_DRAW_HEIGHT / 2f,
                    BOSS_DRAW_WIDTH,
                    BOSS_DRAW_HEIGHT,
                    scaleX,
                    1f,
                    bossRotation
                );
            }

            // Render efek garis tebasan di atas sprite boss
            TextureRegion slashTex = assets.getFrame("omni_slash_fx", strikeElapsed);
            if (slashTex != null) {
                float thickness = SLASH_THICKNESS * (1f - 0.45f * progress);

                batch.draw(
                    slashTex,
                    s.ax, s.ay - thickness / 2f,
                    0f, thickness / 2f,
                    len, thickness,
                    1f, 1f,
                    angleDeg
                );
            }
        }
    }

    @Override
    public void render(ShapeRenderer shape) {
        if (phase == Phase.DONE) return;

        if (!hasSprite) {
            if (phase == Phase.WINDUP_OUT) {
                shape.setColor(Color.RED);
                shape.rect(owner.getX() - 5f, owner.getY() - 5f, owner.getWidth() + 10f, owner.getHeight() + 10f);
            } else if (phase == Phase.DASH_OUT || phase == Phase.DASH_IN) {
                shape.setColor(SLASH_COLOR);
                shape.rectLine(
                    startX + owner.getWidth() / 2f,
                    startY + owner.getHeight() / 2f,
                    owner.getCenterX(),
                    owner.getCenterY(),
                    20f
                );
            }
        }

        for (SlashLine s : slashes) {
            if (!s.striking) {
                drawDashedLine(shape, s);
            } else if (!hasSprite) {
                drawStrike(shape, s);
            }
        }
    }

    private void drawDashedLine(ShapeRenderer shape, SlashLine s) {
        float dx = s.bx - s.ax;
        float dy = s.by - s.ay;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1f) return;

        float ux = dx / len;
        float uy = dy / len;

        float urgency = 1f - MathUtils.clamp(s.timer / TELEGRAPH_TIME, 0f, 1f);
        shape.setColor(TELEGRAPH_COLOR);
        float thickness = 3f + 2f * urgency;

        float pos = 0f;
        while (pos < len) {
            float end = Math.min(pos + DASH_LENGTH, len);
            shape.rectLine(
                s.ax + ux * pos, s.ay + uy * pos,
                s.ax + ux * end, s.ay + uy * end,
                thickness
            );
            pos += DASH_LENGTH + DASH_GAP;
        }
    }

    private void drawStrike(ShapeRenderer shape, SlashLine s) {
        float progress = 1f - MathUtils.clamp(s.timer / STRIKE_TIME, 0f, 1f);

        shape.setColor(SLASH_COLOR);
        shape.rectLine(s.ax, s.ay, s.bx, s.by, SLASH_THICKNESS * (1f - 0.45f * progress));

        shape.setColor(Color.WHITE);
        shape.rectLine(s.ax, s.ay, s.bx, s.by, 6f * (1f - progress));

        float bossX = MathUtils.lerp(s.ax, s.bx, progress) - owner.getWidth() / 2f;
        float bossY = MathUtils.lerp(s.ay, s.by, progress) - owner.getHeight() / 2f;
        shape.setColor(BOSS_SILHOUETTE_COLOR);
        shape.rect(bossX, bossY, owner.getWidth(), owner.getHeight());
    }

    @Override
    public boolean isOffArena() {
        return phase == Phase.DASH_OUT || phase == Phase.BARRAGE || phase == Phase.DASH_IN;
    }

    @Override
    public boolean isFinished() {
        return phase == Phase.DONE;
    }
}
