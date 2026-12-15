package me.lotiny.misty.config.impl;

import de.exlll.configlib.Configuration;
import lombok.Getter;
import me.lotiny.misty.config.BaseConfig;

@Getter
@Configuration
public final class MessageConfig extends BaseConfig {

    private String prefix = "<gray>[<aqua><bold>UHC</bold><gray>]";

    private String setSpawn = "<prefix> <white>You’ve set this location as the <aqua>Lobby Location<white>.";
    private String clearLag = "<prefix> <green>Successfully removed all entities in the <world> world.";
    private String wrongState = "<prefix> <red>You can’t do that in this state.";
    private String health = "<prefix> <aqua><target><green>’s health: <red><health><dark_red>❤";

    private String loginDisallowWhitelist = "<red>The server is currently whitelisted.";
    private String loginDisallowScatter = "<red>Scatter is currently happening. Try again later!";
    private String loginDisallowEnd = "<red>The game has already ended.";

    private String configChanged =
            "<prefix> <aqua><config><yellow> has been set to <aqua><value><yellow> by <aqua><player>";
    private String configChangedEnabled =
            "<prefix> <aqua><config><yellow> has been <green>enabled <yellow>by <aqua><player>";
    private String configChangedDisabled =
            "<prefix> <aqua><config><yellow> has been <red>disabled <yellow>by <aqua><player>";
    private String configEditName = "<prefix> <green>Changed this config name to <reset><name>";

    private String scheduleNoSchedule =
            "<prefix> <red>The countdown hasn’t been set yet. Use '/uhc schedule <time>' to set it.";
    private String scheduleCancel = "<prefix> <red>You’ve canceled the countdown.";
    private String scheduleAlreadySet =
            "<prefix> <red>The countdown is already running. Type '/uhc schedule cancel' to stop it.";
    private String scheduleSet = "<prefix> <yellow>You’ve set the countdown to <aqua><time><yellow>.";
    private String scheduleMinimum = "<prefix> <red>The start time must be greater than 10 seconds.";

    private String hostAlreadyHaveHost =
            "<prefix> <yellow>The host for this game is already set to <aqua><host><yellow>.";
    private String hostSetHost = "<prefix> <yellow>You’ve set <aqua><target> <yellow>as the host.";
    private String hostRemoveHost = "<prefix> <red>You’ve removed <bold><target></bold> from being the host.";

    private String gracePeriodTime = "<prefix> <white>Grace Period end in <aqua><time><white>.";
    private String finalHealTime = "<prefix> <white>Final Heal in <aqua><time><white>.";
    private String rebootTime = "<prefix> <red>The server will shutdown in <dark_red><bold><time></bold><red>.";
    private String scatterTime = "<prefix> <yellow>Scattering starts in <aqua><time><yellow>.";
    private String scatterFinished = "<prefix> <green>Finished scatter all players!";
    private String startTime = "<prefix> <yellow>The game starts in <aqua><time><yellow>.";
    private String gameStarted = "<prefix> <yellow>The game has started. Good Luck!";

    private String lateScatterDisabled = "<prefix> <red>Late-scatter is currently disabled.";
    private String lateScatterCant = "<prefix> <red>You can’t late-scatter this player.";

    private String reScatterDone =
            "<prefix> <green>You’ve been re-scattered! You can use re-scatter <aqua><amount> <green>more times.";
    private String reScatterCant = "<prefix> <red>You can no longer re-scatter.";
    private String reScatterLimited = "<prefix> <red>You have reached your re-scatter limit of <aqua><amount><red>.";

    private String respawnDone = "<prefix> <aqua><player> <yellow>has been respawned.";
    private String respawnCant = "<prefix> <red>This player can’t be respawned.";

    private String whitelistOn =
            "<prefix> <yellow>Whitelist has been turned <green>on <yellow>by <aqua><player><yellow>.";
    private String whitelistOff =
            "<prefix> <yellow>Whitelist has been turned <red>off <yellow>by <aqua><player><yellow>.";
    private String whitelistEmpty = "<prefix> <red>Nobody is whitelisted.";
    private String whitelistPlayerNotWhitelisted = "<prefix> <red><player> is not whitelisted.";
    private String whitelistPlayerAlreadyWhitelisted = "<prefix> <red><player> is already whitelisted.";
    private String whitelistAdd = "<prefix> <green>You’ve added <aqua><player><green> to the whitelist.";
    private String whitelistRemove = "<prefix> <green>You’ve removed <aqua><player><green> from the whitelist.";
    private String whitelistCancel = "<prefix> <red>You've cancelled adding a player to the whitelist.";
    private String whitelistNameNotValid = "<prefix> <red>This player name doesn't valid";

