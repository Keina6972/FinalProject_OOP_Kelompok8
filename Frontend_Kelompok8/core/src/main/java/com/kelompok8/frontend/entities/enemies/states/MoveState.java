package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.entities.enemies.StateEnemy;
import com.kelompok8.frontend.entities.enemies.movements.BossMovement;


public class MoveState implements EnemyState {

    private final BossMovement movement;
    private final float pause;

    private float elapsed = 0f;

    public MoveState(BossMovement movement, float pause) {
        this.movement = movement;
        this.pause = pause;
    }

    @Override
    public void enter(StateEnemy owner) {

        if (movement == null) {
            owner.startNextAttack();
            return;
        }

        movement.start(owner, owner.getTarget());

        switch (movement.getType()) {

            case DASH_FORWARD:
                owner.setAnimation("dash_forward");
                break;

            case DASH_BACKWARD:
                owner.setAnimation("dash_backward");
                break;

            case DASH_ABOVE:
                owner.setAnimation("dash_above");
                break;

            default:
                owner.setAnimation("idle");
                break;
        }
    }

    @Override
    public void update(StateEnemy owner, float dt) {

        if (movement == null) {
            owner.startNextAttack();
            return;
        }

        elapsed += dt;

        movement.update(dt);

        if (movement.isFinished()) {

            if (movement.getFollowUpAttack() != null) {
                owner.executeAttack(movement.getFollowUpAttack());
                return;
            }

            float remaining = pause - elapsed;

            if (remaining > 0f) {
                owner.changeState(new IdleState(remaining));
            } else {
                owner.startNextAttack();
            }
        }
    }

    @Override
    public boolean dealsContactDamage() {
        return movement == null || movement.dealsContactDamage();
    }

    @Override
    public void render(StateEnemy owner, ShapeRenderer shape) {

        if (movement != null) {
            movement.render(shape);
        }
    }
}
