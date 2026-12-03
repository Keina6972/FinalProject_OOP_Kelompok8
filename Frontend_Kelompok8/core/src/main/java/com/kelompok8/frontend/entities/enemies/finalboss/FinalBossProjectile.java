package com.kelompok8.frontend.entities.enemies.finalboss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import com.kelompok8.frontend.utils.WorldConfig;

public class FinalBossProjectile {

    public enum Type {
        BULLET,
        SLASH,
        METEOR,
        SHOCKWAVE,
        BEAM
    }

    private static final float DEFAULT_WIDTH = 42f;
    private static final float DEFAULT_HEIGHT = 42f;

    private final Vector2 position;
    private final Vector2 velocity;
    private final Rectangle hitbox;

    private final FinalBossAssets assets;
    private final Type type;

    private final float width;
    private final float height;
    private final float damage;

    private final boolean followsTarget;
    private final float targetX;

    private final String animationKey;

    private float animationTime;
    private float lifeTime;
    private float maxLifeTime = 8f;

    private boolean active = true;
    private boolean hitPlayer;

    // ==========================================
    // CONSTRUCTOR BULLET DEFAULT
    // ==========================================

    public FinalBossProjectile(
        float x,
        float y,
        float directionX,
        float directionY,
        float speed,
        float damage,
        FinalBossAssets assets
    ) {
        this(
            x, y,
            directionX, directionY,
            speed, damage,
            assets,
            Type.BULLET,
            DEFAULT_WIDTH,
            DEFAULT_HEIGHT,
            "BULLET_V1",
            false,
            0f
        );
    }

    // ==========================================
    // CONSTRUCTOR CUSTOM PROJECTILE
    // ==========================================

    public FinalBossProjectile(
        float x,
        float y,
        float directionX,
        float directionY,
        float speed,
        float damage,
        FinalBossAssets assets,
        Type type,
        float width,
        float height,
        String animationKey
    ) {
        this(
            x, y,
            directionX, directionY,
            speed, damage,
            assets,
            type,
            width,
            height,
            animationKey,
            false,
            0f
        );
    }

    private FinalBossProjectile(
        float x,
        float y,
        float directionX,
        float directionY,
        float speed,
        float damage,
        FinalBossAssets assets,
        Type type,
        float width,
        float height,
        String animationKey,
        boolean followsTarget,
        float targetX
    ) {

        if (assets == null || type == null) {
            throw new IllegalArgumentException(
                "Assets dan projectile type tidak boleh null."
            );
        }

        if (
            speed < 0f ||
                damage < 0f ||
                width <= 0f ||
                height <= 0f
        ) {
            throw new IllegalArgumentException(
                "Konfigurasi projectile tidak valid."
            );
        }

        if (
            animationKey == null ||
                animationKey.trim().isEmpty()
        ) {
            throw new IllegalArgumentException(
                "Animation key projectile tidak boleh kosong."
            );
        }

        Vector2 direction = new Vector2(
            directionX,
            directionY
        );

        if (!direction.isZero()) {
            direction.nor().scl(speed);
        } else if (speed > 0f) {
            throw new IllegalArgumentException(
                "Arah projectile tidak boleh nol jika speed lebih dari nol."
            );
        }

        this.position = new Vector2(x, y);
        this.velocity = direction;
        this.hitbox = new Rectangle();

        this.damage = damage;
        this.assets = assets;
        this.type = type;

        this.width = width;
        this.height = height;

        this.animationKey = animationKey;

        this.followsTarget = followsTarget;
        this.targetX = targetX;

        updateHitbox();
    }

    // ==========================================
    // METEOR FACTORY
    // ==========================================

    public static FinalBossProjectile createMeteor(
        float x,
        float targetX,
        float speed,
        float damage,
        FinalBossAssets assets
    ) {

        return new FinalBossProjectile(
            x,
            WorldConfig.WORLD_HEIGHT + 50f,
            0f,
            -1f,
            speed,
            damage,
            assets,
            Type.METEOR,
            75f,
            100f,
            "METEOR_PROJECTILE_V2",
            true,
            targetX
        );
    }

