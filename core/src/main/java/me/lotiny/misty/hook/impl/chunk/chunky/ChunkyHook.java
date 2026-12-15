package me.lotiny.misty.hook.impl.chunk.chunky;

import io.fairyproject.mc.scheduler.MCSchedulers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.impl.MainConfig;
import me.lotiny.misty.hook.PluginHook;
import me.lotiny.misty.manager.WorldManager;
import me.lotiny.misty.utils.Utilities;
import org.bukkit.Bukkit;
import org.popcraft.chunky.api.ChunkyAPI;

@RequiredArgsConstructor
@Slf4j
public class ChunkyHook implements PluginHook {

    private final GameManager gameManager;
    private final WorldManager worldManager;

    private int size;
    private volatile String world;
    private volatile float progress;
    private volatile long chunks;
    private volatile boolean completed = true;

    private ChunkyAPI chunky;

    @Override
    public void register() {
        chunky = Bukkit.getServer().getServicesManager().load(ChunkyAPI.class);

        if (chunky == null) {
            return;
        }

        chunky.onGenerationComplete(event -> {
            String world = normalizeWorldName(event.world());
            String nether = gameManager.getRegistry().getNetherWorld();
            Utilities.broadcast("&aFinished loading the world &2" + world + "&a!");
            if (world.equals(gameManager.getRegistry().getUhcWorld())) {
                MCSchedulers.getGlobalScheduler().schedule(() -> {
                    int scale = Math.max(1, worldManager.getNetherScale());
                    int netherSize = Math.max(1, size / scale);
                    if (Bukkit.getWorld(nether) == null || !fillWorld(nether, netherSize)) {
                        log.warn(
                                "Skipping nether pre-generation for '{}' (world not loaded or Chunky task failed to start).",
                                nether);
                        completeLoading();
                    }
                });
            } else if (world.equals(nether)) {
                MCSchedulers.getGlobalScheduler().schedule(this::completeLoading);
            }
        });

        chunky.onGenerationProgress(event -> {
            this.world = normalizeWorldName(event.world());
            this.progress = Math.round(event.progress() * 10f) / 10f;
            this.chunks = event.chunks();
        });
        log.info("Hooked 'Chunky' for Chunk Loader support.");
    }

    public boolean fillWorld(String world, int size) {
        if (world.equals(gameManager.getRegistry().getUhcWorld())) {
            this.size = size;
        }

        this.world = world;
        this.progress = 0f;
        this.chunks = 0L;
        this.completed = false;

        boolean started = chunky.startTask(world, "square", 0, 0, size, size, "concentric");
        if (!started) {
            log.warn("Failed to start Chunky task for world '{}'.", world);
            this.completed = true;
        }
        return started;
    }

    private void completeLoading() {
        this.completed = true;

        MainConfig config = Config.getMainConfig();
        config.getWorld().setLoaded(true);
        config.getWorld().setPlayed(false);
        config.save();

        Utilities.broadcast("&cServer rebooting in 5 seconds...");
        Utilities.stop(100L);
    }

    private String normalizeWorldName(String worldName) {
        if (worldName == null) {
            return null;
        }
        int colon = worldName.indexOf(':');
        return colon != -1 ? worldName.substring(colon + 1) : worldName;
    }

    public boolean isCompleted() {
        return this.completed;
    }

    public String getWorld() {
        return this.world;
    }

    public float getProgress() {
        return this.progress;
    }

    public long getChunks() {
        return this.chunks;
    }
}
