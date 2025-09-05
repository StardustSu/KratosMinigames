package ru.kratosmc.mini;

import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import ru.kratosmc.Game;
import ru.kratosmc.utils.Online;

public class Tag extends Game {

    @Override
    public void onStart() {
        var world = TagPlugin.getPlayWorld();
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);

    }

    @Override
    public void onStartPlayer(Player p) {
        p.setGameMode(GameMode.SURVIVAL);
        p.getInventory().setContents(new ItemStack[] {});
        p.setHealth(20);
        p.setFoodLevel(20);
        p.setSaturation(20);
        p.teleport(TagPlugin.getPlayWorld().getSpawnLocation().toHighestLocation().add(.0, 5, 0));
        p.setNoDamageTicks(10 * 20);
        p.playSound(p, Sound.ENTITY_WITHER_DEATH, 1, .9f);
    }

    @Override
    public void onEliminate(Player player) {
        var location = player.getLocation();
        location.getWorld().strikeLightningEffect(location);
        onEliminateOffline(player);
    }

    @Override
    public void onEliminateOffline(OfflinePlayer player) {
        Online.msg("&4&l[!] &c" + player.getName() + " не успел встать на свой блок!");
    }

    @Override
    public void onEnd(@Nullable Player winner) {
        Online.msg("&f");
        Online.msg("&7[&4&lTag&7]");
        if (winner == null)
            Online.msg(" &7&oНикто не победил в этой игре...");
        else
            Online.msg(" &6Победитель: &a&l" + winner.getName());
        Online.msg(" &eСид мира: &f[&a" + TagPlugin.getPlayWorld().getSeed() + "&f]");
        Online.msg(" &6Спасибо за игру!");
        Online.msg("&7[&4&lTag&7]");
        Online.msg("&f");
    }
}
