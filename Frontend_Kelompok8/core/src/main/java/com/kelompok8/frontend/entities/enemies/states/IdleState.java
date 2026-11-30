package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.entities.enemies.StateEnemy;

// Diam sebentar, kemudian berpindah ke state menyerang.
public class IdleState implements EnemyState {

    private float timer;

    public IdleState(float duration) {
        this.timer = duration;
    }

    @Override
    public void enter(StateEnemy owner) {

        // Mengembalikan animasi boss ke idle.
        owner.setAnimation("idle");
    }

    @Override
    public void update(StateEnemy owner, float dt) {

        timer -= dt;

        if (timer <= 0f) {
            owner.startNextAttack();
        }
    }

    @Override
    public void render(StateEnemy owner, ShapeRenderer shape) {
    }
}
