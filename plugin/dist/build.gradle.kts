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

    // Plugin Soft Dependencies
    bukkitProperties().softDepends.add("Chunky")
    bukkitProperties().softDepends.add("ChunkyBorder")
    bukkitProperties().softDepends.add("PlaceholderAPI")
    bukkitProperties().softDepends.add("LuckPerms")
    bukkitProperties().softDepends.add("AquaCoreAPI")
    bukkitProperties().softDepends.add("voicechat")
    bukkitProperties().softDepends.add("Apollo-Bukkit")

    // Plugin Description
    bukkitProperties().authors.add("Lotiny")
    bukkitProperties().website = "https://github.com/Lotiny/misty"
    bukkitProperties().description = "An open-sourced & powerful Minecraft UHC Plugin. Supports Paper 1.21.11 and 26.x+"
    bukkitProperties().bukkitApi = "1.21.11"
}

dependencies {
    implementation(project(":plugin:api"))
    implementation(project(":plugin:core"))
    implementation(project(":plugin:paper"))
}
