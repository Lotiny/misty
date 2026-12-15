package me.lotiny.misty.config.impl;

import de.exlll.configlib.Configuration;
import lombok.Getter;
import me.lotiny.misty.config.BaseConfig;

@Getter
@Configuration
public final class MessageConfig extends BaseConfig {

    private String prefix = "<gray>[<#74D2ED><bold>UHC</bold><gray>]";

    private String setSpawn = "<prefix> <white>You’ve set this location as the <#74D2ED>Lobby Location<white>.";
    private String clearLag = "<prefix> <green>Successfully removed all entities in the <world> world.";
    private String wrongState = "<prefix> <red>You can’t do that in this state.";
    private String health = "<prefix> <#74D2ED><target><green>’s health: <red><health><dark_red>❤";

    private String loginDisallowWhitelist = "<red>The server is currently whitelisted.";
    private String loginDisallowScatter = "<red>Scatter is currently happening. Try again later!";
    private String loginDisallowEnd = "<red>The game has already ended.";

    private String configChanged =
            "<prefix> <#74D2ED><config><white> has been set to <#74D2ED><value><white> by <#74D2ED><player>";
    private String configChangedEnabled =
            "<prefix> <#74D2ED><config><white> has been <green>enabled <white>by <#74D2ED><player>";
    private String configChangedDisabled =
            "<prefix> <#74D2ED><config><white> has been <red>disabled <white>by <#74D2ED><player>";
    private String configEditName = "<prefix> <green>Changed this config name to <reset><name>";

    private String scheduleNoSchedule =
            "<prefix> <red>The countdown hasn’t been set yet. Use '/uhc schedule <time>' to set it.";
    private String scheduleCancel = "<prefix> <red>You’ve canceled the countdown.";
    private String scheduleAlreadySet =
            "<prefix> <red>The countdown is already running. Type '/uhc schedule cancel' to stop it.";
    private String scheduleSet = "<prefix> <white>You’ve set the countdown to <#74D2ED><time><white>.";
    private String scheduleMinimum = "<prefix> <red>The start time must be greater than 10 seconds.";

    private String hostAlreadyHaveHost =
            "<prefix> <white>The host for this game is already set to <#74D2ED><host><white>.";
    private String hostSetHost = "<prefix> <white>You’ve set <#74D2ED><target> <white>as the host.";
    private String hostRemoveHost = "<prefix> <red>You’ve removed <bold><target></bold> from being the host.";

    private String gracePeriodTime = "<prefix> <white>Grace Period end in <#74D2ED><time><white>.";
    private String finalHealTime = "<prefix> <white>Final Heal in <#74D2ED><time><white>.";
    private String rebootTime = "<prefix> <red>The server will shutdown in <dark_red><bold><time></bold><red>.";
    private String scatterTime = "<prefix> <white>Scattering starts in <#74D2ED><time><white>.";
    private String scatterFinished = "<prefix> <green>Finished scatter all players!";
    private String startTime = "<prefix> <white>The game starts in <#74D2ED><time><white>.";
    private String gameStarted = "<prefix> <white>The game has started. Good Luck!";

    private String lateScatterDisabled = "<prefix> <red>Late-scatter is currently disabled.";
    private String lateScatterCant = "<prefix> <red>You can’t late-scatter this player.";

    private String reScatterDone =
            "<prefix> <green>You’ve been re-scattered! You can use re-scatter <#74D2ED><amount> <green>more times.";
    private String reScatterCant = "<prefix> <red>You can no longer re-scatter.";
    private String reScatterLimited = "<prefix> <red>You have reached your re-scatter limit of <#74D2ED><amount><red>.";

    private String respawnDone = "<prefix> <#74D2ED><player> <white>has been respawned.";
    private String respawnCant = "<prefix> <red>This player can’t be respawned.";

    private String whitelistOn =
            "<prefix> <white>Whitelist has been turned <green>on <white>by <#74D2ED><player><white>.";
    private String whitelistOff =
            "<prefix> <white>Whitelist has been turned <red>off <white>by <#74D2ED><player><white>.";
    private String whitelistEmpty = "<prefix> <red>Nobody is whitelisted.";
    private String whitelistPlayerNotWhitelisted = "<prefix> <red><player> is not whitelisted.";
    private String whitelistPlayerAlreadyWhitelisted = "<prefix> <red><player> is already whitelisted.";
    private String whitelistAdd = "<prefix> <green>You’ve added <#74D2ED><player><green> to the whitelist.";
    private String whitelistRemove = "<prefix> <green>You’ve removed <#74D2ED><player><green> from the whitelist.";
    private String whitelistCancel = "<prefix> <red>You've cancelled adding a player to the whitelist.";
    private String whitelistNameNotValid = "<prefix> <red>This player name doesn't valid";