    private String borderForceShrinkInvalid = "<prefix> <red>You can't set the force-shrink border to this size.";
    private String borderForceShrinkShrunk = "<prefix> <green>You have force-shrunk the border to <aqua><size><green>.";
    private String borderShrinkingTime =
            "<gray>[<aqua><bold>Border</bold><gray>] <white>The border will shrink to <aqua><size> <white>in <aqua><time><white>.";
    private String borderShrunk =
            "<gray>[<aqua><bold>Border</bold><gray>] <white>The border has shrunk to <aqua><size><white>.";

    private String teamNotFound = "<red>Team not found.";
    private String teamNotInTeam = "<red>This player is not in a team!";
    private String teamInviteCant = "<red>That player already has a team or is already in your team!";
    private String teamInviteSend = "<yellow>You've invited <aqua><invited><yellow> to join your team.";
    private String teamInviteReceived = "<yellow>You have been invited to join <aqua><inviter><yellow>'s team.";
    private String teamInviteAlreadySend = "<red>You have already sent an invitation to this player.";
    private String teamJoinFailed =
            "<red>Joining the team failed, either the invite expired or the player doesn't have a team.";
    private String teamDisabled = "<red>Teams are not enabled or this feature has been turned off.";
    private String teamFull = "<red>The team is already full!";
    private String teamAlreadyInTeam = "<yellow>You are already in a team.";
    private String teamCreate = "<green>You have created a team.";
    private String teamRandomEnabled = "<green>You have enabled random teammates.";
    private String teamRandomDisabled = "<red>You have disabled random teammates.";
    private String teamMemberJoined = "<aqua><player> <green>has joined the team!";
    private String teamMemberLeft = "<aqua><player> <yellow>has left the team.";
    private String teamSendCoords =
            "<gray>[<aqua>Coords<gray>] <aqua><player><yellow>'s coordinates: <gray>(<aqua><x>, <y>, <z><gray>)";
    private String teamToggleTeamChatEnabled = "<yellow>You have<green> enabled<yellow> team chat.";
    private String teamToggleTeamChatDisabled = "<yellow>You have<red> disabled<yellow> team chat.";

    private String practiceDisabled =
            "<prefix> <yellow>Practice has been <red>disabled <yellow>by <aqua><player><yellow>.";
    private String practiceEnabled =
            "<prefix> <yellow>Practice has been <green>enabled <yellow>by <aqua><player><yellow>.";
    private String practiceFull = "<prefix> <red>Failed to join practice — the arena is full!";
    private String practiceSetMaxPlayers =
            "<prefix> <yellow>You have updated the practice max players to <aqua><amount><yellow>.";
    private String practiceSetKit = "<prefix> <yellow>You have updated the practice kit to your inventory contents.";
    private String practiceSetLocation =
            "<prefix> <yellow>You have set the practice location to your current position.";
    private String practiceIsDisabled = "<prefix> <red>Practice is currently disabled.";

    private String hologramCreate = "<prefix> <type> <yellow>hologram has been created.";
    private String hologramDelete = "<prefix> <type> <yellow>hologram has been deleted.";

    private String chatDisabled = "<prefix> <red>You cannot chat right now — chat is disabled.";
    private String chatMute = "<prefix> <red>Chat is now muted.";
    private String chatAlreadyMute = "<prefix> <red>Chat is already muted.";
    private String chatUnmute = "<prefix> <green>Chat is now unmuted.";
    private String chatAlreadyUnmute = "<prefix> <green>Chat is already unmuted.";

    private String dataDecreased =
            "<aqua><player><yellow>'s <aqua><data> <yellow>data has decreased by <aqua><amount><yellow>.";
    private String dataIncreased =
            "<aqua><player><yellow>'s <aqua><data> <yellow>data has increased by <aqua><amount><yellow>.";
    private String dataSet =
            "<aqua><player><yellow>'s <aqua><data> <yellow>data has been set to <aqua><amount><yellow>.";
    private String dataReset = "<aqua><player><yellow>'s data has been reset.";

