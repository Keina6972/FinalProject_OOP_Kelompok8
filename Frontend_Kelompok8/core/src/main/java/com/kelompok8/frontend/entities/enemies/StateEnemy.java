package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.entities.enemies.ai.AttackType;
import com.kelompok8.frontend.entities.enemies.states.EnemyState;

// Base class untuk miniboss yang menggunakan State Pattern + Strategy Pattern
public abstract class StateEnemy extends Enemy {
    protected final Player target;
    protected EnemyState state;
    protected boolean facingRight;

    protected StateEnemy(String name, float x, float y, float width, float height, float maxHp, Color baseColor, Player target) {
        super(name, x, y, width, height, maxHp, baseColor);
        this.target = target;
    }

    public final void changeState(EnemyState next) {
        state = next;
        state.enter(this);
    }

    public abstract void startIdle();
    public abstract void startNextAttack();

    public void executeAttack(AttackType type) {
        startNextAttack();
    }

    @Override
    public boolean dealsContactDamage() {
        return state == null || state.dealsContactDamage();
    }

    @Override
    public boolean isOffArena() {
        return state != null && state.isOffArena();
    }

    @Override
    protected void updateBehavior() {
        facingRight = target.getCenterX() >= getCenterX();
        state.update(this, Gdx.graphics.getDeltaTime());
    }

    @Override
    public void render(ShapeRenderer shape) {
        super.render(shape);
        if (active && state != null) state.render(this, shape);
    }

    public Player getTarget() { return target; }
    public boolean isFacingRight() { return facingRight; }
}
