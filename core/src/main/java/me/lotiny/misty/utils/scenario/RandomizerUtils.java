package me.lotiny.misty.utils.scenario;

import com.cryptomorin.xseries.XEntityType;
import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.container.Autowired;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.util.ConditionUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.utils.ItemStackUtils;
import me.lotiny.misty.utils.LootTableHelper;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@InjectableComponent
@RequiredArgsConstructor
public class RandomizerUtils {

    @Autowired
    private static RandomizerUtils instance;

    private Set<ItemStack> available;
    private Map<XMaterial, Object> partneredBlock;
    private Map<EntityType, XMaterial> partneredEntity;

    @Getter
    private LootTableHelper lootTableHelper;

    public static RandomizerUtils get() {
        return instance;
    }

    @PostInitialize
    public void onPostInit() {
        available = new HashSet<>();
        partneredBlock = new ConcurrentHashMap<>();
        partneredEntity = new ConcurrentHashMap<>();
        registerPartner();
    }

    private void registerPartner() {
        for (XMaterial xMaterial : XMaterial.values()) {
            if (xMaterial.isSupported() && xMaterial.get().isItem()) {
                available.add(ItemStackUtils.of(xMaterial));
            }
        }

        List<ItemStack> remaining = new ArrayList<>();
        List<XMaterial> materials = new ArrayList<>(Arrays.asList(XMaterial.values()));
        Collections.shuffle(materials);

        lootTableHelper = new LootTableHelper();
        for (int i = 0; i < lootTableHelper.getLootTables().size(); i++) {
            XMaterial xMaterial = materials.removeFirst();
            if (!xMaterial.isSupported()) continue;

            Material material = xMaterial.get();
            if (material == null || !material.isBlock()) continue;

            partneredBlock.put(xMaterial, i);
        }

        for (XMaterial xMaterial : materials) {
            if (remaining.isEmpty()) {
                remaining.addAll(available);
                Collections.shuffle(remaining);
            }

            if (!xMaterial.isSupported()) continue;

            Material material = xMaterial.get();
            if (material == null || !material.isBlock()) continue;

            ItemStack item = remaining.removeFirst();
            partneredBlock.put(xMaterial, XMaterial.matchXMaterial(item));
        }

        for (XEntityType xEntityType : XEntityType.values()) {
            if (remaining.isEmpty()) {
                remaining.addAll(available);
                Collections.shuffle(remaining);
            }

            if (!xEntityType.isSupported() || xEntityType == XEntityType.PLAYER) {
                continue;
            }

            ItemStack item = remaining.removeFirst();
            partneredEntity.put(xEntityType.get(), XMaterial.matchXMaterial(item));
        }
    }

    public Object getDropItem(Block block) {
        return partneredBlock.get(XMaterial.matchXMaterial(block.getType()));
    }

    public ItemStack getDropItem(EntityType entityType) {
        XMaterial xMaterial = partneredEntity.get(entityType);
        Material material = xMaterial.get();
        ConditionUtils.notNull(material, "Failed to find a Partnered item with " + entityType.name());

        return ItemStackUtils.of(xMaterial);
    }
}
