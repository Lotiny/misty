package me.lotiny.misty.hook.impl.rank;

import java.util.UUID;

public interface RankHook {

    RankHook EMPTY = new RankHook() {};

    default String getRankPrefix(UUID uuid) {
        return "";
    }

    default String getRankSuffix(UUID uuid) {
        return "";
    }

    default String getRankColor(UUID uuid) {
        return "";
    }
}
