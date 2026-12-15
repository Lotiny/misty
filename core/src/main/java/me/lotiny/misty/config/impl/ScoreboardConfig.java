package me.lotiny.misty.config.impl;

import de.exlll.configlib.Configuration;
import lombok.Getter;
import me.lotiny.misty.config.BaseConfig;

import java.util.List;

@Getter
@Configuration
public final class ScoreboardConfig extends BaseConfig {

    private Scoreboard scoreboard = new Scoreboard();

    @Getter
    @Configuration
    public static class Scoreboard {

        private String title = "<gradient:#74D2ED:#8B5CF6><b>Misty UHC</b></gradient>";
        private Placeholder placeholder = new Placeholder();
        private List<String> loadChunk = List.of(
                "<gray><st>------------------",
                "<#74D2ED>Chunks Loading...",
                " ",
                "<white>World<gray>: <#74D2ED><world>",
                "<white>Total Chunks<gray>: <#74D2ED><chunks>",
                "<white>Progress<gray>: <#74D2ED><progress>%",
                "<gray><st>------------------");
        private List<String> lobby = List.of(
                "<gray><st>------------------",
                "<white>Players<gray>: <#74D2ED><players>",
                "<white>Type<gray>: <#74D2ED><game_type>",
                "<start_timer>",
                " ",
                "<white>Scenarios:",
                "<scenarios>",
                "<gray><st>------------------");
        private List<String> scatter = List.of(
                "<gray><st>------------------",
                "<white>Players<gray>: <#74D2ED><players>",
                "<white>Type<gray>: <#74D2ED><game_type>",
                " ",
                "<white>Scatter<gray>: <#74D2ED><scatter_percentage>",
                "<gray><st>------------------");
        private List<String> gameFFA = List.of(
                "<gray><st>------------------",
                "<white>Game Time<gray>: <#74D2ED><game_timer>",
                "<white>Players<gray>: <#74D2ED><players>/<total_players>",
                "<white>Kills<gray>: <#74D2ED><kills>",
                "<white>Border<gray>: <#74D2ED><border> <gray>(<red><shrink_in><gray>)",
                "<dnd>",
                "<no_clean>",
                "<gray><st>------------------");
        private List<String> gameTeam = List.of(
                "<gray><st>------------------",
                "<white>Game Time<gray>: <#74D2ED><game_timer>",
                "<white>Players<gray>: <#74D2ED><players>/<total_players>",
                "<white>Kills<gray>: <#74D2ED><kills>",
                "<white>Team Kills<gray>: <#74D2ED><team_kills>",
                "<white>Border<gray>: <#74D2ED><border> <gray>(<red><shrink_in><gray>)",
                "<dnd>",
                "<no_clean>",
                "<gray><st>------------------");
        private List<String> end = List.of(
                "<gray><st>------------------",
                "<white>Game Time<gray>: <#74D2ED><game_time>",
                " ",
                "<red>Reboot in <dark_red><b><reboot_time>",
                "<gray><st>------------------");
    }

    @Getter
    @Configuration
    public static class Placeholder {

        private String startTime = "<white>Start in <#74D2ED><time>";
        private String noClean = "<white>No Clean<gray>: <#74D2ED><time>s";
        private String doNotDisturb = "<white>DnD<gray>: <#74D2ED><time>s";
    }
}
