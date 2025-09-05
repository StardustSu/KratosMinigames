package ru.kratosmc;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import ru.kratosmc.commands.ForcePrivateCommand;
import ru.kratosmc.commands.ForceStartCommand;
import ru.kratosmc.listeners.FreezeListener;
import ru.kratosmc.listeners.StreamListener;
import ru.kratosmc.network.Messenger;
import ru.kratosmc.utils.CountdownSingle;
import ru.kratosmc.utils.Online;
import ru.kratosmc.utils.Text;

import java.time.Duration;
import java.util.function.Predicate;

public abstract class Game {
    @Getter
    private static Game game;
    @Getter
    private static boolean running = false;
    private static boolean starting = false;

    @Getter
    private static boolean ending = false;

    @Getter
    @Setter
    private static boolean gameFreezeEnabled = false;

    @Getter
    @Setter
    private static boolean privateGame = false;

    @Getter
    @Setter
    private static String host = "nicotgk";

    @Getter
    @Setter
    private static Predicate<Player> winCondition = _p -> _p.getGameMode() != GameMode.SPECTATOR;

    public static void init(@NotNull JavaPlugin plugin, Game game, int max) {
        Kratos.setPlugin(plugin);
        Kratos.setLogger(plugin.getLogger());
        Kratos.setServer(plugin.getServer());
        Game.game = game;

        Messenger.initializeRabbit();

        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            Messenger.send("status-updates", Kratos.formatStatusMessage());
        }, 5L, 10L);

        Kratos.getServer().setWhitelist(false);
        Kratos.getServer().setWhitelistEnforced(false);
        Kratos.getServer().setMaxPlayers(max);

        Kratos.registerEvents(new StreamListener());
        Kratos.registerEvents(new FreezeListener());
        Kratos.registerCommand(new ForceStartCommand());
        Kratos.registerCommand(new ForcePrivateCommand());

        Kratos.getScheduler().runTaskTimer(plugin, Game::autostart, 0L, 5L);
    }

    public static void start() {
        CountdownSingle.start(5, sec -> {
            Online.title(
                    "&c" + (5 - sec),
                    "&dИгра начинается...",
                    0, 1200, 0);
            Online.sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
        },
                () -> {
                    Kratos.setStatus("in_game");
                    running = true;
                    game.onStart();
                    Online.all(p -> {
                        p.setWhitelisted(true);
                        game.onStartPlayer(p);
                    });
                    Bukkit.getServer().setWhitelist(true);
                    Bukkit.getServer().setWhitelistEnforced(true);
                    Bukkit.getServer().setMaxPlayers(Online.count());
                });
    }

    public static void autostart() {
        if (running)
            return;
        var count = Online.count();
        if (count < 2 && starting) {
            if (count < 1) {
                Kratos.setStatus("idle");
            } else {
                Kratos.setStatus("awaiting_start");
            }
            Online.sound(Sound.BLOCK_NOTE_BLOCK_PLING, 1, .9f);
            Online.msg("&cЗапуск игры отменен: недостаточно игроков.");
            Online.title("", "&f", 0, 1, 0);
            CountdownSingle.stop();
            starting = false;
            return;
        }
        if (count < 2 || starting)
            return;
        starting = true;
        Kratos.setStatus("awaiting_start");
        Online.sound(Sound.BLOCK_NOTE_BLOCK_PLING, 1, 2);
        Online.msg("&aЗапуск игры через 30 секунд...");
        CountdownSingle.start(25, sec -> {
            if (sec == 15) {
                Online.sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
                Online.msg("&aЗапуск игры через 15 секунд...");
            }
            if (sec == 20) {
                Online.sound(Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
                Online.msg("&aЗапуск игры через 10 секунд...");
            }
        }, Game::start);
    }

    public static void eliminate(Player p) {
        p.setGameMode(GameMode.SPECTATOR);
        game.onEliminate(p);
        checkWinCondition();
    }

    public static void eliminate(String name) {
        var offline = Bukkit.getOfflinePlayer(name);
        offline.setWhitelisted(false);
        game.onEliminateOffline(offline);
        checkWinCondition();
    }

    public static void checkWinCondition() {
        if (ending)
            return;
        var alive = Online.count(winCondition);
        if (alive <= 1) {
            ending = true;
            Kratos.setStatus("ending");
            var winner = Online.find(winCondition);
            game.onEnd(winner);
            gameFreezeEnabled = false;
            Online.title("&cПОРАЖЕНИЕ", "&fМожет в другой раз...", 0, 10000, 0);
            CountdownSingle.stop();
            CountdownSingle.start(11, sec -> {
                if (winner != null) {
                    var text = sec % 2 == 0
                            ? "&6&lП&e&lО&6&lБ&e&lЕ&6&lД&e&lА"
                            : "&e&lП&6&lО&e&lБ&6&lЕ&e&lД&6&lА";
                    winner.showTitle(Title.title(
                            Text.of(text),
                            Text.of("&dПоздравляем!"),
                            Title.Times.times(
                                    Duration.ZERO,
                                    Duration.ofMillis(1500),
                                    Duration.ZERO)));
                }
            }, () -> Kratos.getServer().shutdown());
        }
    }

    public static void acceptHost(Player p) {
        if (running || !privateGame)
            return;
        host = p.getName();

    }

    public abstract void onStart();

    public abstract void onStartPlayer(Player player);

    public abstract void onEliminate(Player player);

    public abstract void onEliminateOffline(OfflinePlayer player);

    public abstract void onEnd(@Nullable Player winner);
}
