package ru.kratosmc.service;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import ru.kratosmc.Kratos;
import ru.kratosmc.utils.CountdownSingle;
import ru.kratosmc.utils.Online;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class GameFreeze {
    @Getter
    private static final HashMap<String, PlayerData> loggedOut = new HashMap<>();

    private static Runnable onEnd;
    private static BukkitTask task;

    @Getter
    private static boolean freezed = false;

    public static void freeze(int seconds, Runnable end) {
        freezed = true;
        secondsLeft.set(seconds);
        onEnd = end;
        CountdownSingle.setPaused(true);
        task = Bukkit.getScheduler().runTaskTimer(Kratos.getPlugin(), GameFreeze::handler, 0L, 20L);
    }

    public static void unfreeze() {
        task.cancel();
        freezed = false;
        CountdownSingle.setPaused(false);
    }

    private static final AtomicInteger secondsLeft = new AtomicInteger(120);
    private static void handler() {
        var seconds = secondsLeft.getAndDecrement();
        Online.title(
                "&4Игра приостановлена",
                "&cДо возобновления осталось &4" + seconds + " &cсек.",
                0,
                1500,
                0
        );
        if (seconds <= 0) {
            task.cancel();
            onEnd.run();
        }
    }

    public record PlayerData(
            Location loc,
            ItemStack[] inventory,
            GameMode gameMode
    ) {}
}
