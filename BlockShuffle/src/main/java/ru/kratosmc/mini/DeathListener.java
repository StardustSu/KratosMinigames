package ru.kratosmc.mini;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import ru.kratosmc.Game;
import ru.kratosmc.Kratos;
import ru.kratosmc.utils.Online;
import ru.kratosmc.utils.PlayerInventory;

public class DeathListener implements Listener {
    @EventHandler
    void onDeath(PlayerDeathEvent e) {
        if (Game.isRunning()) {
            e.setCancelled(true);
            PlayerInventory.dropAll(e.getPlayer());
            e.getPlayer().getWorld().strikeLightningEffect(e.getPlayer().getLocation());
            final var player = e.getPlayer();
            Bukkit.getScheduler().runTaskLater(Kratos.getPlugin(), () -> {
                var loc = BlockShufflePlugin.getPlayWorld().getSpawnLocation().toHighestLocation();
                player.setHealth(20.0);
                player.setFoodLevel(20);
                player.setSaturation(5.0f);
                player.teleport(loc);
            }, 5L);
            Online.msg("&c" + e.getPlayer().getName() + " &eумер.");
        }
    }
}
