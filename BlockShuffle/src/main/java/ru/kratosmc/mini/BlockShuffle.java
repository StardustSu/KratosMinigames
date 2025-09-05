package ru.kratosmc.mini;

import lombok.Getter;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import ru.kratosmc.Game;
import ru.kratosmc.utils.CountdownSingle;
import ru.kratosmc.utils.Online;
import ru.kratosmc.utils.PlayerInventory;
import ru.kratosmc.utils.Text;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class BlockShuffle extends Game {
    @Getter
    private static final HashMap<String, Material> assignedBlocks = new HashMap<>();

    private static int time = 750;

    @Override
    public void onStart() {
        var world = BlockShufflePlugin.getPlayWorld();
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        shuffleAll();
        if (time > 300)
            time -= 150;
        final int finalTime = time;
        CountdownSingle.start(finalTime, sec -> {
            var timeLeft = finalTime - sec;
            Online.all(p -> {
                var requirement = assignedBlocks.get(p.getName());
                if (requirement == null) {
                    p.sendActionBar(Text.of("&aДо конца раунда: &f" + timeLeft + " сек."));
                    return;
                }
                p.sendActionBar(Text.of("&cДо конца раунда: &f" + timeLeft + " сек."));
                if (timeLeft <= 5) {
                    p.showTitle(Title.title(
                            Text.of("&4" + timeLeft),
                            Text.of("&cВстань на свой блок!"),
                            Title.Times.times(
                                    Duration.ZERO,
                                    Duration.ofMillis(1200),
                                    Duration.ZERO)));
                }
                if (p.getGameMode() == GameMode.SPECTATOR)
                    return;
                var b1 = p.getLocation().getBlock();
                var b2 = p.getLocation().clone().add(0, -1, 0).getBlock();
                if (b1.getType() == requirement || b2.getType() == requirement) {
                    Online.msg("&2&l[+] &a" + p.getName() + " встал на свой блок!");
                    Online.sound(Sound.BLOCK_BEACON_ACTIVATE, 1, 1);
                    assignedBlocks.remove(p.getName());
                }
            });
            if (assignedBlocks.isEmpty()) {
                Online.msg("&2&l[!] &aВсе игроки встали на свои блоки! Начинаем следующий раунд...");
                CountdownSingle.silent(5, this::onStart);
            }
        }, () -> {
            assignedBlocks.keySet().forEach(name -> {
                var player = Bukkit.getPlayerExact(name);
                if (player == null) {
                    Game.eliminate(name);
                    return;
                }
                Game.eliminate(player);
            });
            if (Online.count(Game.getWinCondition()) <= 1)
                return;
            Online.msg("&2&l[!] &aНачинаем следующий раунд...");
            CountdownSingle.silent(5, this::onStart);
        });
    }

    @Override
    public void onStartPlayer(Player p) {
        var rnd = new Random();
        var spawn = BlockShufflePlugin.getPlayWorld().getSpawnLocation();
        var location = spawn.clone().add(rnd.nextInt(-50, 50), 0, rnd.nextInt(-50, 50))
                .toHighestLocation();
        p.setGameMode(GameMode.SURVIVAL);
        p.getInventory().setContents(new ItemStack[] {});
        p.setHealth(20);
        p.setFoodLevel(20);
        p.setSaturation(20);
        p.teleport(location);
        p.setNoDamageTicks(10 * 20);
        p.playSound(p, Sound.ENTITY_WITHER_DEATH, 1, .9f);
        // shuffle(p);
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
        Online.msg("&4&l[!] &c" + player.getName() + " не успел встать на свой блок!");
    }

    @Override
    public void onEnd(@Nullable Player winner) {
        Online.msg("&f");
        Online.msg("&7[&a&lBlock&2&lShuffle&7]");
        if (winner == null)
            Online.msg(" &7&oНикто не победил в этой игре...");
        else
            Online.msg(" &6Победитель: &a&l" + winner.getName());
        Online.msg(" &eСид мира: &f[&a" + BlockShufflePlugin.getPlayWorld().getSeed() + "&f]");
        Online.msg(" &6Спасибо за игру!");
        Online.msg("&7[&a&lBlock&2&lShuffle&7]");
        Online.msg("&f");
    }

    public static void shuffleAll() {
        assignedBlocks.clear();
        Online.all(BlockShuffle::shuffle);
    }

    public static void shuffle(Player p) {
        if (p.getGameMode() == GameMode.SPECTATOR)
            return;
        var blocks = Arrays.stream(Material.values())
                .filter(Material::isBlock)
                .filter(Material::isSolid)
                .filter(Material::isCollidable)
                .filter(m -> m != Material.COMMAND_BLOCK
                        && m != Material.BEDROCK
                        && m != Material.MOVING_PISTON
                        && m != Material.ANCIENT_DEBRIS
                        && m != Material.BARRIER
                        && m != Material.JIGSAW
                        && m != Material.DEEPSLATE_COAL_ORE)
                .filter(m -> !m.toString().contains("END"))
                .filter(m -> !m.toString().contains("NETHER"))
                .filter(m -> !m.toString().contains("BAMBOO"))
                .filter(m -> !m.toString().contains("STRUCTURE"))
                .filter(m -> !m.toString().contains("CRIMSON"))
                .filter(m -> !m.toString().contains("CONDUIT"))
                .filter(m -> !m.toString().contains("PRISMARINE"))
                .filter(m -> !m.toString().contains("WARPED"))
                .filter(m -> !m.toString().contains("TINTED"))
                .filter(m -> !m.toString().contains("CORAL"))
                .filter(m -> !m.toString().contains("BASALT"))
                .filter(m -> !m.toString().contains("CRACKED"))
                .filter(m -> !m.toString().contains("INFESTED"))
                .filter(m -> !m.toString().contains("MOSSY"))
                .filter(m -> !m.toString().contains("COPPER"))
                .filter(m -> !m.toString().contains("PALE"))
                .filter(m -> !m.toString().contains("PACKED"))
                .filter(m -> !m.toString().contains("PODZOL"))
                .filter(m -> !m.toString().contains("MANGROVE"))
                .filter(m -> !m.toString().contains("FROG"))
                .filter(m -> !m.toString().contains("SCULK"))
                .filter(m -> !m.toString().contains("CAKE"))
                .filter(m -> !m.toString().contains("SUSPI"))
                .filter(m -> !m.toString().contains("CANDLE"))
                .filter(m -> !m.toString().contains("SOUL"))
                .filter(m -> !m.toString().contains("QUARTZ"))
                .filter(m -> !m.toString().contains("SHULKER"))
                .filter(m -> !m.toString().contains("ICE"))
                .filter(m -> !m.toString().contains("DRAGON"))
                .filter(m -> !m.toString().contains("BLACKSTONE"))
                .filter(m -> !m.toString().contains("TRIAL"))
                .filter(m -> !m.toString().contains("SPAWNER"))
                .filter(m -> !m.toString().contains("OMINOUS"))
                .filter(m -> !m.toString().contains("BLOCKSHUFFLE"))
                .filter(m -> time < 300 || !m.toString().contains("IRON"))
                .filter(m -> time < 300 || !m.toString().contains("OBSIDIAN"))
                .filter(m -> time < 300 || !m.toString().contains("GOLD"))
                .filter(m -> time < 300 || !m.toString().contains("DIAMOND"))
                .filter(m -> time < 300 || !m.toString().contains("TERRACOTTA"))
                .filter(m -> time < 300 || !m.toString().contains("STAINED"))
                .filter(m -> time < 300 || !m.toString().contains("WHITE"))
                .filter(m -> time < 300 || !m.toString().contains("ANVIL"))
                .toList();
        var random = blocks.get(ThreadLocalRandom.current().nextInt(0, blocks.size()));
        assignedBlocks.put(p.getName(), random);
        p.sendMessage(Text.of("&2&l[!] &aНужно встать на блок: &f").append(
                Text.translated(random.getBlockTranslationKey())
                        .hoverEvent(
                                Text.of("&b" + random.toString().toUpperCase()))));
    }
}
