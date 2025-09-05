package ru.kratosmc;

import lombok.Getter;
import lombok.Setter;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Logger;

public class Kratos {
    @Getter
    @Setter
    private static JavaPlugin plugin;

    @Getter
    @Setter
    private static Server server;

    @Getter
    @Setter
    private static Logger logger;

    @Getter
    @Setter
    private static String status = "idle";

    public static void registerEvents(Listener listener) {
        server.getPluginManager().registerEvents(listener, plugin);
    }

    public static void registerCommand(Command executor) {
        server.getCommandMap().register(executor.getName(), executor);
    }

    public static @NotNull BukkitScheduler getScheduler() {
        return server.getScheduler();
    }

    public static String[] getRabbitSettings() {
        var env = System.getenv();
        var host = env.getOrDefault("RABBIT_HOST", "rabbit.lampamc.ru");
        var user = env.getOrDefault("RABBIT_USER", "kratos");
        var pass = env.getOrDefault("RABBIT_PASS", "u_)KgHeHk4qedZ");
        var vhost = env.getOrDefault("RABBIT_VHOST", "kratos");
        return new String[] { host, user, pass, vhost };
    }

    public static String getFQDN() {
        return System.getenv("FQDN");
    }

    public static String getServerType() {
        return System.getenv("SERVER_TYPE");
    }

    public static String formatStatusMessage() {
        return String.format(
                "{\"fqdn\":\"%s\",\"type\":\"%s\",\"status\":\"%s\",\"online\":%d,\"max\":%d}",
                Kratos.getFQDN(), Kratos.getServerType(), Kratos.getStatus(), Bukkit.getOnlinePlayers().size(),
                Bukkit.getMaxPlayers());
    }
}
