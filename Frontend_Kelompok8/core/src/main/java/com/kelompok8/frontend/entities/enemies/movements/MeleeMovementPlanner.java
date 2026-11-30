package com.kelompok8.frontend.entities.enemies.movements;

import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;

public class MeleeMovementPlanner {
    public static final float SLASH_RANGE = 120f;
    private static final float MIN_GAP = 45f;

    private static final float WALK_SPEED = 140f;
    private static final float WALK_TIME_MIN = 0.5f;
    private static final float WALK_TIME_MAX = 0.85f;

    public BossMovement next(Enemy owner, Player target) {
        float gap = MovementMath.gap(owner, target);
        float roll = MathUtils.random(0f, 1f);

        if (gap > SLASH_RANGE) {
            return roll < 0.70f ? dashAbove() : walk(true);
        }

        if (roll < 0.50f) return null;
        if (roll < 0.85f) return dashAbove();
        return walk(true);
    }

    public BossMovement dashAbove() {
        return new DashAboveMovement(0.15f, 0.18f, 0.18f);
    }

    private BossMovement walk(boolean toward) {
        return new WalkMovement(toward, MathUtils.random(WALK_TIME_MIN, WALK_TIME_MAX), WALK_SPEED, MIN_GAP);
    }
}
