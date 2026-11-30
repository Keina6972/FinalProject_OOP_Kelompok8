package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.ai.ActionPlan;
import com.kelompok8.frontend.entities.enemies.ai.AttackSelector;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.entities.enemies.ai.MeleeActionPlanner;
import com.kelompok8.frontend.entities.enemies.attacks.BossAttack;
import com.kelompok8.frontend.entities.enemies.attacks.OmniSlashBarrageAttack;
import com.kelompok8.frontend.entities.enemies.attacks.SlamAttack;
import com.kelompok8.frontend.entities.enemies.attacks.SlashAttack;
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

    private final Map<AttackType, BossAttack> attacks = new EnumMap<>(AttackType.class);
    private final AttackSelector selector = new AttackSelector();
    private final MeleeActionPlanner planner = new MeleeActionPlanner();

    private AttackType currentAttack;
    private AttackType lastAttack;
    private MovementType lastMovement;
    private boolean desperationTriggered = false;

    public MiniBossB(String name, float x, float y, Player target) {
        super(name, x, y, 60, 120, 500f, new Color(0.75f, 0.1f, 0.25f, 1f), target);

        addAttack(AttackType.SLASH, new SlashAttack(0.45f, 0.30f, 0.40f, 125f, 115f, 20f));
        addAttack(AttackType.SLAM, new SlamAttack(0.45f, 120f, 1050f, 720f, 50f, 0.55f, 25f));
        addAttack(AttackType.OMNI_BARRAGE, new OmniSlashBarrageAttack());

        changeState(new IdleState(FIRST_PAUSE));
    }

    @Override
    public boolean takeDamage(float damage) {
        if (!active || isOffArena()) return false;

        boolean defeated = super.takeDamage(damage);

        if (!defeated && !desperationTriggered && getHpRatio() <= DESPERATION_HP_RATIO) {
            desperationTriggered = true;
            executeAttack(AttackType.OMNI_BARRAGE);
        }

        return defeated;
    }

    @Override
    public final void startIdle() {
        if (currentAttack != null) {
            selector.startCooldown(currentAttack);
            lastAttack = currentAttack;
        }

        ActionPlan plan = planner.afterAttack(this, target, lastAttack);
        lastMovement = plan.movement == null ? null : plan.movement.getType();

        if (plan.movement == null) changeState(new IdleState(plan.pause));
        else changeState(new MoveState(plan.movement, plan.pause));
    }

    @Override
    public void startNextAttack() {
        // Pengaman anti-stuck: jika boss berada di udara, wajib langsung slam ke bawah
        if (getY() > WorldConfig.GROUND_Y + 5f) {
            executeAttack(AttackType.SLAM);
            return;
        }

        // Jika di tanah dan player berada dalam jangkauan melee, tebas ke depan
        float gap = MovementMath.gap(this, target);
        if (gap <= MeleeMovementPlanner.SLASH_RANGE) {
            executeAttack(AttackType.SLASH);
            return;
        }

        // Jika player masih jauh di tanah, langsung dash ke atas player
        lastMovement = MovementType.DASH_ABOVE;
        changeState(new MoveState(planner.createDashAbove(), 0.20f));
    }

    @Override
    public void executeAttack(AttackType type) {
        currentAttack = type;
        changeState(new AttackState(selector.get(currentAttack)));
    }

    public final void addAttack(AttackType type, BossAttack attack) {
        attacks.put(type, attack);
        selector.register(type, attack, COOLDOWN);
    }

    @Override
    protected void updateBehavior() {
        selector.update(Gdx.graphics.getDeltaTime());
        super.updateBehavior();
    }
}
