package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.kelompok8.frontend.entities.enemies.MiniBossA;

// State Pattern: tiap kondisi MiniBossA (diam, menyerang, dll)
// menjadi class tersendiri.
// MiniBossA = context, meneruskan update dan render ke state aktif.

public interface EnemyState {

    // Dipanggil sekali saat memasuki state.
    void enter(MiniBossA owner);

    // Dipanggil setiap frame.
    void update(MiniBossA owner, float dt);

    // Rendering menggunakan ShapeRenderer.
    void render(MiniBossA owner, ShapeRenderer shape);

    // Rendering tambahan menggunakan SpriteBatch.
    // Default kosong agar state yang tidak menggunakan sprite tetap kompatibel.
    default void render(MiniBossA owner, SpriteBatch batch) {
    }

    // Menentukan apakah state memberikan contact damage.
    default boolean dealsContactDamage() {
        return true;
    }

    // Menentukan apakah state berada di luar arena.
    default boolean isOffArena() {
        return false;
    }
}
