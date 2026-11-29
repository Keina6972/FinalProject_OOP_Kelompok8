package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.ai.ActionPlan;
import com.kelompok8.frontend.entities.enemies.ai.AttackSelector;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.entities.enemies.ai.MeleeActionPlanner;
import com.kelompok8.frontend.entities.enemies.attacks.BossAttack;
import com.kelompok8.frontend.entities.enemies.attacks.SlamAttack;
import com.kelompok8.frontend.entities.enemies.attacks.SlashAttack;
import com.kelompok8.frontend.entities.enemies.movements.MovementMath;
import com.kelompok8.frontend.entities.enemies.movements.MovementType;
import com.kelompok8.frontend.entities.enemies.states.AttackState;
import com.kelompok8.frontend.entities.enemies.states.IdleState;
import com.kelompok8.frontend.entities.enemies.states.MoveState;

public class MiniBossB extends StateEnemy {
    private static final float FIRST_PAUSE = 0.9f;
    private static final float COOLDOWN = 2.0f;

    private final AttackSelector selector = new AttackSelector();
    private final MeleeActionPlanner planner = new MeleeActionPlanner();

    private AttackType currentAttack;
    private AttackType lastAttack;
    private MovementType lastMovement;

    public MiniBossB(String name, float x, float y, Player target) {
        super(name, x, y, 60, 120, 500f, new Color(0.75f, 0.1f, 0.25f, 1f), target);

        addAttack(AttackType.SLASH, new SlashAttack(0.45f, 0.30f, 0.40f, 125f, 115f, 20f));
        addAttack(AttackType.SLAM, new SlamAttack(0.45f, 120f, 1050f, 720f, 50f, 0.55f, 25f));

        changeState(new IdleState(FIRST_PAUSE));
    }

    @Override
    public final void startIdle() {
        selector.startCooldown(currentAttack);
        lastAttack = currentAttack;

        ActionPlan plan = planner.afterAttack(this, target, lastAttack);
        lastMovement = plan.movement == null ? null : plan.movement.getType();

        if (plan.movement == null) changeState(new IdleState(plan.pause));
        else changeState(new MoveState(plan.movement, plan.pause));
    }

    @Override
    public void startNextAttack() {
        // Jika player berada di bawah boss, menghantam ke bawah
        if (isPlayerBelow() && selector.isReady(AttackType.SLAM)) {
            currentAttack = AttackType.SLAM;
        } else {
            float gap = MovementMath.gap(this, target);
            currentAttack = selector.choose(gap, lastAttack, lastMovement);
        }
        changeState(new AttackState(selector.get(currentAttack)));
    }

    private boolean isPlayerBelow() {
        boolean verticallyBelow = getY() > target.getY() + target.getHeight() * 0.5f;
        boolean horizontallyClose = Math.abs(getCenterX() - target.getCenterX()) <= 110f;
        return verticallyBelow && horizontallyClose;
    }

    public final void addAttack(AttackType type, BossAttack attack) {
        selector.register(type, attack, COOLDOWN);
    }

    @Override
    protected void updateBehavior() {
        selector.update(Gdx.graphics.getDeltaTime());
        super.updateBehavior();
    }
}
