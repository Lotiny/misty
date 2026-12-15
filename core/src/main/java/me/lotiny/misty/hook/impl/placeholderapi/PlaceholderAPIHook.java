package me.lotiny.misty.hook.impl.placeholderapi;

import io.fairyproject.mc.MCPlayer;
import lombok.extern.slf4j.Slf4j;
import me.clip.placeholderapi.PlaceholderAPI;
import me.lotiny.misty.hook.PluginHook;
import org.bukkit.entity.Player;

@Slf4j
public class PlaceholderAPIHook implements PluginHook, PlaceholderAPISupport {

    @Override
    public void register() {
        new MistyPlaceholderAPIExpansion().register();

        log.info("Hooked 'PlaceholderAPI' for Placeholder support.");
    }

    @Override
    public String replace(MCPlayer mcPlayer, String message) {
        return PlaceholderAPI.setPlaceholders(mcPlayer.as(Player.class), message);
    }
}
