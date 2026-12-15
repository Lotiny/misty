package me.lotiny.misty;

import io.fairyproject.Fairy;
import io.fairyproject.FairyLaunch;
import io.fairyproject.library.Library;
import io.fairyproject.log.Log;
import io.fairyproject.plugin.Plugin;
import me.lotiny.misty.utils.Utilities;
import org.jetbrains.annotations.Nullable;

@FairyLaunch
public class Misty extends Plugin {

    @Override
    public void onPreEnable() {
        try {
            Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
        } catch (ClassNotFoundException e) {
            Log.error("Misty requires Paper 1.21.11 or newer. Disabling plugin.");
            Utilities.disable();
            return;
        }

        try {
            loadLibrary("org.mongodb:mongodb-driver-sync:5.17.0");
            loadLibrary("org.mongodb:mongodb-driver-core:5.17.0");
            loadLibrary("org.mongodb:bson:5.17.0");
            loadLibrary("org.slf4j:slf4j-api:2.0.17");
            loadLibrary("com.zaxxer:HikariCP:7.1.0");
            loadLibrary("de.maxhenkel.voicechat:voicechat-api:2.6.27", "https://maven.maxhenkel.de/repository/public");
        } catch (Exception e) {
            Log.error("Failed to load required libraries. Disabling plugin.", e);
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

        Log.info("[Dependency] Successfully loaded library: " + gradle);
    }
}
