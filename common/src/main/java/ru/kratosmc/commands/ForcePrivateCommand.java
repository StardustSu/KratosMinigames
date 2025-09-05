package ru.kratosmc.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.kratosmc.Game;

public class ForcePrivateCommand extends Command {
    public ForcePrivateCommand() {
        super("forceprivate");
    }

    @Override
    public boolean execute(@NotNull CommandSender commandSender, @NotNull String s, @NotNull String[] strings) {
        if (commandSender.hasPermission("kratos.admin")) {
            Game.setPrivateGame(true);
            Game.acceptHost((Player) commandSender);
        }
        return true;
    }
}