    // ==========================================
    // BEAM FACTORY
    // ==========================================

    public static FinalBossProjectile createBeam(
        float x,
        float damage,
        FinalBossAssets assets
    ) {

        return new FinalBossProjectile(
            x,
            0f,
            0f,
            0f,
            0f,
            damage,
            assets,
            Type.BEAM,
            180f,
            WorldConfig.WORLD_HEIGHT,
            "ULTIMATE_BEAM_V2",
            false,
            x
        );
    }

    // ==========================================
    // SHOCKWAVE FACTORY
    // ==========================================

    public static FinalBossProjectile createShockwave(
        float x,
        float y,
        float direction,
        float speed,
        float damage,
        FinalBossAssets assets
    ) {

        if (direction == 0f) {
            throw new IllegalArgumentException(
                "Arah shockwave tidak boleh nol."
            );
        }

        return new FinalBossProjectile(
            x,
            y,
            direction,
            0f,
            speed,
            damage,
            assets,
            Type.SHOCKWAVE,
            130f,
            70f,
            "SHOCKWAVE_V2"
        );
    }

    // ==========================================
    // UPDATE
    // ==========================================

    public void update(float delta) {

        if (!active || delta <= 0f) {
            return;
        }

        animationTime += delta;
        lifeTime += delta;

        if (lifeTime >= maxLifeTime) {
            deactivate();
            return;
        }

        position.mulAdd(velocity, delta);

        // Meteor sedikit mengarah ke posisi target.
        if (type == Type.METEOR && followsTarget) {

            float homingFactor =
                Math.min(delta * 1.5f, 1f);

            position.x +=
                (targetX - position.x) * homingFactor;
        }

        updateHitbox();
        checkArenaBounds();
    }

    // ==========================================
    // HITBOX
    // ==========================================

    private void updateHitbox() {

        float hitboxWidth = width * 0.55f;
        float hitboxHeight = height * 0.55f;

        if (type == Type.BEAM) {

            hitboxWidth = width * 0.7f;
            hitboxHeight = height;

        } else if (type == Type.SHOCKWAVE) {

            hitboxWidth = width * 0.75f;
            hitboxHeight = height * 0.65f;
        }

        hitbox.set(
            position.x + (width - hitboxWidth) / 2f,
            position.y + (height - hitboxHeight) / 2f,
            hitboxWidth,
            hitboxHeight
        );
    }

    // ==========================================
    // ARENA BOUNDS
    // ==========================================

    private void checkArenaBounds() {

        if (type == Type.BEAM) {
            return;
        }

        if (
            position.x + width < 0f ||
                position.x > WorldConfig.WORLD_WIDTH ||
                position.y + height < 0f ||
                position.y > WorldConfig.WORLD_HEIGHT + 100f
        ) {
            deactivate();
        }
    }

    // ==========================================
    // RENDER
    // ==========================================

    public void render(SpriteBatch batch) {

        if (!active || batch == null) {
            return;
        }

        TextureRegion frame = assets.getFrame(
            animationKey,
            animationTime
        );

        if (frame == null) {
            return;
        }

        batch.draw(
            frame,
            position.x,
            position.y,
            width,
            height
        );
    }

    // ==========================================
    // COLLISION
    // ==========================================

    public boolean collidesWith(Rectangle target) {

        return active &&
            !hitPlayer &&
            target != null &&
            hitbox.overlaps(target);
    }

    public void markHit() {
        hitPlayer = true;
    }

    // ==========================================
    // DEACTIVATE
    // ==========================================

    public void deactivate() {
        active = false;
    }

    // ==========================================
    // ACCESSORS
    // ==========================================

    public boolean isActive() {
        return active;
    }

    public boolean hasHitPlayer() {
        return hitPlayer;
    }

    public float getDamage() {
        return damage;
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public float getSpeed() {
        return velocity.len();
    }

    public Type getType() {
        return type;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }
}
