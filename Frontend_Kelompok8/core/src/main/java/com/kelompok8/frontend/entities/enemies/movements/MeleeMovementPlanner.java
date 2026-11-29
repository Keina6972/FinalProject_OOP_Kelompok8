package com.kelompok8.frontend.entities.enemies.movements;

import com.badlogic.gdx.math.MathUtils;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;

public class MeleeMovementPlanner {
    public static final float FAR_GAP = 220f;
    public static final float SLASH_RANGE = 110f;
    private static final float MIN_GAP = 40f;
    private static final float MIN_ROOM_BACK = 60f;

    private static final float WALK_SPEED = 135f;
    private static final float WALK_TIME_MIN = 0.5f;
    private static final float WALK_TIME_MAX = 0.9f;

    private static final float DASH_FORWARD_DISTANCE = 170f;
    private static final float DASH_BACKWARD_DISTANCE = 110f;
    private static final float DASH_WINDUP = 0.18f;
    private static final float DASH_TIME = 0.20f;
    private static final float DASH_RECOVERY = 0.15f;

    public BossMovement next(Enemy owner, Player target) {
        float gap = MovementMath.gap(owner, target);
        float awayDir = -MovementMath.dirToTarget(owner, target);
        boolean roomBack = MovementMath.room(owner, awayDir) >= MIN_ROOM_BACK;
        float roll = MathUtils.random(0f, 1f);

        if (gap > FAR_GAP) {
            return roll < 0.65f ? dash(DashMovement.Direction.FORWARD) : walk(true);
        }

        if (gap > SLASH_RANGE) {
            return roll < 0.75f ? walk(true) : dash(DashMovement.Direction.FORWARD);
        }

        if (roomBack && roll < 0.20f) {
            return roll < 0.10f ? dash(DashMovement.Direction.BACKWARD) : walk(false);
        }
        return null;
    }

    private BossMovement walk(boolean toward) {
        return new WalkMovement(toward, MathUtils.random(WALK_TIME_MIN, WALK_TIME_MAX), WALK_SPEED, MIN_GAP);
    }

    private BossMovement dash(DashMovement.Direction direction) {
        float distance = direction == DashMovement.Direction.FORWARD ? DASH_FORWARD_DISTANCE : DASH_BACKWARD_DISTANCE;
        return new DashMovement(direction, distance, DASH_WINDUP, DASH_TIME, DASH_RECOVERY, MIN_GAP);
    }
}
