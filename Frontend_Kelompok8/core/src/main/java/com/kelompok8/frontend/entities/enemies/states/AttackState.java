package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.attacks.BossAttack;

// Menjalankan satu serangan (Strategy) sampai selesai,
// kemudian kembali ke state Idle.
public class AttackState implements EnemyState {

    private final BossAttack attack;

    public AttackState(BossAttack attack) {
        this.attack = attack;
    }

    @Override
    public void enter(MiniBossA owner) {
        attack.start(owner, owner.getTarget());
    }

    @Override
    public void update(MiniBossA owner, float dt) {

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
    public void render(MiniBossA owner, ShapeRenderer shape) {
        attack.render(shape);
    }

    // Rendering efek serangan menggunakan SpriteBatch.
    public void render(MiniBossA owner, SpriteBatch batch) {
        attack.render(batch);
    }
}
