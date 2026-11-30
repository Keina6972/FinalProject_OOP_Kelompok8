package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.kelompok8.frontend.entities.enemies.StateEnemy;
import com.kelompok8.frontend.entities.enemies.attacks.BossAttack;

// Menjalankan satu serangan (Strategy) sampai selesai,
// kemudian kembali ke state Idle.
public class AttackState implements EnemyState {

    private final BossAttack attack;

    public AttackState(BossAttack attack) {
        this.attack = attack;
    }

    @Override
    public void enter(StateEnemy owner) {
        attack.start(owner, owner.getTarget());
    }

    @Override
    public void update(StateEnemy owner, float dt) {

        attack.update(dt);

        if (attack.isFinished()) {
            owner.startIdle();
        }
    }

    @Override
    public boolean isOffArena() {
        return attack != null && attack.isOffArena();
    }

    @Override
    public void render(StateEnemy owner, ShapeRenderer shape) {
        attack.render(shape);
    }

    // Rendering efek serangan menggunakan SpriteBatch.
    @Override
    public void render(StateEnemy owner, SpriteBatch batch) {
        attack.render(batch);
    }
}
