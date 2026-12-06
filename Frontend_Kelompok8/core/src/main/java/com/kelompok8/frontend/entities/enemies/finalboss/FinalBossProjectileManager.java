package com.kelompok8.frontend.entities.enemies.finalboss;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import com.kelompok8.frontend.entities.Player;
import com.kelompok8.frontend.utils.WorldConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FinalBossProjectileManager {

    private static final float DEFAULT_SPEED = 340f;
    private static final float DEFAULT_DAMAGE = 12f;

    private static final float SLASH_SPEED = 520f;
    private static final float SLASH_DAMAGE = 65f;

    private static final float METEOR_SPEED = 550f;
    private static final float METEOR_DAMAGE = 55f;

    private static final float BEAM_DAMAGE = 120f;

    private static final float SHOCKWAVE_SPEED = 430f;
    private static final float SHOCKWAVE_DAMAGE = 40f;

    private final List<FinalBossProjectile> projectiles =
        new ArrayList<>();

    private final FinalBossAssets assets;

    public FinalBossProjectileManager(
        FinalBossAssets assets
    ) {

        if (assets == null) {
            throw new IllegalArgumentException(
                "FinalBossAssets tidak boleh null."
            );
        }

        this.assets = assets;
    }

    // ==========================================
    // AIMED SHOT
    // ==========================================

    public void fireAtPlayer(
        float originX,
        float originY,
        Player player
    ) {

        if (player == null) {
            return;
        }

        float targetX =
            player.getX() + player.getWidth() / 2f;

        float targetY =
            player.getY() + player.getHeight() / 2f;

        spawn(
            originX,
            originY,
            targetX - originX,
            targetY - originY,
            DEFAULT_SPEED,
            DEFAULT_DAMAGE
        );
    }

    // ==========================================
    // SPREAD SHOT
    // ==========================================

    public void fireSpread(
        float originX,
        float originY,
        Player player,
        int bulletCount,
        float spreadAngle
    ) {

        if (
            player == null ||
                bulletCount <= 0 ||
                spreadAngle < 0f
        ) {
            return;
        }

        float targetX =
            player.getX() + player.getWidth() / 2f;

        float targetY =
            player.getY() + player.getHeight() / 2f;

        Vector2 direction = new Vector2(
            targetX - originX,
            targetY - originY
        );

        if (direction.isZero()) {
            return;
        }

        float centerAngle = direction.angleDeg();

        float startAngle =
            centerAngle - spreadAngle / 2f;

        float angleStep = bulletCount > 1
            ? spreadAngle / (bulletCount - 1)
            : 0f;

        for (int i = 0; i < bulletCount; i++) {

            float angle =
                startAngle + angleStep * i;

            Vector2 shotDirection =
                new Vector2(1f, 0f)
                    .setAngleDeg(angle);

            spawn(
                originX,
                originY,
                shotDirection.x,
                shotDirection.y,
                DEFAULT_SPEED,
                DEFAULT_DAMAGE
            );
        }
    }

    // ==========================================
    // SLASH PROJECTILE
    // ==========================================

    public void fireSlash(
        float originX,
        float originY,
        Player player
    ) {

        if (player == null) {
            return;
        }

        float targetX =
            player.getX() + player.getWidth() / 2f;

        float targetY =
            player.getY() + player.getHeight() / 2f;

        Vector2 direction = new Vector2(
            targetX - originX,
            targetY - originY
        );

        if (direction.isZero()) {
            return;
        }

        direction.nor();

        projectiles.add(
            new FinalBossProjectile(
                originX,
                originY,
                direction.x,
                direction.y,
                SLASH_SPEED,
                SLASH_DAMAGE,
                assets,
                FinalBossProjectile.Type.SLASH,
                90f,
                90f,
                "SLASH_PROJECTILE_V2"
            )
        );
    }

    // ==========================================
    // METEOR RAIN
    // ==========================================

    public void fireMeteorRain(
        Player player,
        int meteorCount
    ) {

        if (player == null || meteorCount <= 0) {
            return;
        }

        float playerCenterX =
            player.getX() + player.getWidth() / 2f;

        for (int i = 0; i < meteorCount; i++) {

            float offset =
                (i - (meteorCount - 1) / 2f) * 115f;

            float spawnX =
                playerCenterX + offset;

            spawnX = Math.max(
                40f,
                Math.min(
                    spawnX,
                    WorldConfig.WORLD_WIDTH - 40f
                )
            );

            projectiles.add(
                FinalBossProjectile.createMeteor(
                    spawnX,
                    playerCenterX,
                    METEOR_SPEED,
                    METEOR_DAMAGE,
                    assets
                )
            );
        }
    }

    // ==========================================
    // ULTIMATE BEAM
    // ==========================================

    public void fireUltimateBeam(
        float targetX
    ) {

        float beamX = Math.max(
            0f,
            Math.min(
                targetX - 90f,
                WorldConfig.WORLD_WIDTH - 180f
            )
        );

        projectiles.add(
            FinalBossProjectile.createBeam(
                beamX,
                BEAM_DAMAGE,
                assets
            )
        );
    }

    // ==========================================
    // SHOCKWAVE
    // ==========================================

    public void fireShockwave(
        float originX,
        float originY
    ) {

        projectiles.add(
            FinalBossProjectile.createShockwave(
                originX - 65f,
                originY - 35f,
                -1f,
                SHOCKWAVE_SPEED,
                SHOCKWAVE_DAMAGE,
                assets
            )
        );

        projectiles.add(
            FinalBossProjectile.createShockwave(
                originX - 65f,
                originY - 35f,
                1f,
                SHOCKWAVE_SPEED,
                SHOCKWAVE_DAMAGE,
                assets
            )
        );
    }

    // ==========================================
    // GENERIC SPAWN
    // ==========================================

    public void spawn(
        float x,
        float y,
        float directionX,
        float directionY,
        float speed,
        float damage
    ) {

        if (
            speed <= 0f ||
                damage <= 0f
        ) {
            return;
        }

        Vector2 direction = new Vector2(
            directionX,
            directionY
        );

        if (direction.isZero()) {
            return;
        }

        direction.nor();

        projectiles.add(
            new FinalBossProjectile(
                x,
                y,
                direction.x,
                direction.y,
                speed,
                damage,
                assets
            )
        );
    }

    // ==========================================
    // UPDATE
    // ==========================================

    public void update(Player player) {

        float delta = Gdx.graphics.getDeltaTime();

        update(delta, player);
    }

    public void update(
        float delta,
        Player player
    ) {

        if (delta <= 0f) {
            return;
        }

        Rectangle playerBounds = null;

        if (player != null) {

            playerBounds = new Rectangle(
                player.getX(),
                player.getY(),
                player.getWidth(),
                player.getHeight()
            );
        }

        Iterator<FinalBossProjectile> iterator =
            projectiles.iterator();

        while (iterator.hasNext()) {

            FinalBossProjectile projectile =
                iterator.next();

            projectile.update(delta);

            if (!projectile.isActive()) {
                iterator.remove();
                continue;
            }

            if (
                player != null &&
                    playerBounds != null &&
                    projectile.collidesWith(playerBounds)
            ) {

                player.takeDamage(
                    projectile.getDamage()
                );

                projectile.markHit();
                projectile.deactivate();

                iterator.remove();
            }
        }
    }

    // ==========================================
    // RENDER
    // ==========================================

    public void render(SpriteBatch batch) {

        if (batch == null) {
            return;
        }

        for (FinalBossProjectile projectile : projectiles) {
            projectile.render(batch);
        }
    }

    // ==========================================
    // CLEAR
    // ==========================================

    public void clear() {

        for (FinalBossProjectile projectile : projectiles) {
            projectile.deactivate();
        }

        projectiles.clear();
    }

    // ==========================================
    // ACCESSORS
    // ==========================================

    public int getProjectileCount() {
        return projectiles.size();
    }
}
