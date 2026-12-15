package me.lotiny.misty;

import io.fairyproject.Fairy;
import io.fairyproject.FairyLaunch;
import io.fairyproject.library.Library;
import io.fairyproject.plugin.Plugin;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.utils.Utilities;
import org.jetbrains.annotations.Nullable;

@Slf4j
@FairyLaunch
public class Misty extends Plugin {

    @Override
    public void onPreEnable() {
        try {
            Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
        } catch (ClassNotFoundException e) {
            log.error("Misty requires Paper 1.21.11 or newer. Disabling plugin.");
            Utilities.disable();
            return;
        }

        try {
            loadLibrary("org.mongodb:mongodb-driver-sync:5.17.0");
            loadLibrary("org.mongodb:mongodb-driver-core:5.17.0");
            loadLibrary("org.mongodb:bson:5.17.0");
            loadLibrary("com.zaxxer:HikariCP:7.1.0");
            loadLibrary("de.maxhenkel.voicechat:voicechat-api:2.6.27", "https://maven.maxhenkel.de/repository/public");
        } catch (Exception e) {
            log.error("Failed to load required libraries. Disabling plugin.", e);
            Utilities.disable();
        }
    }

    public static void loadLibrary(String gradle) {
        loadLibrary(gradle, null);
    }

    public static void loadLibrary(String gradle, @Nullable String repository) {
        Library.Builder builder = Library.builder().gradle(gradle);
        if (repository != null) {
            builder.repository(repository);
        }

        Fairy.getLibraryHandler().loadLibrary(builder.build(), true);

        log.info("[Dependency] Successfully loaded library: {}", gradle);
    }
}
