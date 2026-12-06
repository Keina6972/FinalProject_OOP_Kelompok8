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
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;

import com.kelompok8.frontend.utils.GeometryUtils;
import com.kelompok8.frontend.utils.WorldConfig;


public class BeamAttack implements BossAttack {

    private enum Phase {
        AIM,
        FIRE,
        FADE,
        RECOVERY,
        DONE
    }

    private static final float MUZZLE_GAP = 22f;
    private static final float MUZZLE_HEIGHT = 0.62f;

    private static final float BEAM_THICKNESS = 58f;

    private static final float TRACK_CONE = 80f;

    private static final float DASH_LENGTH = 14f;
    private static final float DASH_GAP = 10f;

    private static final float DAMAGE_INTERVAL = 0.5f;

    private static final float PORTAL_SIZE = 100f;
    private static final float PORTAL_OFFSET = 48f;

    private static final String START_EFFECT = "fx_beam_start";
    private static final String LOOP_EFFECT = "fx_beam_loop";
    private static final String END_EFFECT = "fx_beam_end";

    private static final Color DASH_COLOR =
        new Color(0.55f, 0.45f, 0.1f, 1f);

    private final float aimTime;
    private final float startupTime;
    private final float activeTime;
    private final float fadeTime;
    private final float recoveryTime;
    private final float damage;

    private float turnRate = 0f;
    private float trackTime = 0f;

    private Phase phase = Phase.DONE;

    private float timer;
    private float phaseTime;
    private float damageTimer;

    private boolean facingRight;

    private float angle;

    private float originX;
    private float originY;

    private Enemy owner;
    private Player target;


    public BeamAttack(
        float aimTime,
        float startupTime,
        float activeTime,
        float fadeTime,
        float recoveryTime,
        float damage
    ) {

        this.aimTime = aimTime;
        this.startupTime = startupTime;
        this.activeTime = activeTime;
        this.fadeTime = fadeTime;
        this.recoveryTime = recoveryTime;
        this.damage = damage;
    }


    public BeamAttack withTracking(
        float turnRate,
        float trackTime
    ) {

        this.turnRate = turnRate;
        this.trackTime = trackTime;

        return this;
    }


    @Override
    public void start(Enemy owner, Player target) {

        this.owner = owner;
        this.target = target;

        Rectangle o = owner.getBounds();
        Rectangle t = target.getBounds();

        facingRight =
            (t.x + t.width / 2f) >=
                (o.x + o.width / 2f);

        updateOrigin();

        angle = angleToTarget();

        damageTimer = 0f;

        setBossAnimation("idle");

        enter(Phase.AIM, aimTime);
    }


    @Override
    public void update(float dt) {

        if (phase == Phase.DONE) return;

        updateOrigin();

        timer -= dt;
        phaseTime += dt;

        switch (phase) {

            case AIM:

                if (timer <= 0f) {

                    setBossAnimation("beam_start");

                    enter(
                        Phase.FIRE,
                        startupTime + activeTime
                    );
                }

                break;


            case FIRE:

                if (turnRate > 0f && phaseTime < trackTime) {
                    trackTarget(dt);
                    updateOrigin();
                }

                if (
                    phaseTime >= startupTime &&
                        phaseTime - dt < startupTime
                ) {
                    setBossAnimation("beam_loop");
                    AudioManager.getInstance().play(SoundType.BOSS_BEAM);
                }

                if (isHitboxActive()) {

                    damageTimer -= dt;

                    if (damageTimer <= 0f) {

                        checkHit();

                        damageTimer = DAMAGE_INTERVAL;
                    }
                }

                if (timer <= 0f) {

                    setBossAnimation("beam_end");

                    enter(Phase.FADE, fadeTime);
                }

                break;


            case FADE:

                if (timer <= 0f) {

                    setBossAnimation("idle");

                    enter(Phase.RECOVERY, recoveryTime);
                }

                break;


            case RECOVERY:

                if (timer <= 0f) {
                    phase = Phase.DONE;
                }

                break;


            default:
                break;
        }
    }


    private void setBossAnimation(String animation) {

        if (owner instanceof MiniBossA) {
            ((MiniBossA) owner).setAnimation(animation);
        }
    }


    private Boss1Assets getAssets() {

        if (owner instanceof MiniBossA) {
            return ((MiniBossA) owner).getBossAssets();
        }

        return null;
    }


