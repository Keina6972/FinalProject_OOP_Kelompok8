package com.kelompok8.frontend.entities.enemies.attacks;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.entities.enemies.Boss2Assets;
import com.kelompok8.frontend.entities.enemies.Enemy;
import com.kelompok8.frontend.entities.Player;

public interface BossAttack {

    // Memulai serangan boss.
    // owner = boss yang menyerang.
    // target = player yang menjadi sasaran.
    void start(Enemy owner, Player target);

    // Memperbarui logika serangan.
    void update(float dt);

    // Mengecek apakah serangan sudah selesai.
    boolean isFinished();

    // Rendering serangan menggunakan ShapeRenderer.
    void render(ShapeRenderer shape);

    // Mengecek apakah serangan berada di luar arena.
    default boolean isOffArena() {
        return false;
    }

    // Rendering serangan menggunakan SpriteBatch.
    // Default kosong agar implementasi serangan lama tetap kompatibel.
    default void render(SpriteBatch batch) {
        // Implementasikan pada attack yang menggunakan spritesheet.
    }

    default void setAssets(Boss2Assets assets) {}

    default String getAnimationKey() {
        return null;
    }

    default float getAnimationTime() {
        return 0f;
    }
}
