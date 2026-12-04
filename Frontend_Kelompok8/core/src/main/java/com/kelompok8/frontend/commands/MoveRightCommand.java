package com.kelompok8.frontend.commands;

import com.kelompok8.frontend.entities.Player;

public final class MoveRightCommand implements PlayerCommand {
    @Override
    public void execute(Player player) {
        player.addMovementInput(1f);
    }
}
