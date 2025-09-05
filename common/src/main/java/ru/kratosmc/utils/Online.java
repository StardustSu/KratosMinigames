package ru.kratosmc.utils;

import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Online {
    public static void title(String s, String s1, long in, long stay, long fade) {
        Bukkit.getOnlinePlayers().forEach(p ->
                p.showTitle(
                        Title.title(
                                Text.of(s),
                                Text.of(s1),
                                Title.Times.times(
                                        Duration.of(in, ChronoUnit.MILLIS),
                                        Duration.of(stay, ChronoUnit.MILLIS),
                                        Duration.of(fade, ChronoUnit.MILLIS)
                                )
                        )
                )
        );
    }

    public static void sound(Sound sound, float vol, float pitch) {
        Bukkit.getOnlinePlayers().forEach(p -> p.playSound(p, sound, vol, pitch));
    }

    public static void msg(String s) {
        all(p -> p.sendMessage(Text.of(s)));
    }

    public static void all(Consumer<Player> consumer) {
        Bukkit.getOnlinePlayers().forEach(consumer);
    }

    public static long count(Predicate<Player> predicate) {
        return Bukkit.getOnlinePlayers().stream().filter(predicate).count();
    }

    public static @Nullable Player find(Predicate<Player> predicate) {
        return Bukkit.getOnlinePlayers().stream().filter(predicate).findFirst().orElse(null);
    }

    public static int count() {
        return Bukkit.getOnlinePlayers().size();
    }

    public static List<? extends Player> filter(Predicate<Player> predicate) {
        return Bukkit.getOnlinePlayers().stream().filter(predicate).toList();
    }

    public static Optional<? extends Player> first(Predicate<Player> predicate) {
        return Bukkit.getOnlinePlayers().stream().filter(predicate).findFirst();
    }
}