    private String borderForceShrinkInvalid = "<prefix> <red>You can't set the force-shrink border to this size.";
    private String borderForceShrinkShrunk =
            "<prefix> <green>You have force-shrunk the border to <#74D2ED><size><green>.";
    private String borderShrinkingTime =
            "<gray>[<#74D2ED><bold>Border</bold><gray>] <white>The border will shrink to <#74D2ED><size> <white>in <#74D2ED><time><white>.";
    private String borderShrunk =
            "<gray>[<#74D2ED><bold>Border</bold><gray>] <white>The border has shrunk to <#74D2ED><size><white>.";

    private String teamNotFound = "<red>Team not found.";
    private String teamNotInTeam = "<red>This player is not in a team!";
    private String teamInviteCant = "<red>That player already has a team or is already in your team!";
    private String teamInviteSend = "<white>You've invited <#74D2ED><invited><white> to join your team.";
    private String teamInviteReceived = "<white>You have been invited to join <#74D2ED><inviter><white>'s team.";
    private String teamInviteAlreadySend = "<red>You have already sent an invitation to this player.";
    private String teamJoinFailed =
            "<red>Joining the team failed, either the invite expired or the player doesn't have a team.";
    private String teamDisabled = "<red>Teams are not enabled or this feature has been turned off.";
    private String teamFull = "<red>The team is already full!";
    private String teamAlreadyInTeam = "<white>You are already in a team.";
    private String teamCreate = "<green>You have created a team.";
    private String teamRandomEnabled = "<green>You have enabled random teammates.";
    private String teamRandomDisabled = "<red>You have disabled random teammates.";
    private String teamMemberJoined = "<#74D2ED><player> <green>has joined the team!";
    private String teamMemberLeft = "<#74D2ED><player> <white>has left the team.";
    private String teamSendCoords =
            "<gray>[<#74D2ED>Coords<gray>] <#74D2ED><player><white>'s coordinates: <gray>(<#74D2ED><x>, <y>, <z><gray>)";
    private String teamToggleTeamChatEnabled = "<white>You have<green> enabled<white> team chat.";
    private String teamToggleTeamChatDisabled = "<white>You have<red> disabled<white> team chat.";

    private String practiceDisabled =
            "<prefix> <white>Practice has been <red>disabled <white>by <#74D2ED><player><white>.";
    private String practiceEnabled =
            "<prefix> <white>Practice has been <green>enabled <white>by <#74D2ED><player><white>.";
    private String practiceFull = "<prefix> <red>Failed to join practice — the arena is full!";
    private String practiceSetMaxPlayers =
            "<prefix> <white>You have updated the practice max players to <#74D2ED><amount><white>.";
    private String practiceSetKit = "<prefix> <white>You have updated the practice kit to your inventory contents.";
    private String practiceSetLocation = "<prefix> <white>You have set the practice location to your current position.";
    private String practiceIsDisabled = "<prefix> <red>Practice is currently disabled.";

    private String hologramCreate = "<prefix> <type> <white>hologram has been created.";
    private String hologramDelete = "<prefix> <type> <white>hologram has been deleted.";

    private String chatDisabled = "<prefix> <red>You cannot chat right now — chat is disabled.";
    private String chatMute = "<prefix> <red>Chat is now muted.";
    private String chatAlreadyMute = "<prefix> <red>Chat is already muted.";
    private String chatUnmute = "<prefix> <green>Chat is now unmuted.";
    private String chatAlreadyUnmute = "<prefix> <green>Chat is already unmuted.";

    private String dataDecreased =
            "<#74D2ED><player><white>'s <#74D2ED><data> <white>data has decreased by <#74D2ED><amount><white>.";
    private String dataIncreased =
            "<#74D2ED><player><white>'s <#74D2ED><data> <white>data has increased by <#74D2ED><amount><white>.";
    private String dataSet =
            "<#74D2ED><player><white>'s <#74D2ED><data> <white>data has been set to <#74D2ED><amount><white>.";
    private String dataReset = "<#74D2ED><player><white>'s data has been reset.";

    private String bedBombDisabled = "<prefix> <red>Bed Bomb is currently disabled.";

