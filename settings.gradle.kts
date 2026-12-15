pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.architectury.dev/") { name = "Architectury" }
        maven("https://maven.minecraftforge.net/") { name = "Forge" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // One source tree for every Minecraft version: https://stonecutter.kikugie.dev/
    id("dev.kikugie.stonecutter") version "0.10.1"
    // Architectury Loom builds the Fabric and the Forge jar from one build script (loom.platform in
    // each version's gradle.properties): https://github.com/architectury/architectury-loom
    id("dev.architectury.loom") version "1.17.495" apply false
    // Lets Gradle download a JDK a version's toolchain needs (17, 21 or 25) when none is installed
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // One project per Minecraft version and loader, each with its own settings in
        // versions/<minecraft>-<loader>/gradle.properties.
        version("1.19.2-fabric", "1.19.2")
        version("1.19.2-forge", "1.19.2")
        version("1.20.1-fabric", "1.20.1")
        version("1.20.1-forge", "1.20.1")
        // src/ is committed in this version's form; the others are generated from it at build time.
        vcsVersion = "1.20.1-fabric"
    }
}

rootProject.name = "theatrical-stagedesk"
