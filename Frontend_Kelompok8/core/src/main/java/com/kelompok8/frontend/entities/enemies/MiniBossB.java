package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.Assets.GameAssetManager;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.ai.ActionPlan;
import com.kelompok8.frontend.entities.enemies.ai.AttackSelector;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.entities.enemies.ai.MeleeActionPlanner;
import com.kelompok8.frontend.entities.enemies.attacks.*;
import com.kelompok8.frontend.entities.enemies.movements.BossMovement;
import com.kelompok8.frontend.entities.enemies.movements.MeleeMovementPlanner;
import com.kelompok8.frontend.entities.enemies.movements.MovementMath;
import com.kelompok8.frontend.entities.enemies.movements.MovementType;
import com.kelompok8.frontend.entities.enemies.states.AttackState;
import com.kelompok8.frontend.entities.enemies.states.IdleState;
import com.kelompok8.frontend.entities.enemies.states.MoveState;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.EnumMap;
import java.util.Map;

public class MiniBossB extends StateEnemy {
    private static final float FIRST_PAUSE = 0.8f;
    private static final float COOLDOWN = 1.0f;
    private static final float DESPERATION_HP_RATIO = 0.20f;

    private static final float DRAW_HEIGHT = 165f;
    private static final float DRAW_WIDTH = DRAW_HEIGHT * (266f / 175f);

    private static final float DEATH_DRAW_HEIGHT = 110f;
    private static final float DEATH_DRAW_WIDTH = DEATH_DRAW_HEIGHT * (266f / 175f);

    private final Map<AttackType, BossAttack> attacks = new EnumMap<>(AttackType.class);
    private final AttackSelector selector = new AttackSelector();
    private final MeleeActionPlanner planner = new MeleeActionPlanner();

    private AttackType currentAttack;
    private AttackType lastAttack;
    private MovementType lastMovement;
    private BossMovement currentMovement;
    private boolean desperationTriggered = false;

    private Boss2Assets assets;
    private float animTimer = 0f;
    private String currentAnimKey = "idle";
    private boolean inAttack = false;
    private boolean inMovement = false;

    private enum DeathPhase {
        NONE,
        FALLING_TO_GROUND,
        PLAYING_ANIMATION
    }

    private static final float DEATH_FALL_GRAVITY = -1400f;

    private DeathPhase deathPhase = DeathPhase.NONE;
    private float deathVy = 0f;

    public MiniBossB(String name, float x, float y, Player target) {
        super(name, x, y, 60, 120, 2000f, new Color(0.75f, 0.1f, 0.25f, 1f), target);

        addAttack(AttackType.SLASH, new SlashAttack(0.45f, 0.30f, 0.40f, 125f, 115f, 20f));
        addAttack(AttackType.SLAM, new SlamAttack(0.45f, 120f, 1050f, 720f, 50f, 0.55f, 25f));
        addAttack(AttackType.OMNI_BARRAGE, new OmniSlashBarrageAttack());
        addAttack(AttackType.BOUNCING_BALL, new BouncingBallAttack());

        setAssets(GameAssetManager.getInstance().getBoss2Assets());

        changeState(new IdleState(FIRST_PAUSE));
    }

    @Override
    protected boolean deferDeactivationOnDefeat() {
        return true;
    }

    @Override
    protected void onDefeated() {
        inAttack = false;
        inMovement = false;
        currentAttack = null;
        currentMovement = null;

        if (y > WorldConfig.GROUND_Y + 0.5f) {
            deathPhase = DeathPhase.FALLING_TO_GROUND;
            deathVy = 0f;
            currentAnimKey = "idle";
            animTimer = 0f;
        } else {
            y = WorldConfig.GROUND_Y;
            startDeathAnimation();
        }
    }

    private void startDeathAnimation() {
        deathPhase = DeathPhase.PLAYING_ANIMATION;
        currentAnimKey = "death";
        animTimer = 0f;
    }

    @Override
    public boolean takeDamage(float damage) {
        if (!active || deathPhase != DeathPhase.NONE || isOffArena()) return false;

        boolean defeated = super.takeDamage(damage);

        if (!defeated && !desperationTriggered && getHpRatio() <= DESPERATION_HP_RATIO) {
            desperationTriggered = true;
            executeAttack(AttackType.OMNI_BARRAGE);
        }

        return defeated;
    }

    @Override
    public final void startIdle() {
        inAttack = false;

        if (currentAttack != null) {
            selector.startCooldown(currentAttack);
            lastAttack = currentAttack;
        }

        if (currentAttack == AttackType.OMNI_BARRAGE) {
            executeAttack(AttackType.BOUNCING_BALL);
            return;
        }

        ActionPlan plan = planner.afterAttack(this, target, lastAttack);
        currentMovement = plan.movement;
        lastMovement = plan.movement == null ? null : plan.movement.getType();
        inMovement = (plan.movement != null);

        if (plan.movement == null) changeState(new IdleState(plan.pause));
        else changeState(new MoveState(plan.movement, plan.pause));
    }

    @Override
    public void startNextAttack() {
        inAttack = false;

        if (getY() > WorldConfig.GROUND_Y + 5f) {
            executeAttack(AttackType.SLAM);
            return;
        }

        float gap = MovementMath.gap(this, target);
        if (gap <= MeleeMovementPlanner.SLASH_RANGE) {
            executeAttack(AttackType.SLASH);
            return;
        }

        currentMovement = planner.createDashAbove();
        lastMovement = MovementType.DASH_ABOVE;
        inMovement = true;
        changeState(new MoveState(currentMovement, 0.20f));
    }