    private void enter(Phase next, float duration) {

        phase = next;

        timer = duration;

        phaseTime = 0f;
    }


    private void updateOrigin() {

        Rectangle o = owner.getBounds();

        originX = facingRight
            ? o.x + o.width + MUZZLE_GAP
            : o.x - MUZZLE_GAP;

        originY = o.y + o.height * MUZZLE_HEIGHT;
    }


    private boolean isHitboxActive() {

        return phase == Phase.FIRE &&
            phaseTime >= startupTime;
    }


    private float angleToTarget() {

        Rectangle t = target.getBounds();

        return (float) Math.toDegrees(
            Math.atan2(
                t.y + t.height / 2f - originY,
                t.x + t.width / 2f - originX
            )
        );
    }


    private void trackTarget(float dt) {

        float forward = facingRight ? 0f : 180f;

        float rel = wrapAngle(angleToTarget() - forward);

        rel = Math.max(
            -TRACK_CONE,
            Math.min(TRACK_CONE, rel)
        );

        float goal = forward + rel;

        float diff = wrapAngle(goal - angle);

        float step = turnRate * dt;

        angle = wrapAngle(
            angle + Math.max(
                -step,
                Math.min(step, diff)
            )
        );
    }


    private static float wrapAngle(float a) {

        return a - 360f *
            (float) Math.floor((a + 180f) / 360f);
    }


    // =====================================================
    // BEAM LENGTH
    // =====================================================

    private float fullLength() {

        float dx = (float) Math.cos(
            Math.toRadians(angle)
        );

        float dy = (float) Math.sin(
            Math.toRadians(angle)
        );

        float t = Float.MAX_VALUE;

        if (dy < -1e-4f) {
            t = Math.min(
                t,
                (originY - WorldConfig.GROUND_Y) / -dy
            );
        }

        if (dy > 1e-4f) {
            t = Math.min(
                t,
                (Gdx.graphics.getHeight() - originY) / dy
            );
        }

        if (dx < -1e-4f) {
            t = Math.min(t, originX / -dx);
        }

        if (dx > 1e-4f) {
            t = Math.min(
                t,
                (Gdx.graphics.getWidth() - originX) / dx
            );
        }

        return Math.max(t, 0f);
    }


    // =====================================================
    // DAMAGE
    // =====================================================

    private void checkHit() {

        if (target == null || !target.isActive()) return;

        float dx = (float) Math.cos(
            Math.toRadians(angle)
        );

        float dy = (float) Math.sin(
            Math.toRadians(angle)
        );

        float beamStartX = originX + dx * PORTAL_OFFSET;
        float beamStartY = originY + dy * PORTAL_OFFSET;

        float beamLength = Math.max(
            0f,
            fullLength() - PORTAL_OFFSET
        );

        float endX = beamStartX + dx * beamLength;
        float endY = beamStartY + dy * beamLength;

        if (
            GeometryUtils.segmentHitsRect(
                beamStartX,
                beamStartY,
                endX,
                endY,
                BEAM_THICKNESS / 2f,
                target.getBounds()
            )
        ) {

            target.takeDamage(damage);
        }
    }


    // =====================================================
    // SPRITEBATCH
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (
            phase == Phase.DONE ||
                phase == Phase.RECOVERY ||
                phase == Phase.AIM
        ) {
            return;
        }

        Boss1Assets assets = getAssets();

        if (assets == null) return;

        if (phase == Phase.FIRE) {

            if (phaseTime < startupTime) {

                drawMuzzleEffect(
                    batch,
                    assets,
                    START_EFFECT,
                    phaseTime
                );

            } else {

                drawBeamEffect(
                    batch,
                    assets,
                    LOOP_EFFECT,
                    phaseTime - startupTime
                );
            }
        }

