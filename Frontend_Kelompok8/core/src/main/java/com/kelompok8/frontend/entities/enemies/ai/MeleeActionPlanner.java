package com.kelompok8.frontend.entities.enemies.ai;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.enemies.movements.BossMovement;
import com.kelompok8.frontend.entities.enemies.movements.MeleeMovementPlanner;
import com.kelompok8.frontend.entities.enemies.movements.MovementType;

public class MeleeActionPlanner {
    private static final float NORMAL_PAUSE = 0.85f;
    private static final float CHASE_PAUSE = 0.35f;

    private final MeleeMovementPlanner movementPlanner = new MeleeMovementPlanner();

    public ActionPlan afterAttack(Enemy owner, Player target, AttackType lastAttack) {
        BossMovement movement = movementPlanner.next(owner, target);
        boolean chasing = movement != null && movement.getType() == MovementType.DASH_FORWARD;
        return new ActionPlan(movement, chasing ? CHASE_PAUSE : NORMAL_PAUSE);
    }
}
