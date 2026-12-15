package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Set;

public class BlockRushScenario extends Scenario {

    private final Set<XMaterial> minedBlocks = EnumSet.noneOf(XMaterial.class);

    @Override
    public String getName() {
        return "Block Rush";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.BRICK_STAIRS)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore("&7If you are the first person to mined new", "&7block you will revived 1 gold ingot.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        XMaterial xMaterial = XMaterial.matchXMaterial(block.getType());
        if (minedBlocks.add(xMaterial)) {
            Player player = event.getPlayer();

            UHCUtils.dropItem(block.getLocation(), XMaterial.GOLD_INGOT.parseItem());
            player.sendRichMessage(
                    Message.BLOCK_RUSH_FIRST.replace("<block>", block.getType().toString()));
        }
    }

    @Override
    public void onDisable() {
        minedBlocks.clear();
    }
}