    @Override
    public void executeAttack(AttackType type) {
        currentAttack = type;
        inAttack = true;
        inMovement = false;
        currentMovement = null;
        changeState(new AttackState(selector.get(currentAttack)));
    }

    public final void addAttack(AttackType type, BossAttack attack) {
        attacks.put(type, attack);
        selector.register(type, attack, COOLDOWN);
    }

    @Override
    protected void updateBehavior() {
        float dt = Gdx.graphics.getDeltaTime();

        if (deathPhase != DeathPhase.NONE) {
            updateDeathSequence(dt);
            return;
        }

        selector.update(dt);
        super.updateBehavior();
        updateAnimation(dt);
    }

    private void updateDeathSequence(float dt) {
        if (deathPhase == DeathPhase.FALLING_TO_GROUND) {
            animTimer += dt;
            deathVy += DEATH_FALL_GRAVITY * dt;
            y += deathVy * dt;

            if (y <= WorldConfig.GROUND_Y) {
                y = WorldConfig.GROUND_Y;
                deathVy = 0f;
                startDeathAnimation();
            }
            return;
        }

        if (deathPhase == DeathPhase.PLAYING_ANIMATION) {
            animTimer += dt;
            if (assets == null || assets.isAnimationFinished("death", animTimer)) {
                deathPhase = DeathPhase.NONE;
                active = false;
            }
        }
    }

    private void updateAnimation(float dt) {
        if (inAttack && currentAttack != null) {
            BossAttack atk = attacks.get(currentAttack);
            if (atk != null && !atk.isFinished() && atk.getAnimationKey() != null) {
                currentAnimKey = atk.getAnimationKey();
                animTimer = atk.getAnimationTime();
                return;
            }
        }

        if (inMovement && currentMovement != null && !currentMovement.isFinished()
            && currentMovement.getAnimationKey() != null) {
            currentAnimKey = currentMovement.getAnimationKey();
            animTimer = currentMovement.getAnimationTime();
            return;
        }

        String nextKey = resolveNonAttackKey();
        if (!nextKey.equals(currentAnimKey)) {
            currentAnimKey = nextKey;
            animTimer = 0f;
        } else {
            animTimer += dt;
        }
    }

    private String resolveNonAttackKey() {
        if (inMovement && lastMovement != null) {
            if (lastMovement == MovementType.DASH_ABOVE) {
                return "dash_above";
            }
            return "walk";
        }
        return "idle";
    }

    @Override
    public void setAnimation(String animation) {
        if (animation == null || animation.isEmpty()) {
            return;
        }
        if ("idle".equals(animation)) {
            inAttack = false;
            inMovement = false;
            currentMovement = null;
        }
        if (!animation.equals(currentAnimKey)) {
            currentAnimKey = animation;
            animTimer = 0f;
        }
    }

    public void setAssets(Boss2Assets assets) {
        this.assets = assets;
        for (BossAttack attack : attacks.values()) {
            attack.setAssets(assets);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!active || assets == null) return;

        TextureRegion frame = assets.getFrame(currentAnimKey, animTimer);
        if (frame != null) {
            boolean facingRight = target == null || target.getCenterX() >= getCenterX();
            if (inAttack && currentAttack == AttackType.SLASH) {
                BossAttack atk = attacks.get(AttackType.SLASH);
                if (atk instanceof SlashAttack) {
                    facingRight = ((SlashAttack) atk).isFacingRight();
                }
            }

            boolean isDeathAnim = "death".equals(currentAnimKey);
            float targetHeight = isDeathAnim ? DEATH_DRAW_HEIGHT : DRAW_HEIGHT;
            float targetWidth = isDeathAnim ? DEATH_DRAW_WIDTH : DRAW_WIDTH;

            float drawX = facingRight
                ? getCenterX() - targetWidth / 2f
                : getCenterX() + targetWidth / 2f;
            float drawW = facingRight ? targetWidth : -targetWidth;
            float drawY = getY() - 6f;

            int srcFunc = batch.getBlendSrcFunc();
            int dstFunc = batch.getBlendDstFunc();

            if (isDeathAnim) {
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            }

            batch.draw(frame, drawX, drawY, drawW, targetHeight);

            if (isDeathAnim) {
                batch.setBlendFunction(srcFunc, dstFunc);
            }
        }

        if (inAttack && currentAttack != null) {
            BossAttack atk = attacks.get(currentAttack);
            if (atk != null && !atk.isFinished()) {
                atk.render(batch);
            }
        }
    }

    @Override
    public void render(ShapeRenderer shape) {
        if (!active || deathPhase != DeathPhase.NONE) return;

        boolean spriteDrawn = assets != null && assets.getFrame(currentAnimKey, animTimer) != null;

        if (spriteDrawn) {
            float barY = y + height + 8f;
            shape.setColor(Color.DARK_GRAY);
            shape.rect(x, barY, width, 6f);
            shape.setColor(Color.RED);
            shape.rect(x, barY, width * getHpRatio(), 6f);

            if (state != null) {
                state.render(this, shape);
            }
        } else {
            super.render(shape);
        }
    }
}
