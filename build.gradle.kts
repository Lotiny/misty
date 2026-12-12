import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

fun properties(key: String) = project.findProperty(key).toString()

plugins {
    // Java plugin
    id("java-library")

    // Fairy framework plugin
    id("io.fairyproject") version "0.8.8b2-SNAPSHOT" apply false

    // Dependency management plugin
    id("io.spring.dependency-management") version "1.1.7"

    // Shadow plugin, provides the ability to shade fairy and other dependencies to compiled jar
    id("com.gradleup.shadow") version "9.6.1" apply false

    // Lombok plugin
    id("io.freefair.lombok") version "9.8.3" apply false

    // Spotless plugin
    id("com.diffplug.spotless") version "8.12.0"
}

allprojects {
    // Apply Shadow plugin
    pluginManager.apply("com.gradleup.shadow")

    // Configure repositories
    repositories {
        mavenCentral()
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.codemc.io/repository/maven-public/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.imanity.dev/imanity-libraries")
        maven("https://mvn.wesjd.net/")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

subprojects {
    // Apply necessary plugins
    pluginManager.apply("java-library")
    pluginManager.apply("io.fairyproject")
    pluginManager.apply("io.spring.dependency-management")
    pluginManager.apply("com.gradleup.shadow")
    pluginManager.apply("io.freefair.lombok")

    // Configure dependencies
    dependencies {
        api("io.fairyproject:bukkit-bootstrap")
        compileOnlyApi("io.fairyproject:bukkit-platform")
        compileOnlyApi("io.fairyproject:bukkit-command")
        compileOnlyApi("io.fairyproject:bukkit-gui")
        compileOnlyApi("io.fairyproject:bukkit-xseries")
        compileOnlyApi("io.fairyproject:bukkit-items")
        compileOnlyApi("io.fairyproject:bukkit-visibility")
        compileOnlyApi("io.fairyproject:bukkit-visual")
        compileOnlyApi("io.fairyproject:bukkit-timer")
        compileOnlyApi("io.fairyproject:bukkit-nbt")
        compileOnlyApi("io.fairyproject:mc-hologram")
        compileOnlyApi("io.fairyproject:mc-nametag")
        compileOnlyApi("io.fairyproject:mc-sidebar")
    }

    // Spotless configuration
    if (project.file("src").exists()) {
        pluginManager.apply("com.diffplug.spotless")

        spotless {
            java {
                palantirJavaFormat()

                formatAnnotations()
                removeUnusedImports()

                val importOrder = rootProject.file(".spotless/misty.importorder")
                if (importOrder.exists()) {
                    importOrderFile(importOrder)
                }

                trimTrailingWhitespace()
                endWithNewline()
            }
        }
    }

    // Configure ShadowJar task
    tasks.withType(ShadowJar::class) {
        archiveFileName.set("Misty-${properties("version")}.jar")

        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        // Relocate fairy to avoid plugin conflict
        // Only bootstrap is shaded, the rest of fairy comes from fairy-lib-plugin
        relocate("io.fairyproject.bootstrap", "${properties("group")}.fairy.bootstrap")
        relocate("io.fairyproject.bukkit.menu", "${properties("group")}.fairy.menu")
        relocate("io.fairyproject.bukkit.storage", "${properties("group")}.fairy.storage")

        // Must match fairy-lib-plugin's relocations
        relocate("net.kyori", "io.fairyproject.libs.kyori")
        relocate("com.cryptomorin.xseries", "io.fairyproject.libs.xseries")
        relocate("org.yaml.snakeyaml", "io.fairyproject.libs.snakeyaml")
        relocate("com.google.gson", "io.fairyproject.libs.gson")
        relocate("com.github.retrooper.packetevents", "io.fairyproject.libs.packetevents")
        relocate("io.github.retrooper.packetevents", "io.fairyproject.libs.packetevents")

        relocate("net.wesjd.anvilgui", "${properties("group")}.libs.anvilgui")
        relocate("de.exlll.configlib", "${properties("group")}.libs.configlib")

        archiveClassifier.set("plugin")
        mergeServiceFiles()
        exclude("META-INF/maven/**")
    }
}