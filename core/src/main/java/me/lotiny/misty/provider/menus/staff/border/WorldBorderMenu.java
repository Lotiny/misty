package me.lotiny.misty.provider.menus.staff.border;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.gui.Gui;
import io.fairyproject.bukkit.gui.pane.NormalPane;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.container.Autowired;
import me.lotiny.misty.manager.border.BorderManager;
import me.lotiny.misty.provider.menus.MenuItem;
import me.lotiny.misty.provider.menus.MistyMenu;
import me.lotiny.misty.utils.Permission;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class WorldBorderMenu extends MistyMenu {

    private static final int SLOT_TOGGLE = 11;
    private static final int SLOT_DAMAGE = 13;
    private static final int SLOT_BUFFER = 15;
    private static final int SLOT_BACK = 22;

    @Autowired
    private static BorderManager borderManager;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Visual Border");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, NormalPane pane, Gui gui) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        boolean enabled = borderManager.isWorldBorderEnabled();
        buttons.put(
                SLOT_TOGGLE,
                MenuItem.of(
                        ItemBuilder.of(enabled ? XMaterial.LIME_DYE : XMaterial.GRAY_DYE)
                                .name("&bVisual Border")
                                .lore(
                                        " ",
                                        enabled ? "&e» &aEnabled" : "&a  Enabled",
                                        enabled ? "&c  Disabled" : "&e» &cDisabled",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            borderManager.setWorldBorderEnabled(!enabled);
                            open(clickedPlayer);
                        }));

        double damage = borderManager.getWorldBorderDamage();
        buttons.put(
                SLOT_DAMAGE,
                MenuItem.of(
                        ItemBuilder.of(XMaterial.IRON_SWORD)
                                .name("&cDamage")
                                .lore(
                                        " ",
                                        "&7Current: &f" + damage,
                                        " ",
                                        "&7Left-click to increase (+0.2).",
                                        "&7Right-click to decrease (-0.2).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            double delta = clickType.isRightClick() ? -0.2 : 0.2;
                            borderManager.setWorldBorderDamage(damage + delta);
                            open(clickedPlayer);
                        }));

        double buffer = borderManager.getWorldBorderDamageBuffer();
        buttons.put(
                SLOT_BUFFER,
                MenuItem.of(
                        ItemBuilder.of(XMaterial.SHIELD)
                                .name("&eDamage Buffer")
                                .lore(
                                        " ",
                                        "&7Current: &f" + buffer + " blocks",
                                        " ",
                                        "&7Left-click to increase (+1.0).",
                                        "&7Right-click to decrease (-1.0).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            double delta = clickType.isRightClick() ? -1.0 : 1.0;
                            borderManager.setWorldBorderDamageBuffer(buffer + delta);
                            open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BACK,
                MenuItem.of(ItemBuilder.of(XMaterial.ARROW).name("&cBack").build(), (clickedPlayer, clickType) -> {
                    playClick(clickedPlayer);
                    new BorderVisualMenu().open(clickedPlayer);
                }));

        return buttons;
    }
}