    private String scenarioEnabled =
            "<gray>[<gold><bold>Scenario</bold><gray>] <#74D2ED><scenario> <white>has been <green>enabled <white>by <#74D2ED><player><white>.";
    private String scenarioDisabled =
            "<gray>[<gold><bold>Scenario</bold><gray>] <#74D2ED><scenario> <white>has been <red>disabled <white>by <#74D2ED><player><white>.";
    private String scenarioNotEnabled = "<prefix> <#74D2ED><scenario><red> is not enabled.";
    private String scenarioBlockAction = "<prefix> <red>You cannot do this while '<scenario>' is enabled.";

    private String loveAtFirstSightTeamWith =
            "<gray>[<light_purple>LAFS<gray>] <green>You are now teamed with <#74D2ED><player><green>!";
    private String loveAtFirstSightAlreadyHaveTeam =
            "<gray>[<light_purple>LAFS<gray>] <red>That player already has a teammate.";

    private String ultraParanoidBroadcast =
            "<gray>[<gold>Ultra-Paranoid<gray>] <#74D2ED><player> <white>has mined <#74D2ED><block> <white>at <#74D2ED>(<x>, <y>, <z>)";

    private String timebombExplode = "<gray>[<red>Timebomb<gray>] <white><player>'s corpse has exploded.";

    private String safelootLocked = "<gray>[<aqua>Safeloot<gray>] <red>This chest is locked!";

    private String blockRushFirst =
            "<gray>[<yellow>Block-Rush<gray>] <green>You are the first person to mine <#74D2ED><block><green>!";

    private String betterEnchantUsed = "<red>Enchant removed!";

    private String doNotDisturbNotLinkedTo = "<gray>[<light_purple>DnD<gray>] <red>You are not linked to this team.";
    private String doNotDisturbLinkedWith =
            "<gray>[<light_purple>DnD<gray>] <white>You are now linked with <#74D2ED><linked><white>.";
    private String doNotDisturbUnlinkedWith =
            "<gray>[<light_purple>DnD<gray>] <white>You are now unlinked from <#74D2ED><linked><white>.";

    private String rvbResetCaptains = "<prefix> <red>Team captains have been reset.";
    private String rvbAssignCaptainRed =
            "<prefix> <green>Assigned <#74D2ED><player><green> as the <red>RED<green> captain.";
    private String rvbAssignCaptainBlue =
            "<prefix> <green>Assigned <#74D2ED><player><green> as the <blue>BLUE<green> captain.";
    private String rvbAlreadyHaveCaptainRed = "<prefix> <red>RED <green>team already has a captain.";
    private String rvbAlreadyHaveCaptainBlue = "<prefix> <blue>BLUE <green>team already has a captain.";

    private String batsLucky = "<green>The bat has dropped the Golden Apple!";
    private String batsUnlucky = "<red>Unlucky for you, you have died by killing the bat.";

    private String arcaneArchivesDrop =
            "<green>You have received <#74D2ED>1x<item><green> from mining Lapis Lazuli Ore.";

    private String forbiddenAlchemyDrop = "<green>You have received <#74D2ED>1x<item><green> from mining Redstone Ore.";

    private String noCleanApplied = "<green>You are now protected by No-Clean for 20 seconds.";
    private String noCleanExpired = "<red>You are no longer protected by No-Clean!";
    private String noCleanProtected = "<red>This player is protected by No-Clean.";

    private String webLimitReached =
            "<red>You have too many webs in your inventory! They have been removed to the limit of 8.";

    private String entropyLevel = "<gray>[<#74D2ED>Entropy<gray>] <red>You’ve lost 1 level.";
    private String entropyDead = "<gray>[<#74D2ED>Entropy<gray>] <red>You died because you had no levels left.";

    private String chumpCharityBroadcast =
            "<gray>[<#74D2ED>Chump-Charity<gray>] <#74D2ED><player> <green>has been healed by the Chump Charity scenario!";
    private String chumpCharityPlayer = "<gray>[<#74D2ED>Chump-Charity<gray>] <white>You’ve been healed!";

    private String playerSwapPlayer =
            "<gray>[<green>Player-Swap<gray>] <white>You were chosen to swap locations with <#74D2ED><player><white>.";
    private String playerSwapBroadcast =
            "<gray>[<green>Player-Swap<gray>] <#74D2ED><player1> <white>and <#74D2ED><player2> <white>have swapped locations!";
}
