package ru.kratosmc.listeners;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.kratosmc.Game;
import ru.kratosmc.Kratos;
import ru.kratosmc.service.GameFreeze;
import ru.kratosmc.utils.Online;

public class StreamListener implements Listener {
    @EventHandler
    void onJoin(PlayerJoinEvent e) {
        if (!Game.isRunning()) {
            e.getPlayer().teleport(
                    new Location(
                            e.getPlayer().getWorld(),
                            0.0f,
                            65,
                            0.0f));
            Online.msg("&a" + e.getPlayer().getName() + " &eприсоединился! (&a" + Online.count() + "&e/"
                    + Kratos.getServer().getMaxPlayers() + ")");
            if (e.getPlayer().getName().equalsIgnoreCase(Game.getHost()))
                Game.acceptHost(e.getPlayer());
        } else {
            if (!Game.isGameFreezeEnabled())
                return;
            if (!GameFreeze.getLoggedOut().containsKey(e.getPlayer().getName()))
                return;
            var data = GameFreeze.getLoggedOut().remove(e.getPlayer().getName());
            e.getPlayer().teleport(data.loc());
            e.getPlayer().getInventory().setContents(data.inventory());
            e.getPlayer().setGameMode(data.gameMode());
            if (GameFreeze.getLoggedOut().isEmpty())
                GameFreeze.unfreeze();
            Online.msg("&a" + e.getPlayer().getName() + " &eперезашел!");
        }
    }

    @EventHandler
    void onQuit(PlayerQuitEvent e) {
        if (!Game.isRunning()) {
            Online.msg("&c" + e.getPlayer().getName() + " &eвышел! (&a" + Online.count() + "&e/"
                    + Kratos.getServer().getMaxPlayers() + ")");
            return;
        }
        if (!Game.isGameFreezeEnabled()) {
            Game.eliminate(e.getPlayer());
            return;
        }
        if (!Game.getWinCondition().test(e.getPlayer()))
            return;
        GameFreeze.getLoggedOut().put(e.getPlayer().getName(), new GameFreeze.PlayerData(
                e.getPlayer().getLocation().clone(),
                e.getPlayer().getInventory().getContents(),
                e.getPlayer().getGameMode()));
        Online.msg("&c" + e.getPlayer().getName() + " &4отключился");
        if (!GameFreeze.isFreezed())
            GameFreeze.freeze(60, () -> {
                GameFreeze.unfreeze();
                GameFreeze.getLoggedOut().keySet().forEach(Game::eliminate);
            });
    }
}
