package ru.kratosmc.mini;

import lombok.Getter;
import net.kyori.adventure.util.TriState;

import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.plugin.java.JavaPlugin;
import ru.kratosmc.Game;
import ru.kratosmc.Kratos;

import java.util.Objects;

public final class DeathSwapPlugin extends JavaPlugin {
    @Getter
    private static World playWorld;

    @Override
    public void onEnable() {
        // Plugin startup logic

        Game.init(this, new Deathswap(), 8);
        Game.setGameFreezeEnabled(true);

        playWorld = WorldCreator.name("deathswap")
                .environment(World.Environment.NORMAL)
                .generateStructures(true)
                .keepSpawnLoaded(TriState.FALSE)
                .type(WorldType.NORMAL)
                .hardcore(true)
                .createWorld();

        if (playWorld == null) {
            getLogger().severe("Could not load world!");
            getServer().shutdown();
            return;
        }

        playWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        playWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        playWorld.setGameRule(GameRule.DO_INSOMNIA, false);

        // playWorld.getWorldBorder().setSize(3500);

        Kratos.registerEvents(new DeathListener());
        Objects.requireNonNull(getCommand("hardmode")).setExecutor(new SetHardMode());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
