package com.kelompok8.frontend.entities.enemies.attacks;

import com.kelompok8.frontend.entities.Entity;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileManager;
import com.kelompok8.frontend.entities.enemies.projectiles.ProjectileMovement;


// Menembakkan magic circle lurus ke posisi target saat execute() dipanggil.
// Arah dikunci satu kali dan projectile tidak mengejar target.
public class MagicCircleShot implements ShootingPattern {

    private final Entity target;

    private final float speed;

    private final float damage;

    private final ProjectileMovement movement;


    public MagicCircleShot(
        Entity target,
        float speed,
        float damage,
        ProjectileMovement movement
    ) {

        this.target = target;

        this.speed = speed;

        this.damage = damage;

        this.movement = movement;
    }


    @Override
    public void execute(
        float originX,
        float originY,
        ProjectileManager manager
    ) {

        if (target == null || !target.isActive()) {
            return;
        }

        float dx = target.getCenterX() - originX;

        float dy = target.getCenterY() - originY;

        float len = (float) Math.sqrt(
            dx * dx + dy * dy
        );


        // Menghindari pembagian dengan nol.
        if (len < 0.001f) {

            dx = 1f;

            dy = 0f;

            len = 1f;
        }


        float vx = (dx / len) * speed;

        float vy = (dy / len) * speed;


        manager.spawnMagicCircle(
            originX,
            originY,
            vx,
            vy,
            damage,
            movement
        );
    }
}
