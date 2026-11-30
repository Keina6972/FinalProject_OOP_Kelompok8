package com.kelompok8.frontend.entities.enemies.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.kelompok8.frontend.entities.enemies.StateEnemy;

public interface EnemyState {

    void enter(StateEnemy owner);

    void update(StateEnemy owner, float dt);

    void render(StateEnemy owner, ShapeRenderer shape);

    default void render(StateEnemy owner, SpriteBatch batch) {
    }

    default boolean dealsContactDamage() {
        return true;
    }

    default boolean isOffArena() {
        return false;
    }
}
