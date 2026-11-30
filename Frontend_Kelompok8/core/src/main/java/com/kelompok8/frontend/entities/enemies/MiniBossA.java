package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.Assets.GameAssetManager;

import com.kelompok8.frontend.entities.enemies.ai.ActionPlan;
import com.kelompok8.frontend.entities.enemies.ai.ActionPlanner;
import com.kelompok8.frontend.entities.enemies.ai.AttackSelector;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;

import com.kelompok8.frontend.entities.enemies.attacks.*;

import com.kelompok8.frontend.entities.enemies.movements.MovementMath;
import com.kelompok8.frontend.entities.enemies.movements.MovementType;

import com.kelompok8.frontend.entities.enemies.projectiles.LinearMovement;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;

import com.kelompok8.frontend.entities.enemies.states.AttackState;
import com.kelompok8.frontend.entities.enemies.states.EnemyState;
import com.kelompok8.frontend.entities.enemies.states.IdleState;
import com.kelompok8.frontend.entities.enemies.states.MoveState;

// Rizki: MiniBoss A (Boss Api Phase 2).
// Behavior menggunakan State Pattern.
// Serangan menggunakan Strategy Pattern.

public class MiniBossA extends Enemy {

    private static final float FIRST_PAUSE = 1.2f;
    private static final float COOLDOWN = 10f;

    private static final float DAMAGE_FLASH_DURATION = 0.35f;
    private static final float DAMAGE_FLASH_INTERVAL = 0.07f;

    private static final float SPRITE_WIDTH = 180f;
    private static final float SPRITE_HEIGHT = 180f;

    private String currentAnimation = "idle";
    private float animationTime = 0f;

    private float damageFlashTimer = 0f;

    private final Boss1Assets bossAssets;
    private final Player target;

    private final AttackSelector selector = new AttackSelector();
    private final ActionPlanner planner = new ActionPlanner();

    private EnemyState state;

    private boolean facingRight;

    private AttackType currentAttack;
    private AttackType lastAttack;
    private MovementType lastMovement;

    private boolean dying = false;


    // =====================================================
    // ANIMATION
    // =====================================================

    public void setAnimation(String animation) {

        if (animation == null || animation.isEmpty()) {
            return;
        }

        if (!animation.equals(currentAnimation)) {
            currentAnimation = animation;
            animationTime = 0f;
        }
    }


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public MiniBossA(
        String name,
        float x,
        float y,
        Player target,
        ProjectileManager projectiles
    ) {

        super(name, x, y, 60, 130, 600f, Color.ORANGE);

        this.target = target;

        this.bossAssets =
            GameAssetManager.getInstance().getBoss1Assets();


        // BEAM
        addAttack(
            AttackType.BEAM,
            new BeamAttack(
                1.0f,
                0.5f,
                1.0f,
                0.5f,
                0.8f,
                25f
            ).withTracking(60f, 0.6f)
        );


        // FIRE ORB
        addAttack(
            AttackType.FIRE_ORB,
            new FireOrbAttack(
                projectiles,
                new LinearMovement(),
                15,
                30f,
                0.8f,
                0.03f,
                0.5f,
                450f,
                12f
            )
        );


        // MAGIC CIRCLE
        addAttack(
            AttackType.MAGIC_CIRCLE,
            new MagicCircleAttack(
                projectiles,
                new MagicCircleShot(
                    target,
                    360f,
                    15f,
                    new LinearMovement()
                ),
                1.2f,
                5,
                0.5f,
                0.7f
            )
        );


        // PILLAR
        addAttack(
            AttackType.PILLAR,
            new PillarAttack(
                2,
                0.8f,
                0.35f,
                25f
            )
        );


        changeState(new IdleState(FIRST_PAUSE));
    }


    // =====================================================
    // STATE MANAGEMENT
    // =====================================================

    public final void changeState(EnemyState next) {

        if (dying || next == null) {
            return;
        }

        state = next;
        state.enter(this);
    }


    // =====================================================
    // DEATH MANAGEMENT
    // =====================================================

    @Override
    protected boolean deferDeactivationOnDefeat() {
        return true;
    }


    @Override
    protected void onDefeated() {

        dying = true;

        damageFlashTimer = 0f;

        setAnimation("death");
    }


    // =====================================================
    // DAMAGE
    // =====================================================

    @Override
    public boolean takeDamage(float damage) {

        if (!active || dying || hp <= 0f || damage <= 0f) {
            return false;
        }

        boolean defeated = super.takeDamage(damage);

        if (defeated) {
            return true;
        }

        // Efek kedap-kedip tanpa menghentikan state atau serangan.
        damageFlashTimer = DAMAGE_FLASH_DURATION;

        return false;
    }


