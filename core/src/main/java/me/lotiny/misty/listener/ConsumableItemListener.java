package me.lotiny.misty.listener;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.events.BukkitEventFilter;
import io.fairyproject.bukkit.events.BukkitEventNode;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.container.PreDestroy;
import io.fairyproject.event.EventNode;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.utils.GoldenHead;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

// Golden/player heads are consumable via Paper's CONSUMABLE component; stop them being placed.
@InjectableComponent
@RequiredArgsConstructor
public class ConsumableItemListener {

    private final BukkitEventNode globalNode;

    private EventNode<Event> eventNode;

    @PostInitialize
    public void onPostInit() {
        this.eventNode = EventNode.type("consumable-item-listeners", BukkitEventFilter.ALL);
        eventNode.addListener(BlockPlaceEvent.class, event -> {
            if (event.isCancelled()) {
                return;
            }

            ItemStack item = event.getItemInHand();
            if (GoldenHead.isGoldenHead(item) || XMaterial.PLAYER_HEAD.isSimilar(item)) {
                event.setCancelled(true);
            }
        });

        globalNode.addChild(eventNode);
    }

    @PreDestroy
    public void onPreDestroy() {
        globalNode.removeChild(eventNode);
    }
}
