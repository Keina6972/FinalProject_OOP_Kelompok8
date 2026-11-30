package com.kelompok8.frontend.entities.enemies.movements;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.Enemy;

public class WalkMovement implements BossMovement {
    private final boolean towardPlayer;
    private final float duration, speed, minGap;

    private Enemy owner;
    private Player target;
    private float timer;
    private boolean finished = true;

    public WalkMovement(boolean towardPlayer, float duration, float speed, float minGap) {
        this.towardPlayer = towardPlayer;
        this.duration = duration;
        this.speed = speed;
        this.minGap = minGap;
    }

    @Override
    public void start(Enemy owner, Player target) {
        this.owner = owner;
        this.target = target;
        timer = duration;
        finished = false;
    }

    @Override
    public void update(float dt) {
        if (finished) return;
        timer -= dt;

        float dir = MovementMath.dirToTarget(owner, target) * (towardPlayer ? 1f : -1f);
        float step = speed * dt;
        if (towardPlayer) step = Math.min(step, Math.max(0f, MovementMath.gap(owner, target) - minGap));
        step = Math.min(step, Math.max(0f, MovementMath.room(owner, dir)));

        owner.setX(owner.getX() + dir * step);

        if (timer <= 0f || step <= 0f) finished = true;
    }

    @Override
    public boolean isFinished() { return finished; }

    @Override
    public MovementType getType() { return towardPlayer ? MovementType.WALK_TOWARD : MovementType.WALK_AWAY; }
}
