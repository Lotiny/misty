package me.lotiny.misty.provider;

import com.github.retrooper.packetevents.util.ColorUtil;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.container.Autowired;
import io.fairyproject.container.DependsOn;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.mc.MCPlayer;
import io.fairyproject.mc.nametag.NameTag;
import io.fairyproject.mc.nametag.NameTagAdapter;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameState;
import me.lotiny.misty.api.scenario.ScenarioManager;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.ConfigManager;
import me.lotiny.misty.config.impl.MainConfig;
import me.lotiny.misty.hook.PluginHookManager;
import me.lotiny.misty.utils.UHCUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

@DependsOn(ConfigManager.class)
@InjectableComponent
public class NameTagProvider extends NameTagAdapter {

    @Autowired
    private static GameManager gameManager;

    @Autowired
    private static PluginHookManager pluginHookManager;

    @Autowired
    private static ScenarioManager scenarioManager;

    private String teamPrefix;
    private NamedTextColor spectatorColor;
    private NamedTextColor noCleanColor;
    private NamedTextColor doNotDisturbColor;
    private NamedTextColor friendlyColor;
    private NamedTextColor enemyColor;

    public NameTagProvider() {
        super("misty-nametag", 100);
    }

    @PostInitialize
    public void onPostInit() {
        MainConfig.NameTag nameTag = Config.getMainConfig().getNameTag();
        this.teamPrefix = nameTag.getTeamPrefix();
        this.spectatorColor = nameTag.getSpectator();
        this.noCleanColor = nameTag.getNoClean();
        this.doNotDisturbColor = nameTag.getDoNotDisturb();
        this.friendlyColor = nameTag.getFriendly();
        this.enemyColor = nameTag.getEnemy();
    }

    @Override
    public NameTag fetch(MCPlayer player, MCPlayer target) {
        if (player == null || target == null) {
            return NameTag.builder().build();
        }

        Player targetPlayer = target.as(Player.class);
        Player sourcePlayer = player.as(Player.class);
        boolean redVsBlue = scenarioManager.isEnabled("Red vs Blue");
        Team targetTeam = UHCUtils.getTeam(targetPlayer);

        NamedTextColor color = determineColor(sourcePlayer, targetPlayer, targetTeam, redVsBlue);
        Component prefix = Component.empty();

        boolean isTeamGame = gameManager.getGame().getSetting().getTeamSize() > 1;
        if (isTeamGame && targetTeam != null && !redVsBlue) {
            prefix = LegacyAdventureUtil.decode(teamPrefix.replace("<team>", String.valueOf(targetTeam.getId())));
        }

        return NameTag.builder().color(color).prefix(prefix).build();
    }

    private NamedTextColor determineColor(Player player, Player target, Team targetTeam, boolean redVsBlue) {
        if (!UHCUtils.isAlive(target.getUniqueId())) {
            return spectatorColor;
        }

        if (gameManager.getRegistry().getState() != GameState.INGAME) {
            String rankColor = pluginHookManager.getRankHook().getRankColor(target.getUniqueId());
            return fromCode(rankColor);
        }

        if (UHCUtils.hasNoClean(target)) {
            return noCleanColor;
        }

        if (redVsBlue) {
            return targetTeam.getId() == 0 ? NamedTextColor.RED : NamedTextColor.BLUE;
        }

        Team profileTeam = UHCUtils.getTeam(player);
        if (scenarioManager.isEnabled("Do Not Disturb")) {
            boolean targetInCombat = UHCUtils.isInCombat(targetTeam);
            if (targetInCombat
                    && (!UHCUtils.isInCombat(profileTeam) || UHCUtils.isCombatWith(targetTeam, profileTeam))) {
                return doNotDisturbColor;
            }
        }

        return targetTeam.isSame(profileTeam) ? friendlyColor : enemyColor;
    }

    private NamedTextColor fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }

        char c = Character.toLowerCase(code.charAt(code.length() - 1));

        String codes = "0123456789abcdef";
        int id = codes.indexOf(c);

        return ColorUtil.fromId(id);
    }
}
