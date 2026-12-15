package me.lotiny.misty.provider;

import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.mc.MCPlayer;
import io.fairyproject.sidebar.SidebarLine;
import io.fairyproject.sidebar.SidebarProvider;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.api.scenario.ScenarioManager;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.impl.ScoreboardConfig;
import me.lotiny.misty.hook.PluginHookManager;
import me.lotiny.misty.utils.UHCUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@InjectableComponent
@RequiredArgsConstructor
public class ScoreboardProvider extends PlaceholderProvider implements SidebarProvider {

    private static final SidebarLine NO_SCENARIOS_LINE =
            SidebarLine.of(LegacyAdventureUtil.decode("<white>- <red>None"));

    private final GameManager gameManager;
    private final ScenarioManager scenarioManager;
    private final PluginHookManager pluginHookManager;

    private String cachedTitleRaw;
    private Component cachedTitle;

    @Override
    public @Nullable Component getTitle(@NotNull MCPlayer mcPlayer) {
        String rawTitle = Config.getScoreboardConfig().getScoreboard().getTitle();
        if (cachedTitle == null || !rawTitle.equals(cachedTitleRaw)) {
            cachedTitleRaw = rawTitle;
            cachedTitle = LegacyAdventureUtil.decode(rawTitle);
        }
        return cachedTitle;
    }

    @Override
    public @Nullable List<SidebarLine> getLines(@NotNull MCPlayer mcPlayer) {
        List<String> lines = getScoreboardLines();
        List<SidebarLine> sidebarLines = new ArrayList<>(lines.size());

        TagResolver resolver = tagResolver(mcPlayer);
        Player player = mcPlayer.as(Player.class);
        Team team = UHCUtils.getTeam(player);
        boolean hasStartTask = gameManager.getRegistry().getStartTask() != null;
        boolean noCleanActive = scenarioManager.isEnabled("No Clean") && UHCUtils.hasNoClean(player);
        boolean dndActive = scenarioManager.isEnabled("Do Not Disturb") && team != null && UHCUtils.isInCombat(team);

        for (String line : lines) {
            if (line.equals("<start_timer>") && !hasStartTask) continue;

            if (line.equals("<no_clean>") && !noCleanActive) continue;

            if (line.equals("<dnd>") && !dndActive) continue;

            if (line.equals("<scenarios>")) {
                List<Scenario> enabledScenarios = scenarioManager.getEnabledScenarios();
                if (enabledScenarios.isEmpty()) {
                    sidebarLines.add(NO_SCENARIOS_LINE);
                } else {
                    int maxLines = 2;
                    int more = Math.max(0, enabledScenarios.size() - maxLines);

                    for (int i = 0; i < Math.min(maxLines, enabledScenarios.size()); i++) {
                        String scenarioLine =
                                "<white>- <#74D2ED>" + enabledScenarios.get(i).getName();
                        sidebarLines.add(SidebarLine.of(LegacyAdventureUtil.decode(scenarioLine)));
                    }

                    if (more > 0) {
                        sidebarLines.add(SidebarLine.of(LegacyAdventureUtil.decode("<white>- " + more + " more...")));
                    }
                }
                continue;
            }

            sidebarLines.add(SidebarLine.of(decode(mcPlayer, line, resolver)));
        }

        return sidebarLines;
    }

    private List<String> getScoreboardLines() {
        ScoreboardConfig config = Config.getScoreboardConfig();
        if (!pluginHookManager.getChunkyHook().isCompleted()) {
            return config.getScoreboard().getLoadChunk();
        }
        return switch (gameManager.getRegistry().getState()) {
            case LOBBY -> config.getScoreboard().getLobby();
            case SCATTERING -> config.getScoreboard().getScatter();
            case ENDING -> config.getScoreboard().getEnd();
            case INGAME ->
                gameManager.getGame().getSetting().getTeamSize() > 1
                        ? config.getScoreboard().getGameTeam()
                        : config.getScoreboard().getGameFFA();
        };
    }
}