    // =====================================================
    // IDLE
    // =====================================================

    public final void startIdle() {

        if (dying || !active) {
            return;
        }

        selector.startCooldown(currentAttack);

        lastAttack = currentAttack;

        ActionPlan plan = planner.afterAttack(
            this,
            target,
            lastAttack
        );

        lastMovement = plan.movement == null
            ? null
            : plan.movement.getType();

        if (plan.movement == null) {

            changeState(new IdleState(plan.pause));

        } else {

            changeState(
                new MoveState(plan.movement, plan.pause)
            );
        }
    }


    // =====================================================
    // NEXT ATTACK
    // =====================================================

    public void startNextAttack() {

        if (dying || !active) {
            return;
        }

        float gap = MovementMath.gap(this, target);

        currentAttack = selector.choose(
            gap,
            lastAttack,
            lastMovement
        );

        switch (currentAttack) {

            case BEAM:
                setAnimation("idle");
                break;

            case FIRE_ORB:
                setAnimation("fire_orb");
                break;

            case MAGIC_CIRCLE:
                setAnimation("magic_circle");
                break;

            case PILLAR:
                setAnimation("flame_pillars");
                break;

            default:
                setAnimation("idle");
                break;
        }

        BossAttack selectedAttack = selector.get(currentAttack);

        if (selectedAttack == null) {
            startIdle();
            return;
        }

        changeState(new AttackState(selectedAttack));
    }


    // =====================================================
    // ATTACK REGISTRATION
    // =====================================================

    public final void addAttack(
        AttackType type,
        BossAttack attack
    ) {

        selector.register(type, attack, COOLDOWN);
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @Override
    protected void updateBehavior() {

        float dt = Gdx.graphics.getDeltaTime();

        animationTime += dt;


        // Update damage blink timer.
        if (damageFlashTimer > 0f) {

            damageFlashTimer -= dt;

            if (damageFlashTimer < 0f) {
                damageFlashTimer = 0f;
            }
        }


        // Death animation.
        if (dying) {

            if (
                bossAssets == null ||
                bossAssets.isAnimationFinished(
                    "death",
                    animationTime
                )
            ) {
                active = false;
            }

            return;
        }


        // Boss tetap dapat menyerang walaupun terkena damage.
        selector.update(dt);

        if (target != null && target.isActive()) {

            facingRight =
                target.getCenterX() >= getCenterX();
        }

        if (state != null) {
            state.update(this, dt);
        }
    }


    // =====================================================
    // SHAPE RENDERER
    // =====================================================

    @Override
    public void render(ShapeRenderer shape) {

        if (!active) {
            return;
        }

        if (!dying) {

            float barY = y + height + 8f;

            shape.setColor(Color.DARK_GRAY);
            shape.rect(x, barY, width, 6f);

            shape.setColor(Color.RED);

            shape.rect(
                x,
                barY,
                width * getHpRatio(),
                6f
            );
        }

        if (!dying && state != null) {
            state.render(this, shape);
        }
    }


    // =====================================================
    // SPRITE BATCH
    // =====================================================

    @Override
    public void render(SpriteBatch batch) {

        if (!active || bossAssets == null) {
            return;
        }

        TextureRegion frame = bossAssets.getFrame(
            currentAnimation,
            animationTime
        );

        if (frame != null) {

            TextureRegion drawFrame = new TextureRegion(frame);

            if (!facingRight) {
                drawFrame.flip(true, false);
            }

            float spriteX =
                getCenterX() - SPRITE_WIDTH / 2f;

            float spriteY =
                y - (72f / 512f * SPRITE_HEIGHT);


            // Kedap-kedip menggunakan alpha.
            boolean flash =
                damageFlashTimer > 0f &&
                ((int)(damageFlashTimer / DAMAGE_FLASH_INTERVAL) % 2 == 0);

            float alpha = flash ? 0.35f : 1f;

            batch.setColor(1f, 1f, 1f, alpha);

            batch.draw(
                drawFrame,
                spriteX,
                spriteY,
                SPRITE_WIDTH,
                SPRITE_HEIGHT
            );

            batch.setColor(Color.WHITE);
        }


        // Efek serangan tetap dirender selama boss masih hidup.
        if (!dying && state != null) {
            state.render(this, batch);
        }
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public Player getTarget() {
        return target;
    }


    public boolean isFacingRight() {
        return facingRight;
    }


    public boolean isDying() {
        return dying;
    }


    public Boss1Assets getBossAssets() {
        return bossAssets;
    }
}
