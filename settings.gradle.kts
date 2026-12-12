pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.imanity.dev/imanity-libraries")
    }
}

rootProject.name = "Misty"
include(":plugin:api")
include(":plugin:core")
include(":plugin:paper")
include(":plugin:dist")
