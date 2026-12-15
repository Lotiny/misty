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
import me.lotiny.misty.utils.Utilities;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BedrockBorderMenu extends MistyMenu {

    private static final int SLOT_TOGGLE = 11;
    private static final int SLOT_BLOCK_TYPE = 13;
    private static final int SLOT_HEIGHT = 15;
    private static final int SLOT_BACK = 22;
    private static final int MAX_HEIGHT = 20;

    private static final List<XMaterial> WALL_MATERIALS = List.of(
            XMaterial.BEDROCK,
            XMaterial.OBSIDIAN,
            XMaterial.BARRIER,
            XMaterial.STONE_BRICKS,
            XMaterial.COBBLESTONE,
            XMaterial.DEEPSLATE_BRICKS,
            XMaterial.BLACK_CONCRETE,
            XMaterial.RED_CONCRETE);

    @Autowired
    private static BorderManager borderManager;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Bedrock Border");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, NormalPane pane, Gui gui) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        boolean enabled = borderManager.isBedrockBorderEnabled();
        buttons.put(
                SLOT_TOGGLE,
                MenuItem.of(
                        ItemBuilder.of(enabled ? XMaterial.LIME_DYE : XMaterial.GRAY_DYE)
                                .name("&8Bedrock Border")
                                .lore(
                                        " ",
                                        enabled ? "&e» &aEnabled" : "&a  Enabled",
                                        enabled ? "&c  Disabled" : "&e» &cDisabled",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            borderManager.setBedrockBorderEnabled(!enabled);
                            open(clickedPlayer);
                        }));

        XMaterial currentBlock = borderManager.getBorderBlock();
        buttons.put(
                SLOT_BLOCK_TYPE,
                MenuItem.of(
                        ItemBuilder.of(currentBlock)
                                .name("&eBlock Type")
                                .lore(
                                        " ",
                                        "&7Current: &f" + Utilities.getFormattedName(currentBlock.name()),
                                        " ",
                                        "&7Left-click for next block.",
                                        "&7Right-click for previous block.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            int index = WALL_MATERIALS.indexOf(currentBlock);
                            int step = clickType.isRightClick() ? -1 : 1;
                            int next = index < 0 ? 0 : (index + step + WALL_MATERIALS.size()) % WALL_MATERIALS.size();
                            borderManager.setBorderBlock(WALL_MATERIALS.get(next));
                            open(clickedPlayer);
                        }));

        int height = borderManager.getBorderHeight();
        buttons.put(
                SLOT_HEIGHT,
                MenuItem.of(
                        ItemBuilder.of(XMaterial.LADDER)
                                .name("&eWall Height")
                                .lore(
                                        " ",
                                        "&7Current: &f" + height,
                                        " ",
                                        "&7Left-click to increase (+1).",
                                        "&7Right-click to decrease (-1).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            int updated = clickType.isRightClick()
                                    ? Math.max(1, height - 1)
                                    : Math.min(MAX_HEIGHT, height + 1);
                            borderManager.setBorderHeight(updated);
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
