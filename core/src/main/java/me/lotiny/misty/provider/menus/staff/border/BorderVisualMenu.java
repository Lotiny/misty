package me.lotiny.misty.provider.menus.staff.border;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.gui.Gui;
import io.fairyproject.bukkit.gui.pane.NormalPane;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.container.Autowired;
import me.lotiny.misty.manager.border.BorderManager;
import me.lotiny.misty.provider.menus.MenuItem;
import me.lotiny.misty.provider.menus.MistyMenu;
import me.lotiny.misty.provider.menus.staff.SettingsMenu;
import me.lotiny.misty.utils.Permission;
import me.lotiny.misty.utils.Utilities;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class BorderVisualMenu extends MistyMenu {

    private static final int SLOT_GLASS_BORDER = 11;
    private static final int SLOT_BEDROCK_BORDER = 13;
    private static final int SLOT_WORLD_BORDER = 15;
    private static final int SLOT_BACK = 22;

    @Autowired
    private static BorderManager borderManager;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Border Visual");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, NormalPane pane, Gui gui) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        XMaterial glassIcon = borderManager.getVisualBorderBlock() == XMaterial.AIR
                ? XMaterial.RED_STAINED_GLASS
                : borderManager.getVisualBorderBlock();
        buttons.put(
                SLOT_GLASS_BORDER,
                MenuItem.of(
                        ItemBuilder.of(glassIcon)
                                .name("&cGlass Border")
                                .lore(
                                        " ",
                                        "&7Status: " + statusText(borderManager.isGlassBorderEnabled()),
                                        "&7Block: &f"
                                                + Utilities.getFormattedName(borderManager
                                                        .getVisualBorderBlock()
                                                        .name()),
                                        " ",
                                        "&7Click to configure Glass Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new GlassBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BEDROCK_BORDER,
                MenuItem.of(
                        ItemBuilder.of(borderManager.getBorderBlock())
                                .name("&8Bedrock Border")
                                .lore(
                                        " ",
                                        "&7Status: " + statusText(borderManager.isBedrockBorderEnabled()),
                                        "&7Block: &f"
                                                + Utilities.getFormattedName(borderManager
                                                        .getBorderBlock()
                                                        .name()),
                                        "&7Height: &f" + borderManager.getBorderHeight(),
                                        " ",
                                        "&7Click to configure Bedrock Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new BedrockBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_WORLD_BORDER,
                MenuItem.of(
                        ItemBuilder.of(XMaterial.BEACON)
                                .name("&bVisual Border")
                                .lore(
                                        " ",
                                        "&7Status: " + statusText(borderManager.isWorldBorderEnabled()),
                                        "&7Damage: &f" + borderManager.getWorldBorderDamage(),
                                        "&7Damage Buffer: &f" + borderManager.getWorldBorderDamageBuffer(),
                                        " ",
                                        "&7Click to configure Visual Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new WorldBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BACK,
                MenuItem.of(ItemBuilder.of(XMaterial.ARROW).name("&cBack").build(), (clickedPlayer, clickType) -> {
                    playClick(clickedPlayer);
                    new SettingsMenu().open(clickedPlayer);
                }));

        return buttons;
    }

    private String statusText(boolean enabled) {
        return enabled ? "&aEnabled" : "&cDisabled";
    }
}
