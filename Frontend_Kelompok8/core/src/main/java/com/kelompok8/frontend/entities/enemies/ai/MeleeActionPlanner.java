package com.kelompok8.frontend.entities.enemies.ai;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.movements.BossMovement;
import com.kelompok8.frontend.entities.enemies.movements.MeleeMovementPlanner;
import com.kelompok8.frontend.entities.enemies.movements.MovementType;

public class MeleeActionPlanner {
    private static final float NORMAL_PAUSE = 0.70f;
    private static final float DASH_PAUSE = 0.20f;

    private final MeleeMovementPlanner movementPlanner = new MeleeMovementPlanner();

    public ActionPlan afterAttack(Enemy owner, Player target, AttackType lastAttack) {
        BossMovement movement = movementPlanner.next(owner, target);
        boolean dashed = movement != null && movement.getType() == MovementType.DASH_ABOVE;
        return new ActionPlan(movement, dashed ? DASH_PAUSE : NORMAL_PAUSE);
    }

    public BossMovement createDashAbove() {
        return movementPlanner.dashAbove();
    }
}
