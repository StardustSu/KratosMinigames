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

public final class TagPlugin extends JavaPlugin {
    @Getter
    private static World playWorld;

    @Override
    public void onEnable() {
        // Plugin startup logic

        Game.init(this, new Tag(), 12);
        Game.setGameFreezeEnabled(false);

        playWorld = WorldCreator.name("tagplayworld")
                .environment(World.Environment.NORMAL)
                .type(WorldType.AMPLIFIED)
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
        playWorld.setGameRule(GameRule.FALL_DAMAGE, false);
        playWorld.setGameRule(GameRule.DROWNING_DAMAGE, false);
        playWorld.setGameRule(GameRule.FIRE_DAMAGE, false);
        playWorld.setGameRule(GameRule.DO_ENTITY_DROPS, false);
        playWorld.setGameRule(GameRule.DO_TILE_DROPS, false);
        playWorld.setGameRule(GameRule.DO_FIRE_TICK, false);
        playWorld.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        playWorld.setGameRule(GameRule.FREEZE_DAMAGE, false);
        playWorld.setGameRule(GameRule.DO_LIMITED_CRAFTING, true);
        playWorld.setGameRule(GameRule.DO_MOB_LOOT, false);
        playWorld.setGameRule(GameRule.DO_VINES_SPREAD, false);

        // playWorld.getWorldBorder().setSize(3500);

        Kratos.registerEvents(new DeathListener());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
