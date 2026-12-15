package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XBlock;
import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import me.lotiny.misty.api.event.PlayerScatterEvent;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.utils.ItemStackUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CompanionBenchScenario extends Scenario {

    private final Map<UUID, String> workBenchLocation = new HashMap<>();

    @Override
    public String getName() {
        return "Companion Bench";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.CRAFTING_TABLE)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore(
                        "&7You will get a Crafting Table at the game start",
                        "&7you cannot craft another crafting table or use",
                        "&7other crafting table.")
                .build();
    }

    @EventHandler
    public void handleCraftItem(PrepareItemCraftEvent event) {
        ItemStack item = event.getInventory().getResult();
        if (item == null || item.getType() != XMaterial.CRAFTING_TABLE.get()) return;

        event.getInventory().setResult(XMaterial.OAK_LOG.parseItem());
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerPlaceBlock(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (block.getType() != XMaterial.CRAFTING_TABLE.get()) return;

        this.workBenchLocation.put(player.getUniqueId(), block.getLocation().toString());
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        ItemStack item = event.getItem().getItemStack();

        if (item.getType() != XMaterial.CRAFTING_TABLE.get()) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBreakBlock(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        PlayerInventory inventory = player.getInventory();

        if (block.getType() != XMaterial.CRAFTING_TABLE.get()) return;

        String ownedLocation = this.workBenchLocation.get(player.getUniqueId());
        if (ownedLocation == null) {
            event.setCancelled(true);
            return;
        }

        if (!ownedLocation.equals(block.getLocation().toString())) {
            event.setCancelled(true);
            player.sendRichMessage("<red>You can't break Crafting Table that isn't your own.");
            return;
        }

        if (inventory.firstEmpty() == -1) {
            event.setCancelled(true);
            player.sendRichMessage("<red>Your inventory is full!");
            return;
        }

        event.setCancelled(true);
        this.workBenchLocation.remove(player.getUniqueId());
        block.setType(Material.AIR);
        inventory.addItem(ItemStackUtils.of(XMaterial.CRAFTING_TABLE));
        XSound.ENTITY_EXPERIENCE_ORB_PICKUP.play(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (event.getItemDrop().getItemStack().getType() != XMaterial.CRAFTING_TABLE.get()) return;

        event.setCancelled(true);
        player.sendRichMessage("<red>You can't drop your Crafting Table.");
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            Block block = event.getClickedBlock();
            if (block == null) return;

            if (XBlock.isSimilar(block, XMaterial.CRAFTING_TABLE)) {
                String ownedLocation = this.workBenchLocation.get(player.getUniqueId());
                if (ownedLocation == null
                        || !ownedLocation.equals(block.getLocation().toString())) {
                    event.setCancelled(true);
                    player.sendRichMessage("<red>You can't use other Crafting Table.");
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();
        if (XMaterial.CRAFTING_TABLE.isSimilar(item.getItemStack())) {
            item.remove();
        }
    }

    @EventHandler
    public void handlePlayerQuit(PlayerQuitEvent event) {
        this.workBenchLocation.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void onDisable() {
        this.workBenchLocation.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(PlayerScatterEvent event) {
        Player player = event.getPlayer();

        player.getInventory().addItem(ItemStackUtils.of(XMaterial.CRAFTING_TABLE));
    }
}
