package com.kelompok8.frontend.entities.enemies.projectiles;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.kelompok8.frontend.Assets.GameAssetManager;
import com.kelompok8.frontend.entities.Entity;
import com.kelompok8.frontend.entities.enemies.Boss1Assets;
import com.kelompok8.frontend.utils.WorldConfig;

// rizki
// Fire orb milik musuh. Dipakai ulang lewat pool (ProjectileManager).
public class FireOrb extends Entity {

    private enum Phase {
        FORM,
        FLY,
        IMPACT
    }

    private static final float SIZE = 20f;

    private static final float DRAW_SIZE = 48f;

    private float cx;
    private float cy;

    private float vx;
    private float vy;

    private float damage;

    private ProjectileMovement movement;

    private Phase phase = Phase.FORM;

    private float animationTime = 0f;

    public FireOrb() {
        this(SIZE, SIZE);
    }

    // Dipakai turunan seperti MagicCircle.
    protected FireOrb(float width, float height) {
        super(0, 0, width, height, 0);
        this.active = false;
    }

    // Rodinal Mukhtar Aulya:
    // Mengambil asset terbaru dari centralized Asset Manager.
    private Boss1Assets getAssets() {
        return GameAssetManager.getInstance().getBoss1Assets();
    }

    protected String getFormAnimationName() {
        return "fire_orb_form";
    }

    protected String getFlyAnimationName() {
        return "fire_orb_fly";
    }

    protected String getImpactAnimationName() {
        return "fire_orb_impact";
    }

    protected float getDrawWidth() {
        return DRAW_SIZE;
    }

    protected float getDrawHeight() {
        return DRAW_SIZE;
    }

    // ==================================================
    // INITIALIZATION
    // ==================================================

    public void init(
        float cx,
        float cy,
        float vx,
        float vy,
        float damage,
        ProjectileMovement movement
    ) {

        this.cx = cx;
        this.cy = cy;

        this.vx = vx;
        this.vy = vy;

        this.speed = (float) Math.hypot(vx, vy);

        this.damage = damage;
        this.movement = movement;

        this.active = true;

        // Rodinal Mukhtar Aulya:
        // Setiap projectile baru memulai animasi form.
        this.phase = Phase.FORM;
        this.animationTime = 0f;

        syncHitbox();
    }

    // ==================================================
    // UPDATE
    // ==================================================

    @Override
    public void update() {

        if (!active) return;

        float dt = Gdx.graphics.getDeltaTime();

        animationTime += dt;

        Boss1Assets assets = getAssets();

        if (assets == null) {
            deactivate();
            return;
        }

        // ==================================================
        // FORM PHASE
        // ==================================================

        if (phase == Phase.FORM) {

            float duration = assets.getDuration(
                getFormAnimationName()
            );

            if (
                duration <= 0f ||
                    animationTime >= duration
            ) {

                phase = Phase.FLY;
                animationTime = 0f;
            }

            return;
        }

        // ==================================================
        // IMPACT PHASE
        // ==================================================

        if (phase == Phase.IMPACT) {

            if (
                !assets.hasAnimation(getImpactAnimationName()) ||
                    assets.isAnimationFinished(
                        getImpactAnimationName(),
                        animationTime
                    )
            ) {

                deactivate();
            }

            return;
        }

        // ==================================================
        // FLY PHASE
        // ==================================================

        if (movement != null) {
            movement.move(this, dt);
        }
    }

    // ==================================================
    // MOVEMENT
    // ==================================================

    public void moveBy(float dx, float dy) {

        if (!active || phase != Phase.FLY) return;

        cx += dx;
        cy += dy;

        syncHitbox();
    }

    // ==================================================
    // IMPACT
    // ==================================================

    public void impact() {

        if (!active || phase == Phase.IMPACT) return;

        // Rodinal Mukhtar Aulya:
        // Memulai animasi impact dari frame pertama.
        phase = Phase.IMPACT;
        animationTime = 0f;

        // Projectile berhenti bergerak ketika impact.
        vx = 0f;
        vy = 0f;
    }

    public void deactivate() {
        active = false;
    }

    // ==================================================
    // COLLISION & BOUNDARY
    // ==================================================

    public boolean touchesGround() {

        return cy - height / 2f <= WorldConfig.GROUND_Y;
    }

    public boolean isOffScreen(float screenW, float screenH) {

        float margin = 40f;

        return cx < -margin ||
            cx > screenW + margin ||
            cy > screenH + margin ||
            cy < -margin;
    }

    private void syncHitbox() {

        x = cx - width / 2f;
        y = cy - height / 2f;
    }

    // ==================================================
    // SPRITEBATCH RENDERING
    // ==================================================

    public void render(SpriteBatch batch) {

        if (!active) return;

        Boss1Assets assets = getAssets();

        if (assets == null) return;

        String animation;

        switch (phase) {

            case FORM:
                animation = getFormAnimationName();
                break;

            case IMPACT:
                animation = getImpactAnimationName();
                break;

            default:
                animation = getFlyAnimationName();
                break;
        }

        TextureRegion frame = assets.getFrame(
            animation,
            animationTime
        );

        if (frame == null) return;

        float drawWidth = getDrawWidth();
        float drawHeight = getDrawHeight();

        // Rodinal Mukhtar Aulya:
        // Rotasi mengikuti arah pergerakan projectile.
        float angle = (float) Math.toDegrees(
            Math.atan2(vy, vx)
        );

        if (phase == Phase.IMPACT) {
            angle = 0f;
        }

        batch.draw(
            frame,
            cx - drawWidth / 2f,
            cy - drawHeight / 2f,
            drawWidth / 2f,
            drawHeight / 2f,
            drawWidth,
            drawHeight,
            1f,
            1f,
            angle
        );
    }

    // ==================================================
    // SHAPERENDERER FALLBACK
    // ==================================================

    @Override
    public void render(ShapeRenderer shape) {

        if (!active || phase == Phase.IMPACT) return;

        shape.setColor(Color.ORANGE);

        shape.circle(
            cx,
            cy,
            12f
        );
    }

    // ==================================================
    // GETTERS
    // ==================================================

    public boolean isFlying() {
        return active && phase == Phase.FLY;
    }

    public boolean isForming() {
        return active && phase == Phase.FORM;
    }

    public boolean isImpacting() {
        return active && phase == Phase.IMPACT;
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }

    public float getDamage() {
        return damage;
    }

    public float getCenterX() {
        return cx;
    }

    public float getCenterY() {
        return cy;
    }
}
