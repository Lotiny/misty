package me.lotiny.misty.manager;

import io.fairyproject.container.DependsOn;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.mc.scheduler.MCSchedulers;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.ConfigManager;
import me.lotiny.misty.config.impl.MainConfig;
import me.lotiny.misty.hook.PluginHookManager;
import me.lotiny.misty.utils.LocationEx;
import me.lotiny.misty.utils.Utilities;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Villager;

import java.io.File;

@DependsOn(ConfigManager.class)
@InjectableComponent
@RequiredArgsConstructor
@Slf4j
public class WorldManager {

    private final GameManager gameManager;
    private final PluginHookManager pluginHookManager;

    @Getter
    private int netherScale;

    @PostInitialize
    public void onPostInit() {
        netherScale = Config.getMainConfig().getNetherScale();
        setupWorlds();
    }

    public void setupWorlds() {
        GameRegistry registry = gameManager.getRegistry();
        MainConfig config = Config.getMainConfig();

        if (config.getWorld().isPlayed()) {
            deleteWorld(registry.getUhcWorld());
            deleteWorld(registry.getNetherWorld());
        }

        createWorld(registry.getUhcWorld(), World.Environment.NORMAL, WorldType.NORMAL);
        createWorld(registry.getNetherWorld(), World.Environment.NETHER, WorldType.NORMAL);

        if (!config.getWorld().isLoaded()) {
            int borderSize = gameManager.getGame().getSetting().getBorderSize();
            int configSize = config.getPreGenerateWorldSize();
            loadWorld(registry.getUhcWorld(), configSize == -1 ? borderSize : configSize);
        }

        World world = LocationEx.LOBBY.getLocation().getWorld();
        if (world != null) {
            clearEntities(world);
            if (world.getEnvironment() == World.Environment.NORMAL) {
                world.setTime(1000);
                Utilities.setGameRule(world, "advance_time", false);
            }
        }
    }

    public void createWorld(String worldName, World.Environment environment, WorldType worldType) {
        Utilities.broadcast("<white>Started creating the world <#74D2ED>" + worldName + "<white>...");
        World world = Bukkit.createWorld(
                new WorldCreator(worldName).environment(environment).type(worldType));
        if (world == null) {
            log.warn(
                    "Failed to create world '{}' (environment={}). If this is a Nether world, ensure 'allow-nether=true' in server.properties.",
                    worldName,
                    environment);
            return;
        }

        clearEntities(world);

        world.setDifficulty(Difficulty.EASY);
        Utilities.setGameRule(world, "natural_health_regeneration", false);
        if (environment == World.Environment.NORMAL) {
            world.setTime(0);
            world.setThundering(false);
            Utilities.setGameRule(world, "advance_time", false);
        }

        Utilities.broadcast("<white>Finished creating the world <#74D2ED>" + worldName + "<white>!");
    }

    public void unloadUnusedWorld() {
        unloadWorld(LocationEx.LOBBY.getLocation().getWorld());
        if (!gameManager.getGame().getSetting().isNether()) {
            unloadWorld(Bukkit.getWorld(gameManager.getRegistry().getNetherWorld()));
        }
    }

    public void loadWorld(String worldName, int worldRadius) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        clearEntities(world);

        if (pluginHookManager.getChunkyHook().fillWorld(worldName, worldRadius)) {
            Utilities.broadcast("<white>Started loading the world <#74D2ED>" + worldName + "<white>...");
        }
    }

    public void unloadWorld(World world) {
        if (world != null) {
            Bukkit.unloadWorld(world, false);
        }
    }

    public void deleteWorld(String worldName) {
        Utilities.broadcast("<white>Started deleting the world <#74D2ED>" + worldName + "<white>...");
        unloadWorld(Bukkit.getWorld(worldName));
        deleteFiles(new File(Bukkit.getWorldContainer(), worldName));
        Utilities.broadcast("<white>Finished deleting the world <#74D2ED>" + worldName + "<white>!");
    }

    public void clearEntities(World world) {
        MCSchedulers.getGlobalScheduler()
                .schedule(() -> world.getEntitiesByClasses(Monster.class, Animals.class, Villager.class)
                        .forEach(Entity::remove));
    }

    private void deleteFiles(File path) {
        if (path.exists()) {
            File[] files = path.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteFiles(file);
                    } else {
                        if (!file.delete()) {
                            log.error("Failed to delete file: {}", file.getAbsolutePath());
                        }
                    }
                }
            }
        }
        if (!path.delete()) {
            log.error("Failed to delete directory: {}", path.getAbsolutePath());
        }
    }
}
