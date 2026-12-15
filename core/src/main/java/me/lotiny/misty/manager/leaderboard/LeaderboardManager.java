package me.lotiny.misty.manager.leaderboard;

import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.container.PreDestroy;
import io.fairyproject.mc.scheduler.MCSchedulers;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.api.profile.stats.StatType;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.utils.Utilities;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@InjectableComponent
@RequiredArgsConstructor
@Slf4j
public class LeaderboardManager {

    private final StorageRegistry storageRegistry;

    @Getter
    private Map<StatType, Leaderboard> leaderboardMap;

    @PostInitialize
    public void onPostInit() {
        this.leaderboardMap = new HashMap<>();

        for (StatType statType : StatType.values()) {
            this.leaderboardMap.put(
                    statType,
                    new Leaderboard(statType, Utilities.getFormattedName(statType.name()), statType.getData()));
        }

        MCSchedulers.getAsyncScheduler()
                .scheduleAtFixedRate(
                        () -> {
                            this.savePlayerData();
                            this.updateLeaderBoard();
                            var holograms = storageRegistry
                                    .getLeaderboardHologramStorage()
                                    .getAll();
                            if (!holograms.isEmpty()) {
                                MCSchedulers.getGlobalScheduler()
                                        .schedule(() -> holograms.forEach(LeaderboardHologram::spawn));
                            }
                        },
                        Duration.ofSeconds(5),
                        Duration.ofMinutes(10));
    }

    @PreDestroy
    public void onPreDestroy() {
        storageRegistry.getLeaderboardHologramStorage().getAll().forEach(LeaderboardHologram::remove);
    }

    public void savePlayerData() {
        long startTime = System.currentTimeMillis();

        storageRegistry.getProfileStorage().saveAll();
        long endTime = System.currentTimeMillis();
        log.info("[Misty] All player's data saved! Took {}ms to save.", endTime - startTime);
    }

    public void updateLeaderBoard() {
        long startTime = System.currentTimeMillis();

        leaderboardMap.forEach((statType, leaderBoard) -> {
            Map<Integer, LeaderboardPlayer> updated = new HashMap<>();

            storageRegistry.getProfileStorage().getTops(10, statType.getData()).forEach((place, profile) -> {
                LeaderboardPlayer leaderBoardPlayer = new LeaderboardPlayer(
                        place,
                        profile.getName(),
                        String.valueOf(profile.getStats(statType).getAmount()));

                updated.put(place, leaderBoardPlayer);
            });

            leaderBoard.getPlayers().clear();
            leaderBoard.getPlayers().putAll(updated);
        });

        long endTime = System.currentTimeMillis();
        log.info("[Misty] Leaderboards updated! Took {}ms to update.", endTime - startTime);
    }
}
