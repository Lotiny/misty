import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import java.net.URI
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.StandardCopyOption

plugins {
    id("com.gradleup.shadow")
}

fun rootProperties(key: String) = rootProject.findProperty(key).toString()

group = rootProperties("group")
version = rootProperties("version")

// Fairy configuration
fairy {
    name.set(rootProperties("name"))
    mainPackage.set(rootProperties("group"))
    fairyPackage.set("io.fairyproject")

    // Plugin Dependencies
    bukkitProperties().depends.add("fairy-lib-plugin")
    bukkitProperties().depends.add("Chunky")

    // Plugin Soft Dependencies
    bukkitProperties().softDepends.add("PlaceholderAPI")
    bukkitProperties().softDepends.add("LuckPerms")
    bukkitProperties().softDepends.add("voicechat")
    bukkitProperties().softDepends.add("Apollo-Bukkit")

    // Plugin Description
    bukkitProperties().authors.add("Lotiny")
    bukkitProperties().website = "https://github.com/Lotiny/misty"
    bukkitProperties().description = "An open-sourced & powerful Minecraft UHC Plugin. Paper-only, supports 1.21.11 and 26.x+"
    bukkitProperties().bukkitApi = "1.21.11"
}

// Repositories
repositories {
    maven("https://repo.extendedclip.com/releases/")
    maven("https://maven.maxhenkel.de/repository/public")
    maven("https://repo.lunarclient.dev")
    maven("https://libraries.minecraft.net/")
}

// Unrelocated Paper/Apollo Adventure bridge source set
// Compiled without Fairy so net.kyori.adventure references stay unrelocated for Paper/Apollo APIs.
val paperSourceSet = sourceSets.create("paper")

// Dependencies
dependencies {
    implementation(project(":api"))
    compileOnly(paperSourceSet.output)

    // Paper bridge dependencies (unrelocated net.kyori.adventure)
    "paperCompileOnly"("io.papermc.paper:paper-api:26.3.build.+")
    "paperCompileOnly"("com.lunarclient:apollo-api:1.3.0")

    // Paper dependency
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    // Simple Voice Chat dependency
    compileOnly("de.maxhenkel.voicechat:voicechat-api:2.6.27")
    // Chunky dependency
    compileOnly("org.popcraft:chunky-common:1.5.120")
    // LuckPerms dependency
    compileOnly("net.luckperms:api:5.5")
    // PlaceholderAPI dependency
    compileOnly("me.clip:placeholderapi:2.12.3")
    // MongoDB dependency
    compileOnly("org.mongodb:mongodb-driver-sync:5.17.0")
    // HikariCP dependency
    compileOnly("com.zaxxer:HikariCP:7.1.0")
    // Apollo dependency
    compileOnly("com.lunarclient:apollo-api:1.3.0")
    // Mojang Auth
    compileOnly("com.mojang:authlib:6.0.54")
    // ConfigLib
    implementation("de.exlll:configlib-yaml:4.8.1")
    implementation("de.exlll:configlib-paper:4.8.1")
}

// Configure ShadowJar task
tasks.withType<ShadowJar> {
    archiveFileName.set("Misty-${rootProperties("version")}.jar")

    duplicatesStrategy = DuplicatesStrategy.INCLUDE

    // Relocate fairy to avoid plugin conflict
    // Only bootstrap is shaded, the rest of fairy comes from fairy-lib-plugin
    relocate("io.fairyproject.bootstrap", "${rootProperties("group")}.fairy.bootstrap")
    relocate("io.fairyproject.bukkit.menu", "${rootProperties("group")}.fairy.menu")
    relocate("io.fairyproject.bukkit.storage", "${rootProperties("group")}.fairy.storage")

    // Must match fairy-lib-plugin's relocations
    relocate("net.kyori", "io.fairyproject.libs.kyori")
    relocate("com.cryptomorin.xseries", "io.fairyproject.libs.xseries")
    relocate("org.yaml.snakeyaml", "io.fairyproject.libs.snakeyaml")
    relocate("com.google.gson", "io.fairyproject.libs.gson")
    relocate("com.github.retrooper.packetevents", "io.fairyproject.libs.packetevents")
    relocate("io.github.retrooper.packetevents", "io.fairyproject.libs.packetevents")

    relocate("de.exlll.configlib", "${rootProperties("group")}.libs.configlib")

    archiveClassifier.set("plugin")
    mergeServiceFiles()
    exclude("META-INF/maven/**")

    dependsOn(paperSourceSet.classesTaskName)
    inputs.files(paperSourceSet.output)

    doLast {
        val jarFile = archiveFile.get().asFile
        val jarUri = URI.create("jar:${jarFile.toURI()}")
        FileSystems.newFileSystem(jarUri, emptyMap<String, Any>()).use { fs ->
            for (rootDir in paperSourceSet.output.classesDirs.files) {
                if (!rootDir.exists()) continue
                val rootPath = rootDir.toPath()
                Files.walk(rootPath).use { stream ->
                    stream.filter { Files.isRegularFile(it) }.forEach { file ->
                        val rel = rootPath.relativize(file).toString().replace('\\', '/')
                        val target = fs.getPath(rel)
                        target.parent?.let { Files.createDirectories(it) }
                        Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING)
                    }
                }
            }
        }
    }
}