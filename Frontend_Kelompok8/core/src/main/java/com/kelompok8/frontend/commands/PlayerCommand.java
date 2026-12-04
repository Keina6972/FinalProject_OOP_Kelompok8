package com.kelompok8.frontend.commands;

import com.kelompok8.frontend.entities.Player;

/**
 * Command Pattern: setiap aksi player dibungkus sebagai sebuah command.
 *
 * Player adalah Receiver, sedangkan PlayerInputHandler bertindak sebagai
 * Invoker yang memilih command berdasarkan input keyboard.
 */
@FunctionalInterface
public interface PlayerCommand {
    void execute(Player player);
}
