package me.lotiny.misty.utils;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XTag;
import com.cryptomorin.xseries.profiles.PlayerProfiles;
import com.cryptomorin.xseries.profiles.builder.XSkull;
import com.cryptomorin.xseries.profiles.gameprofile.MojangGameProfile;
import com.cryptomorin.xseries.profiles.objects.ProfileInputType;
import com.cryptomorin.xseries.profiles.objects.Profileable;
import io.fairyproject.Fairy;
import io.fairyproject.bootstrap.bukkit.BukkitPlugin;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.mc.scheduler.MCSchedulers;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

@UtilityClass
public class Utilities {

    public void broadcast(String message) {
        Bukkit.getServer().sendRichMessage(LegacyAdventureUtil.fromLegacy(message, '&'));
    }

    public String getFormattedName(String string) {
        String[] words = string.split("_");
        StringBuilder formattedName = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                formattedName
                        .append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return formattedName.toString().trim();
    }

    public void stop(long delayTicks) {
        MCSchedulers.getGlobalScheduler()
                .schedule(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "stop"), delayTicks);
    }

    // GameRule constants moved to GameRules in 26.x; registry keys work on 1.21.11 and 26.x.
    @SuppressWarnings("unchecked")
    public void setGameRule(World world, String key, boolean value) {
        world.setGameRule((GameRule<Boolean>) Registry.GAME_RULE.getOrThrow(NamespacedKey.minecraft(key)), value);
    }

    public void disable() {
        MCSchedulers.getGlobalScheduler()
                .schedule(() -> Bukkit.getPluginManager().disablePlugin(BukkitPlugin.INSTANCE));
    }

    public int getFortuneDrop(XMaterial material, int fortuneLevel) {
        Random random = Fairy.random();

        if (XTag.REDSTONE_ORES.isTagged(material)) {
            int base = 4 + random.nextInt(2);
            if (fortuneLevel > 0) {
                base += random.nextInt(fortuneLevel + 2);
            }
            return base;
        }

        if (XTag.LAPIS_ORES.isTagged(material)) {
            int base = 4 + random.nextInt(5);
            if (fortuneLevel > 0) {
                base += random.nextInt(fortuneLevel + 2);
            }
            return base;
        }

        if (fortuneLevel <= 0) {
            return 1;
        }

        int extra = Math.max(0, random.nextInt(fortuneLevel + 2) - 1);
        return 1 + extra;
    }

    @SuppressWarnings("UnstableApiUsage")
    public ItemStack createSkull(String texture) {
        MojangGameProfile profile = PlayerProfiles.signXSeries(ProfileInputType.TEXTURE_URL.getProfile(texture));
        Profileable profileable = Profileable.of(profile.copy(), false);
        return XSkull.createItem().profile(profileable).apply();
    }
}
