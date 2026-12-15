package me.lotiny.misty.api.profile.stats;

import com.cryptomorin.xseries.XMaterial;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RequiredArgsConstructor
public enum StatType {
    ELO(XMaterial.EXPERIENCE_BOTTLE),
    WINS(XMaterial.NETHER_STAR),
    KILLS(XMaterial.IRON_SWORD),
    DEATHS(XMaterial.SKELETON_SKULL),
    GAME_PLAYED(XMaterial.CHEST),
    TOTAL_DAMAGE(XMaterial.REDSTONE),
    DIAMOND_MINED(XMaterial.DIAMOND_ORE);

    private static final Map<String, StatType> BY_DATA = new HashMap<>();

    static {
        for (StatType type : values()) {
            BY_DATA.put(type.getData(), type);
        }
    }

    @Getter
    private final XMaterial material;

    public static StatType get(String data) {
        if (data == null) {
            return null;
        }
        return BY_DATA.get(data.toLowerCase(Locale.ROOT));
    }

    public String getData() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
