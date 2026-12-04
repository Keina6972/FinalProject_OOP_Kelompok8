package com.kelompok8.frontend.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.kelompok8.frontend.entities.Player;

/**
 * Invoker pada Command Pattern.
 *
 * Kelas ini hanya membaca input dan memanggil command yang sesuai.
 * Detail gerakan, cooldown, projectile, dan state tetap dimiliki Player.
 */
public final class PlayerInputHandler {
    private final PlayerCommand moveLeft = new MoveLeftCommand();
    private final PlayerCommand moveRight = new MoveRightCommand();
    private final PlayerCommand jump = new JumpCommand();
    private final PlayerCommand dash = new DashCommand();
    private final PlayerCommand switchWeapon = new SwitchWeaponCommand();
    private final ShootCommand shoot = new ShootCommand();

    // Deteksi tepi penekanan (rising edge) berdasarkan status tombol yang
    // sedang ditahan. Ini lebih tahan terhadap timing polling dibanding
    // bergantung langsung pada isKeyJustPressed() satu frame.
    private boolean jumpKeyWasPressed = false;

    public void handleInput(Player player) {
        player.beginInputFrame();

        // Held input: command dieksekusi selama tombol masih ditekan.
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveLeft.execute(player);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveRight.execute(player);
        }

        // Jump berdiri sendiri dari aim/shoot/movement.
        // Baca status tombol yang sedang ditahan lalu deteksi transisi
        // released -> pressed. Command hanya dipicu sekali per penekanan,
        // jadi menahan Space/Z tidak menyebabkan auto-hop setelah mendarat.
        boolean jumpKeyPressed =
            Gdx.input.isKeyPressed(Input.Keys.Z)
                || Gdx.input.isKeyPressed(Input.Keys.SPACE);

        if (jumpKeyPressed && !jumpKeyWasPressed) {
            jump.execute(player);
        }
        jumpKeyWasPressed = jumpKeyPressed;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT)) {
            dash.execute(player);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            switchWeapon.execute(player);
        }

        // Shooting diproses secara independen dari jump.
        // Selama X ditahan, arah aim dibaca dan ShootCommand dieksekusi
        // setiap frame, termasuk saat Space/Z baru saja ditekan untuk jump.
        if (Gdx.input.isKeyPressed(Input.Keys.X)) {
            float aimX = 0f;
            float aimY = 0f;

            if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
                aimY += 1f;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && !player.isGrounded()) {
                aimY -= 1f;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                aimX -= 1f;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                aimX += 1f;
            }

            shoot.setAimDirection(aimX, aimY);
            shoot.execute(player);
        }
    }
}
