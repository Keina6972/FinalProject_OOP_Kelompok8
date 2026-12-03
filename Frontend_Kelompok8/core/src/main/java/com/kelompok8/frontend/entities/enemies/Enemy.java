package com.kelompok8.frontend.entities.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.kelompok8.frontend.entities.Entity;
import com.kelompok8.frontend.utils.WorldConfig;

public abstract class Enemy extends Entity {

    protected final String name;
    protected final float maxHp;
    protected float hp;
    protected final Color baseColor;

    private static final float FLASH_DURATION = 0.08f;
    private float flashTimer = 0f;

    protected Enemy(
        String name,
        float x,
        float y,
        float width,
        float height,
        float maxHp,
        Color baseColor
    ) {

        super(x, y, width, height, 0);

        if (maxHp <= 0f) {
            throw new IllegalArgumentException(
                "Maximum HP harus lebih besar dari 0."
            );
        }

        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseColor = baseColor;
    }

    // Hook buat subclass
    protected void updateBehavior() {}

    protected void onDefeated() {}

    // Rodinal Mukhtar Aulya:
    // Memberikan kesempatan kepada subclass memainkan animasi death.
    protected boolean deferDeactivationOnDefeat() {
        return false;
    }

    @Override
    public void update() {

        if (!active) return;

        float dt = Gdx.graphics.getDeltaTime();

        if (flashTimer > 0f) {
            flashTimer = Math.max(0f, flashTimer - dt);
        }

        updateBehavior();
    }

    public boolean takeDamage(float damage) {

        if (!active || hp <= 0f || damage <= 0f) {
            return false;
        }

        hp -= damage;

        // Memastikan HP tidak pernah bernilai negatif.
        hp = Math.max(0f, hp);

        flashTimer = FLASH_DURATION;

        if (hp <= 0f) {

            hp = 0f;

            onDefeated();

            // Rodinal Mukhtar Aulya:
            // Subclass dapat menunda deactivation sampai animasi death selesai.
            if (!deferDeactivationOnDefeat()) {
                active = false;
            }

            return true;
        }

        return false;
    }

    // Rodinal Mukhtar Aulya:
    // Rendering dasar menggunakan ShapeRenderer.
    // Subclass dapat melakukan override sesuai kebutuhan.
    @Override
    public void render(ShapeRenderer shape) {

        if (!active) return;

        shape.setColor(
            flashTimer > 0f ? Color.WHITE : baseColor
        );

        shape.rect(x, y, width, height);

        float barY = y + height + 8f;

        shape.setColor(Color.DARK_GRAY);
        shape.rect(x, barY, width, 6f);

        shape.setColor(Color.RED);
        shape.rect(x, barY, width * getHpRatio(), 6f);
    }

    // Rendering sprite menggunakan SpriteBatch.
    // Default kosong karena tidak semua enemy menggunakan sprite.
    public void render(SpriteBatch batch) {
    }

    public boolean dealsContactDamage() {
        return true;
    }

    public boolean isOffArena() {
        return false;
    }

    public void setX(float x) {

        this.x = Math.max(
            0f,
            Math.min(
                x,
                WorldConfig.WORLD_WIDTH - width
            )
        );
    }

    public void setY(float y) {
        this.y = y;
    }

    public boolean isAlive() {
        return active && hp > 0f;
    }

    public String getName() {
        return name;
    }

    public float getHp() {
        return hp;
    }

    public float getMaxHp() {
        return maxHp;
    }

    public float getHpRatio() {

        if (maxHp <= 0f) {
            return 0f;
        }

        return Math.max(
            0f,
            Math.min(1f, hp / maxHp)
        );
    }

}
