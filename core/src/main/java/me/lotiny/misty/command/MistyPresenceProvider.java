package me.lotiny.misty.command;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.PresenceProvider;

public class MistyPresenceProvider implements PresenceProvider<BukkitCommandContext> {

    @Override
    public Class<BukkitCommandContext> type() {
        return BukkitCommandContext.class;
    }

    @Override
    public void sendMessage(BukkitCommandContext commandContext, MessageType messageType, String... messages) {
        String color = switch (messageType) {
            case WARN -> "<gold>";
            case ERROR -> "<red>";
            default -> "<aqua>";
        };

        for (String message : messages) {
            commandContext.getSender().sendRichMessage(color + LegacyAdventureUtil.fromLegacy(message, '&'));
        }
    }
}
