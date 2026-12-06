package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.kelompok8.frontend.audio.AudioManager;
import com.kelompok8.frontend.audio.SoundType;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.attacks.BossAttack;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileMovement;

// Rodinal Mukhtar Aulya:
// Fire Orb Attack menggunakan animasi fire_orb_form,
// fire_orb_fly, dan fire_orb_impact dari Boss1Assets.

public class FireOrbAttack implements BossAttack {

    private enum Phase {
        CAST,
        FIRE,
        RECOVERY,
        DONE
    }

    private static final float MUZZLE_GAP = 22f;
    private static final float MUZZLE_HEIGHT = 0.62f;

    private final ProjectileManager manager;
    private final ProjectileMovement movement;

    private final int shotCount;
    private final float maxOffset;

    private final float castTime;
    private final float shotInterval;
    private final float recoveryTime;

    private final float speed;
    private final float damage;

    private Phase phase = Phase.DONE;

    private float timer;
    private float shotTimer;

    private int shotIndex;

    private float lockedAngle;

    private boolean facingRight;

    private Enemy owner;
    private Player target;


    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public FireOrbAttack(
        ProjectileManager manager,
        ProjectileMovement movement,
        int shotCount,
        float maxOffset,
        float castTime,
        float shotInterval,
        float recoveryTime,
        float speed,
        float damage
    ) {

        this.manager = manager;
        this.movement = movement;

        this.shotCount = Math.max(1, shotCount);
        this.maxOffset = Math.abs(maxOffset);

        this.castTime = Math.max(0f, castTime);
        this.shotInterval = Math.max(0.01f, shotInterval);
        this.recoveryTime = Math.max(0f, recoveryTime);

        this.speed = speed;
        this.damage = damage;
    }


    // ==================================================
    // START ATTACK
    // ==================================================

    @Override
    public void start(Enemy owner, Player target) {

        this.owner = owner;
        this.target = target;

        phase = Phase.CAST;

        timer = castTime;
        shotTimer = 0f;

        shotIndex = 0;

        updateFacing();
    }


    // ==================================================
    // UPDATE
    // ==================================================

    @Override
    public void update(float dt) {

        if (phase == Phase.DONE) return;

        switch (phase) {

            // ==========================================
            // CAST
            // ==========================================

            case CAST:

                updateFacing();

                timer -= dt;

                if (timer <= 0f) {

                    phase = Phase.FIRE;

                    shotTimer = 0f;
                }

                break;


            // ==========================================
            // FIRE
            // ==========================================

            case FIRE:

                shotTimer -= dt;

                while (
                    shotTimer <= 0f &&
                        shotIndex < shotCount
                ) {

                    if (shotIndex == 0) {

                        updateFacing();

                        lockedAngle = angleToTarget();
                    }

                    float randomOffset =
                        MathUtils.random(
                            -maxOffset,
                            maxOffset
                        );

                    fireShot(randomOffset);

                    shotIndex++;

                    shotTimer += shotInterval;
                }

                if (shotIndex >= shotCount) {

                    phase = Phase.RECOVERY;

                    timer = recoveryTime;
                }

                break;


            // ==========================================
            // RECOVERY
            // ==========================================

            case RECOVERY:

                timer -= dt;

                if (timer <= 0f) {

                    phase = Phase.DONE;
                }

                break;


            default:
                break;
        }
    }


    // ==================================================
    // FIRE PROJECTILE
    // ==================================================

    private void fireShot(float offset) {

        // Offset positif selalu ke atas.
        // Jika boss menghadap kiri, arah spread dibalik.

        float angle =
            lockedAngle +
                (facingRight ? offset : -offset);

        float rad = (float) Math.toRadians(angle);

        float vx = (float) Math.cos(rad) * speed;
        float vy = (float) Math.sin(rad) * speed;

        // Rodinal Mukhtar Aulya:
        // Spawn projectile menggunakan FireOrb.
        // Animasi form, fly, dan impact diatur oleh FireOrb.

        manager.spawnFireOrb(
            muzzleX(),
            muzzleY(),
            vx,
            vy,
            damage,
            movement
        );
        AudioManager.getInstance().play(SoundType.BOSS_FIRE_ORB, 1.0f, 0.05f);
    }


    // ==================================================
    // TARGET ANGLE
    // ==================================================

    private float angleToTarget() {

        return (float) Math.toDegrees(
            Math.atan2(
                target.getCenterY() - muzzleY(),
                target.getCenterX() - muzzleX()
            )
        );
    }


    // ==================================================
    // FACING
    // ==================================================

    private void updateFacing() {

        if (owner == null || target == null) return;

        Rectangle ownerBounds = owner.getBounds();
        Rectangle targetBounds = target.getBounds();

        facingRight =
            targetBounds.x + targetBounds.width / 2f >=
                ownerBounds.x + ownerBounds.width / 2f;
    }


    // ==================================================
    // MUZZLE POSITION
    // ==================================================

    private float muzzleX() {

        Rectangle bounds = owner.getBounds();

        return facingRight
            ? bounds.x + bounds.width + MUZZLE_GAP
            : bounds.x - MUZZLE_GAP;
    }


    private float muzzleY() {

        Rectangle bounds = owner.getBounds();

        return bounds.y + bounds.height * MUZZLE_HEIGHT;
    }


    // ==================================================
    // RENDER
    // ==================================================

    @Override
    public void render(ShapeRenderer shape) {

        // Rodinal Mukhtar Aulya:
        // Visual projectile sekarang menggunakan SpriteBatch.
        // Tidak lagi menggambar lingkaran placeholder.
    }


    @Override
    public void render(SpriteBatch batch) {
        // Fire Orb dirender oleh ProjectileManager.
    }


    // ==================================================
    // FINISHED
    // ==================================================

    @Override
    public boolean isFinished() {

        return phase == Phase.DONE;
    }
}
