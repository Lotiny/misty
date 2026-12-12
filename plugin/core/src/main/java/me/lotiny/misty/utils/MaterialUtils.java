package me.lotiny.misty.utils;

import com.cryptomorin.xseries.XMaterial;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.block.Block;

@UtilityClass
public class MaterialUtils {

    public boolean isFlower(Block block) {
        return match(block, XMaterial.POPPY)
                || match(block, XMaterial.BLUE_ORCHID)
                || match(block, XMaterial.ALLIUM)
                || match(block, XMaterial.AZURE_BLUET)
                || match(block, XMaterial.RED_TULIP)
                || match(block, XMaterial.ORANGE_TULIP)
                || match(block, XMaterial.WHITE_TULIP)
                || match(block, XMaterial.PINK_TULIP)
                || match(block, XMaterial.OXEYE_DAISY)
                || match(block, XMaterial.DANDELION)
                || match(block, XMaterial.CORNFLOWER)
                || match(block, XMaterial.SUNFLOWER)
                || match(block, XMaterial.LILAC)
                || match(block, XMaterial.ROSE_BUSH)
                || match(block, XMaterial.PEONY)
                || match(block, XMaterial.LILY_OF_THE_VALLEY)
                || match(block, XMaterial.TORCHFLOWER)
                || match(block, XMaterial.CLOSED_EYEBLOSSOM)
                || match(block, XMaterial.OPEN_EYEBLOSSOM)
                || match(block, XMaterial.WITHER_ROSE)
                || match(block, XMaterial.PITCHER_PLANT);
    }

    public boolean isDoublePlant(Block block) {
        return match(block, XMaterial.SUNFLOWER)
                || match(block, XMaterial.LILAC)
                || match(block, XMaterial.ROSE_BUSH)
                || match(block, XMaterial.PEONY)
                || match(block, XMaterial.TALL_GRASS)
                || match(block, XMaterial.LARGE_FERN)
                || match(block, XMaterial.PITCHER_PLANT);
    }

    public Material getMaterial(XMaterial xMaterial) {
        if (xMaterial.isSupported()) {
            return xMaterial.get();
        }

        return Material.REDSTONE_BLOCK;
    }

    public boolean match(Block block, XMaterial xMaterial) {
        if (!xMaterial.isSupported()) {
            return false;
        }

        return ItemStackUtils.of(block).isSimilar(ItemStackUtils.of(xMaterial));
    }
}
