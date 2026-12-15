package me.lotiny.misty.hook.impl.rank;

import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.hook.PluginHook;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

@Slf4j
public class LuckPermsHook implements PluginHook, RankHook {

    private LuckPerms luckPerms;

    @Override
    public void register() {
        this.luckPerms = Bukkit.getServicesManager().load(LuckPerms.class);

        if (this.luckPerms != null) {
            log.info("Hooked 'LuckPerms' for Rank support.");
        }
    }

    @Override
    public String getRankPrefix(UUID uuid) {
        CachedMetaData metaData = getMetaData(uuid);
        return metaData == null ? "" : Objects.requireNonNullElse(metaData.getPrefix(), "");
    }

    @Override
    public String getRankSuffix(UUID uuid) {
        CachedMetaData metaData = getMetaData(uuid);
        return metaData == null ? "" : Objects.requireNonNullElse(metaData.getSuffix(), "");
    }

    @Override
    public String getRankColor(UUID uuid) {
        CachedMetaData metaData = getMetaData(uuid);
        if (metaData == null) {
            return "";
        }

        return Objects.requireNonNullElse(metaData.getMetaValue("color"), "");
    }

    private @Nullable CachedMetaData getMetaData(UUID uuid) {
        if (this.luckPerms == null) {
            return null;
        }

        User user = this.luckPerms.getUserManager().getUser(uuid);
        if (user == null) {
            return null;
        }

        return user.getCachedData().getMetaData();
    }
}