        if (phase == Phase.FADE) {

            drawBeamEffect(
                batch,
                assets,
                END_EFFECT,
                phaseTime
            );
        }
    }


    // =====================================================
    // DRAW START EFFECT
    // =====================================================

    private void drawMuzzleEffect(
        SpriteBatch batch,
        Boss1Assets assets,
        String animation,
        float time
    ) {

        TextureRegion frame = assets.getFrame(animation, time);

        if (frame == null) return;

        batch.setColor(Color.WHITE);

        float size = PORTAL_SIZE;

        batch.draw(
            frame,
            originX - size / 2f,
            originY - size / 2f,
            size / 2f,
            size / 2f,
            size,
            size,
            1f,
            1f,
            angle
        );
    }


    // =====================================================
    // DRAW BEAM EFFECT
    // =====================================================

    private void drawBeamEffect(
        SpriteBatch batch,
        Boss1Assets assets,
        String animation,
        float time
    ) {

        TextureRegion frame = assets.getFrame(animation, time);

        if (frame == null) return;

        float dx = (float) Math.cos(
            Math.toRadians(angle)
        );

        float dy = (float) Math.sin(
            Math.toRadians(angle)
        );

        float totalLength = fullLength();

        float beamLength = Math.max(
            0f,
            totalLength - PORTAL_OFFSET
        );

        batch.setColor(Color.WHITE);

        // -------------------------------------------------
        // LOOP ANIMATION
        // -------------------------------------------------

        if (animation.equals(LOOP_EFFECT)) {

            // Portal: crop bagian kiri frame.
            TextureRegion portal = new TextureRegion(
                frame,
                0,
                150,
                120,
                210
            );

            // Sinar: crop bagian kanan portal.
            TextureRegion beam = new TextureRegion(
                frame,
                90,
                175,
                210,
                180
            );

            drawBeamBody(
                batch,
                beam,
                beamLength,
                BEAM_THICKNESS,
                dx,
                dy
            );

            drawPortal(
                batch,
                portal,
                PORTAL_SIZE
            );

        }

        // -------------------------------------------------
        // END ANIMATION
        // -------------------------------------------------

        else if (animation.equals(END_EFFECT)) {

            // Portal tetap terlihat selama animasi berakhir.
            TextureRegion portal = new TextureRegion(
                frame,
                0,
                100,
                130,
                310
            );

            TextureRegion beam = new TextureRegion(
                frame,
                80,
                100,
                350,
                310
            );

            float progress = Math.max(
                0f,
                Math.min(
                    1f,
                    1f - time / Math.max(fadeTime, 0.001f)
                )
            );

            float fadeLength = beamLength * progress;

            if (fadeLength > 0f) {

                drawBeamBody(
                    batch,
                    beam,
                    fadeLength,
                    BEAM_THICKNESS,
                    dx,
                    dy
                );
            }

            drawPortal(
                batch,
                portal,
                PORTAL_SIZE
            );
        }
    }


    // =====================================================
    // DRAW BEAM BODY
    // =====================================================

    private void drawBeamBody(
        SpriteBatch batch,
        TextureRegion beam,
        float length,
        float height,
        float dx,
        float dy
    ) {

        float startX = originX + dx * PORTAL_OFFSET;
        float startY = originY + dy * PORTAL_OFFSET;

        batch.draw(
            beam,
            startX,
            startY - height / 2f,
            0f,
            height / 2f,
            length,
            height,
            1f,
            1f,
            angle
        );
    }


    // =====================================================
    // DRAW PORTAL
    // =====================================================

    private void drawPortal(
        SpriteBatch batch,
        TextureRegion portal,
        float size
    ) {

        batch.draw(
            portal,
            originX - size / 2f,
            originY - size / 2f,
            size / 2f,
            size / 2f,
            size,
            size,
            1f,
            1f,
            angle
        );
    }


    // =====================================================
    // SHAPERENDERER TELEGRAPH
    // =====================================================

    @Override
    public void render(ShapeRenderer shape) {

        if (
            phase == Phase.DONE ||
                phase == Phase.RECOVERY ||
                phase == Phase.FADE
        ) {
            return;
        }

        if (isHitboxActive()) return;

        float dx = (float) Math.cos(
            Math.toRadians(angle)
        );

        float dy = (float) Math.sin(
            Math.toRadians(angle)
        );

        drawDashedLine(shape, dx, dy);
    }


    private void drawDashedLine(
        ShapeRenderer shape,
        float dx,
        float dy
    ) {

        shape.setColor(DASH_COLOR);

        float len = fullLength();

        float pos = 0f;

        while (pos < len) {

            float end = Math.min(
                pos + DASH_LENGTH,
                len
            );

            shape.rectLine(
                originX + dx * pos,
                originY + dy * pos,
                originX + dx * end,
                originY + dy * end,
                3f
            );

            pos += DASH_LENGTH + DASH_GAP;
        }
    }


    @Override
    public boolean isFinished() {
        return phase == Phase.DONE;
    }
}
