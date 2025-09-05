package ru.kratosmc.mini;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import ru.kratosmc.Game;
import ru.kratosmc.utils.CountdownSingle;
import ru.kratosmc.utils.Online;
import ru.kratosmc.utils.PlayerInventory;
import ru.kratosmc.utils.Text;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Deathswap extends Game {
    @Getter
    @Setter
    private static boolean hardMode = false;

    @Getter
    private int round = 0;

    @Override
    public void onStart() {
        var world = DeathSwapPlugin.getPlayWorld();
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        round++;
        var cd = hardMode ? ThreadLocalRandom.current().nextInt(120, 240) : 300;
        CountdownSingle.start(cd - 5, passed -> {
            var left = 300 - passed;
            if (!hardMode)
                Online.all(
                        p -> p.sendActionBar(Text.of("&7Раунд " + round + " | &aСвап через &c" + left + " &aсек...")));
            if (hardMode)
                Online.all(p -> p.sendActionBar(Text.of("&7Раунд " + round + " | &cСвап через &4&l&k?? &cсек...")));
        }, () -> {
            if (!hardMode)
                CountdownSingle.start(5, CountdownSingle.secTitle(5, "&cПеремещение..."), () -> {
                    swapPlayers();
                    onStart();
                });
            if (hardMode) {
                final int max = ThreadLocalRandom.current().nextInt(2, 4);
                CountdownSingle.start(max,
                        CountdownSingle.secTitle(max, "&4Меняемся..."), () -> {
                            swapPlayers();
                            onStart();
                        });
            }
        });
    }

    @Override
    public void onStartPlayer(Player p) {
        var rnd = new Random();
        var location = new Location(DeathSwapPlugin.getPlayWorld(),
                rnd.nextInt(-500, 500) + .5,
                100,
                rnd.nextInt(-500, 500) + .5).toHighestLocation();
        p.setGameMode(GameMode.SURVIVAL);
        p.getInventory().setContents(new ItemStack[] {});
        p.setHealth(20);
        p.setFoodLevel(20);
        p.setSaturation(hardMode ? 0 : 10);
        p.teleport(location);
        p.setNoDamageTicks(10 * 20);
        p.playSound(p, Sound.ENTITY_WITHER_DEATH, 1, .9f);
    }

    @Override
    public void onEliminate(Player player) {
        PlayerInventory.dropAll(player);
        var location = player.getLocation();
        location.getWorld().strikeLightningEffect(location);
        onEliminateOffline(player);
    }

    @Override
    public void onEliminateOffline(OfflinePlayer player) {
        Online.msg("&c" + player.getName() + " &fвыбыл!");
    }

    // private boolean ended = false;

    @Override
    public void onEnd(@Nullable Player winner) {
        // if (ended)
        // return;
        // ended = true;
        Online.msg("&f");
        Online.msg("&7[&4&lDeath&c&lSwap&7]");
        if (winner == null)
            Online.msg(" &7&oНикто не победил в этой игре...");
        else
            Online.msg(" &6Победитель: &a&l" + winner.getName());
        Online.msg(" &eЭтот безумец выжил &a&l" + round + " раундов!");
        Online.msg(" &6Сид мира: &f[&a" + DeathSwapPlugin.getPlayWorld().getSeed() + "&f]");
        Online.msg(" &eСпасибо за игру!");
        Online.msg("&7[&4&lDeath&c&lSwap&7]");
        Online.msg("&f");
    }

    public static void swapPlayers() {
        var locs = Bukkit.getOnlinePlayers()
                .stream()
                .filter(p -> p.getGameMode() != GameMode.SPECTATOR)
                .map(p -> p.getLocation().clone())
                .toList();
        var online = Online.filter(p -> p.getGameMode() != GameMode.SPECTATOR);
        for (int i = 0; i < locs.size(); i++) {
            var li = i + 1 >= locs.size() ? 0 : i + 1;
            online.get(i).teleport(locs.get(li));
            online.get(i).playSound(online.get(i), Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1.2f);
        }
    }
}
