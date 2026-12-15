package me.lotiny.misty.utils.chat.message;

import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

@UtilityClass
public class MessageUtils {

    public void sendCenteredMessage(Player player, String message) {
        if (message == null || message.isEmpty()) {
            player.sendRichMessage("");
            return;
        }

        String formatted = LegacyAdventureUtil.fromLegacy(message, '&');
        int messageWidth = calculateTextWidth(LegacyAdventureUtil.decodeAndLegacy(formatted));
        String padding = getPadding(messageWidth);

        player.sendRichMessage(padding + formatted);
    }

    public String centeredMessage(String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }

        String formatted = LegacyAdventureUtil.fromLegacy(message, '&');
        int messageWidth = calculateTextWidth(LegacyAdventureUtil.decodeAndLegacy(formatted));
        String padding = getPadding(messageWidth);

        return padding + formatted;
    }

    public String getPadding(int messageWidth) {
        int halvedMessageWidth = messageWidth / 2;
        int totalPadding = 154 - halvedMessageWidth;
        int spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
        int numSpaces = totalPadding / spaceLength;

        return " ".repeat(Math.max(0, numSpaces));
    }

    public int calculateTextWidth(String text) {
        int messageWidth = 0;
        boolean previousCode = false;
        boolean isBold = false;

        for (char c : text.toCharArray()) {
            if (c == '§') {
                previousCode = true;
            } else if (previousCode) {
                previousCode = false;
                isBold = (c == 'l' || c == 'L');
            } else {
                DefaultFontInfo dFI = DefaultFontInfo.getDefaultFontInfo(c);
                messageWidth += isBold ? dFI.getBoldLength() : dFI.getLength();
                messageWidth++;
            }
        }
        return messageWidth;
    }
}
