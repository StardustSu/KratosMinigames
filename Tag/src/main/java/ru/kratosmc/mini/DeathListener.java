package ru.kratosmc.mini;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import ru.kratosmc.Game;

public class DeathListener implements Listener {
    @EventHandler
    void onDeath(PlayerDeathEvent e) {
        if (Game.isRunning()) {
            e.setCancelled(true);
        }
    }
}
