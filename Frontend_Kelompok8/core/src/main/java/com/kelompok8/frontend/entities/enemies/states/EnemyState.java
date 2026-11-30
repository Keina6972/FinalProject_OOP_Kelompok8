package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.entities.enemies.MiniBossA;
import com.kelompok8.frontend.entities.enemies.StateEnemy;

// rizki
// State Pattern: tiap kondisi MiniBossA (diam, menyerang, dll) jadi class sendiri.
// MiniBossA = context, cuma meneruskan update/render ke state yang aktif.
// Nanti kondisi baru (RiseState, HitState, DeadState) tinggal tambah class.
public interface EnemyState {
    void enter(StateEnemy owner);              // dipanggil sekali saat masuk state
    void update(StateEnemy owner, float dt);   // dipanggil tiap frame
    void render(StateEnemy owner, ShapeRenderer shape);

    default boolean dealsContactDamage() {
        return true;
    }

    default boolean isOffArena() {
        return false;
    }
}
