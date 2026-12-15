fun rootProperties(key: String) = rootProject.findProperty(key).toString()

group = rootProperties("group")
version = rootProperties("version")

base {
    archivesName.set("MistyAPI")
}

dependencies {
    // Paper dependency
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}