    private String bedBombDisabled = "<prefix> <red>Bed Bomb is currently disabled.";

    private String scenarioEnabled =
            "<gray>[<gold><bold>Scenario</bold><gray>] <aqua><scenario> <yellow>has been <green>enabled <yellow>by <aqua><player><yellow>.";
    private String scenarioDisabled =
            "<gray>[<gold><bold>Scenario</bold><gray>] <aqua><scenario> <yellow>has been <red>disabled <yellow>by <aqua><player><yellow>.";
    private String scenarioNotEnabled = "<prefix> <aqua><scenario><red> is not enabled.";
    private String scenarioBlockAction = "<prefix> <red>You cannot do this while '<scenario>' is enabled.";

    private String loveAtFirstSightTeamWith =
            "<gray>[<light_purple>LAFS<gray>] <green>You are now teamed with <aqua><player><green>!";
    private String loveAtFirstSightAlreadyHaveTeam =
            "<gray>[<light_purple>LAFS<gray>] <red>That player already has a teammate.";

    private String ultraParanoidBroadcast =
            "<gray>[<gold>Ultra-Paranoid<gray>] <aqua><player> <yellow>has mined <aqua><block> <yellow>at <aqua>(<x>, <y>, <z>)";

    private String timebombExplode = "<gray>[<gold>Timebomb<gray>] <white><player>'s corpse has exploded.";

    private String safelootLocked = "<gray>[<blue>Safeloot<gray>] <red>This chest is locked!";

    private String blockRushFirst =
            "<gray>[<yellow>Block-Rush<gray>] <green>You are the first person to mine <aqua><block><green>!";

    private String betterEnchantUsed = "<red>Enchant removed!";

    private String doNotDisturbNotLinkedTo = "<gray>[<light_purple>DnD<gray>] <red>You are not linked to this team.";
    private String doNotDisturbLinkedWith =
            "<gray>[<light_purple>DnD<gray>] <yellow>You are now linked with <aqua><linked><yellow>.";
    private String doNotDisturbUnlinkedWith =
            "<gray>[<light_purple>DnD<gray>] <yellow>You are now unlinked from <aqua><linked><yellow>.";

    private String rvbResetCaptains = "<prefix> <red>Team captains have been reset.";
    private String rvbAssignCaptainRed =
            "<prefix> <green>Assigned <aqua><player><green> as the <red>RED<green> captain.";
    private String rvbAssignCaptainBlue =
            "<prefix> <green>Assigned <aqua><player><green> as the <blue>BLUE<green> captain.";
    private String rvbAlreadyHaveCaptainRed = "<prefix> <red>RED <green>team already has a captain.";
    private String rvbAlreadyHaveCaptainBlue = "<prefix> <blue>BLUE <green>team already has a captain.";

    private String batsLucky = "<green>The bat has dropped the Golden Apple!";
    private String batsUnlucky = "<red>Unlucky for you, you have died by killing the bat.";

    private String arcaneArchivesDrop = "<green>You have received <aqua>1x<item><green> from mining Lapis Lazuli Ore.";

    private String forbiddenAlchemyDrop = "<green>You have received <aqua>1x<item><green> from mining Redstone Ore.";

    private String noCleanApplied = "<green>You are now protected by No-Clean for 20 seconds.";
    private String noCleanExpired = "<red>You are no longer protected by No-Clean!";
    private String noCleanProtected = "<red>This player is protected by No-Clean.";

    private String webLimitReached =
            "<red>You have too many webs in your inventory! They have been removed to the limit of 8.";

    private String entropyLevel = "<gray>[<dark_gray>Entropy<gray>] <red>You’ve lost 1 level.";
    private String entropyDead = "<gray>[<dark_gray>Entropy<gray>] <red>You died because you had no levels left.";

    private String chumpCharityBroadcast =
            "<gray>[<light_purple>Chump-Charity<gray>] <aqua><player> <green>has been healed by the Chump Charity scenario!";
    private String chumpCharityPlayer = "<gray>[<light_purple>Chump-Charity<gray>] <yellow>You’ve been healed!";

    private String playerSwapPlayer =
            "<gray>[<green>Player-Swap<gray>] <yellow>You were chosen to swap locations with <aqua><player><yellow>.";
    private String playerSwapBroadcast =
            "<gray>[<green>Player-Swap<gray>] <aqua><player1> <yellow>and <aqua><player2> <yellow>have swapped locations!";
}
