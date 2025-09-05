package ru.kratosmc.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.kratosmc.Game;

public class ForceStartCommand extends Command {
    public ForceStartCommand() {
        super("forcestart");
    }

    @Override
    public boolean execute(@NotNull CommandSender commandSender, @NotNull String s, @NotNull String[] strings) {
        if (commandSender.hasPermission("kratos.admin")) {
            Game.start();
        }
        return true;
    }
}
