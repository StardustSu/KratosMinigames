package ru.kratosmc.mini;

import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.kratosmc.utils.Online;

public class SetHardMode implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (sender.hasPermission("kratos.admin")) {
            Online.title("&4HARD MODE", "&cЭта игра будет интересной", 1000, 5000, 500);
            Online.sound(Sound.ENTITY_ENDER_DRAGON_DEATH, .9f, 1.1f);
            Deathswap.setHardMode(true);
        }
        return true;
    }
}
