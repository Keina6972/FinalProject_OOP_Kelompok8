package com.kelompok8.frontend.commands;

import com.kelompok8.frontend.entities.Player;

/**
 * Command untuk menembak. Arah bidik ditangkap oleh Invoker saat tombol
 * tembak sedang ditahan, sehingga Player tidak perlu membaca keyboard sendiri.
 */
public final class ShootCommand implements PlayerCommand {
    private float aimX;
    private float aimY;

    public void setAimDirection(float aimX, float aimY) {
        this.aimX = aimX;
        this.aimY = aimY;
    }

    @Override
    public void execute(Player player) {
        player.requestShoot(aimX, aimY);
    }
}
