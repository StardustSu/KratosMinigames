package ru.kratosmc.utils;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import ru.kratosmc.Kratos;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class CountdownSingle {
    private static BukkitTask task;
    @Getter @Setter private static boolean paused = false;

    public static void start(int seconds, Consumer<Integer> second, Runnable callback) {
        stop();
        var ticks = new AtomicInteger(0);
        final int endTick = seconds*20;
        task = Bukkit.getScheduler().runTaskTimer(Kratos.getPlugin(), () -> {
            var i = ticks.getAndIncrement();
            if (i % 20 == 0) {
                second.accept(i/20);
            }
            if (paused) {
                ticks.decrementAndGet();
                return;
            }
            if (i == endTick) {
                task.cancel();
                callback.run();
            }
        }, 1L, 1L);
    }

    public static void silent(int seconds, Runnable callback) {
        start(seconds, _i -> {}, callback);
    }

    public static void stop() {
        if (task != null) task.cancel();
    }

    public static Consumer<Integer> secTitle(int max, String sub) {
        return sec -> Online.title("&c" + (max-sec), sub, 0, 1500, 0);
    }
}
