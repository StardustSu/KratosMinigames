package ru.kratosmc.listeners;

import io.papermc.paper.event.entity.EntityMoveEvent;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import ru.kratosmc.Game;
import ru.kratosmc.service.GameFreeze;

public class FreezeListener implements Listener {
    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (!Game.isRunning()) return;
        e.setCancelled(GameFreeze.isFreezed());
    }

    @EventHandler
    public void onMove(EntityMoveEvent e) {
        if (!Game.isRunning()) return;
        e.setCancelled(GameFreeze.isFreezed());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (!Game.isRunning()) return;
        if (e.getPlayer().getGameMode() == GameMode.SPECTATOR) return;
        e.setCancelled(GameFreeze.isFreezed());
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (!Game.isRunning()) return;
        e.setCancelled(GameFreeze.isFreezed());
    }
}
