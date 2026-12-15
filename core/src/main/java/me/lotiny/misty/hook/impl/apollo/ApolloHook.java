package me.lotiny.misty.hook.impl.apollo;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.team.TeamMember;
import com.lunarclient.apollo.module.team.TeamModule;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.hook.PluginHook;
import me.lotiny.misty.utils.PaperAdventure;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ApolloHook implements PluginHook {

    private TeamModule teamModule;

    @Override
    public void register() {
        this.teamModule = Apollo.getModuleManager().getModule(TeamModule.class);

        log.info("Hooked 'Apollo' for LunarClient support.");
    }

    public void refreshTeam(Team team) {
        List<TeamMember> teammates = team.getMembers(true).stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .map(PaperAdventure::createApolloTeamMember)
                .collect(Collectors.toList());

        team.getMembers(true)
                .forEach(uuid -> Apollo.getPlayerManager()
                        .getPlayer(uuid)
                        .ifPresent(apolloPlayer -> teamModule.updateTeamMembers(apolloPlayer, teammates)));
    }
}
