package me.lotiny.misty.hook;

import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.container.Autowired;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.mc.MCPlayer;
import lombok.Getter;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.team.TeamManager;
import me.lotiny.misty.hook.impl.apollo.ApolloHook;
import me.lotiny.misty.hook.impl.chunk.chunky.ChunkyHook;
import me.lotiny.misty.hook.impl.placeholderapi.PlaceholderAPIHook;
import me.lotiny.misty.hook.impl.placeholderapi.PlaceholderAPISupport;
import me.lotiny.misty.hook.impl.rank.LuckPermsHook;
import me.lotiny.misty.hook.impl.rank.RankHook;
import me.lotiny.misty.hook.impl.svc.SVCHook;
import me.lotiny.misty.manager.WorldManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@Getter
@InjectableComponent
public class PluginHookManager {

    @Autowired
    private static GameManager gameManager;

    @Autowired
    private static WorldManager worldManager;

    @Autowired
    private static TeamManager teamManager;

    private ApolloHook apolloHook;
    private PlaceholderAPISupport placeholderApi;
    private ChunkyHook chunkyHook;
    private SVCHook svcHook;
    private RankHook rankHook = RankHook.EMPTY;

    @PostInitialize
    public void onPostInit() {
        if (this.hasPlugin("LuckPerms")) {
            LuckPermsHook hook = new LuckPermsHook();
            hook.register();
            rankHook = hook;
        }

        if (this.hasPlugin("Apollo-Bukkit")) {
            ApolloHook hook = new ApolloHook();
            hook.register();
            apolloHook = hook;
        }

        if (this.hasPlugin("PlaceholderAPI")) {
            PlaceholderAPIHook hook = new PlaceholderAPIHook();
            hook.register();
            placeholderApi = hook;
        }

        if (this.hasPlugin("voicechat")) {
            SVCHook hook = new SVCHook(gameManager, teamManager);
            hook.register();
            svcHook = hook;
        }

        chunkyHook = new ChunkyHook(gameManager, worldManager);
        chunkyHook.register();
    }

    public String replace(Player player, String message) {
        String replaced = placeholderApi == null ? message : placeholderApi.replace(MCPlayer.from(player), message);
        return LegacyAdventureUtil.fromLegacy(replaced, '&');
    }

    private boolean hasPlugin(String plugin) {
        return Bukkit.getPluginManager().getPlugin(plugin) != null
                && Bukkit.getPluginManager().isPluginEnabled(plugin);
    }
}
