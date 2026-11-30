package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.badlogic.gdx.graphics.g2d.Animation;

import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;


// Rodinal Mukhtar Aulya:
// Magic Circle menggunakan form, charge, lalu menembakkan projectile.
public class MagicCircleAttack implements BossAttack {

    private enum Phase {
        FORM,
        CHARGE,
        FIRE,
        RECOVERY,
        DONE
    }

    private static final float MUZZLE_GAP = 22f;

    private static final float MUZZLE_HEIGHT = 0.62f;

    private static final float EFFECT_WIDTH = 140f;

    private static final float EFFECT_HEIGHT = 140f;

    private static final String FORM_ANIMATION = "circle_form";

    private static final String CHARGE_ANIMATION = "circle_charge";


    private final ProjectileManager manager;

    private final ShootingPattern pattern;

    private final float castTime;

    private final float shotInterval;

    private final float recoveryTime;

    private final int shots;


    private Phase phase = Phase.DONE;

    private float timer;

    private float shotTimer;

    private float animationTime;

    private int shotsFired;

    private boolean facingRight;

    private Enemy owner;

    private Player target;

    private Boss1Assets bossAssets;


    public MagicCircleAttack(
        ProjectileManager manager,
        ShootingPattern pattern,
        float castTime,
        int shots,
        float shotInterval,
        float recoveryTime
    ) {

        this.manager = manager;

        this.pattern = pattern;

        this.castTime = Math.max(0.2f, castTime);

        this.shots = Math.max(1, shots);

        this.shotInterval = Math.max(0.01f, shotInterval);

        this.recoveryTime = recoveryTime;
    }


    // =====================================================
    // START
    // =====================================================

    @Override
    public void start(Enemy owner, Player target) {

        this.owner = owner;

        this.target = target;

        if (owner instanceof MiniBossA) {

            MiniBossA boss = (MiniBossA) owner;

            bossAssets = boss.getBossAssets();

            boss.setAnimation("magic_circle");
        }

        shotsFired = 0;

        shotTimer = 0f;

        animationTime = 0f;

        updateFacing();

        phase = Phase.FORM;

        timer = castTime * 0.5f;
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    public void update(float dt) {

        if (phase == Phase.DONE) return;

        if (owner == null || target == null) {

            phase = Phase.DONE;

            return;
        }

        animationTime += dt;

        updateFacing();

        timer -= dt;


        switch (phase) {

            case FORM:

                if (timer <= 0f) {

                    phase = Phase.CHARGE;

                    timer = castTime * 0.5f;

                    animationTime = 0f;
                }

                break;


            case CHARGE:

                if (timer <= 0f) {

                    phase = Phase.FIRE;

                    shotTimer = 0f;

                    animationTime = 0f;
                }

                break;


            case FIRE:

                shotTimer -= dt;

                while (
                    shotTimer <= 0f &&
                        shotsFired < shots
                ) {

                    // Posisi Player dikunci ketika projectile dibuat.
                    pattern.execute(
                        muzzleX(),
                        muzzleY(),
                        manager
                    );

                    shotsFired++;

                    shotTimer += shotInterval;
                }


                if (shotsFired >= shots) {

                    phase = Phase.RECOVERY;

                    timer = recoveryTime;

                    animationTime = 0f;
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


    // =====================================================
    // POSITION
    // =====================================================

    private void updateFacing() {

        Rectangle o = owner.getBounds();

        Rectangle t = target.getBounds();

        facingRight =
            (t.x + t.width / 2f) >=
                (o.x + o.width / 2f);
    }


    private float muzzleX() {

        Rectangle o = owner.getBounds();

        return facingRight
            ? o.x + o.width + MUZZLE_GAP
            : o.x - MUZZLE_GAP;
    }


    private float muzzleY() {

        Rectangle o = owner.getBounds();

        return o.y + o.height * MUZZLE_HEIGHT;
    }


    // =====================================================
    // SPRITEBATCH
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (
            phase != Phase.FORM &&
                phase != Phase.CHARGE
        ) {
            return;
        }

        if (bossAssets == null) return;


        String animationName =
            phase == Phase.FORM
                ? FORM_ANIMATION
                : CHARGE_ANIMATION;


        Animation<TextureRegion> animation =
            bossAssets.getAnimation(animationName);

        if (animation == null) return;


        TextureRegion frame =
            animation.getKeyFrame(animationTime);


        if (frame == null) return;


        float drawX =
            muzzleX() - EFFECT_WIDTH / 2f;

        float drawY =
            muzzleY() - EFFECT_HEIGHT / 2f;


        // Rodinal Mukhtar Aulya:
        // Efek pembentukan dan pengumpulan energi sihir.
        batch.setColor(Color.WHITE);

        batch.draw(
            frame,
            drawX,
            drawY,
            EFFECT_WIDTH,
            EFFECT_HEIGHT
        );
    }


    // =====================================================
    // SHAPERENDERER
    // =====================================================

    @Override
    public void render(ShapeRenderer shape) {

        // Magic Circle menggunakan SpriteBatch.
    }


    @Override
    public boolean isFinished() {
        return phase == Phase.DONE;
    }
}
