pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.architectury.dev/") { name = "Architectury" }
        maven("https://maven.minecraftforge.net/") { name = "Forge" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
        // The portal hosts the gradle.plugin.* artifacts Central lacks, so it is asked first.
        gradlePluginPortal()
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
    centralScript = "build.gradle.kts"
    kotlinController = true
    create(rootProject) {
        // Common code is compiled for every game version.
        version("1.20.1")
        version("1.21.1")
        version("1.21.11")
        version("26.4.1").buildscript("build.26.gradle.kts")

        // Loader branches hold their own source and build script per game version.
        branch("fabric") {
            version("1.20.1")
            version("1.21.1")
            version("1.21.11")
            version("26.4.1").buildscript("build.26.gradle.kts")
        }
        branch("forge") {
            version("1.20.1")
        }
        branch("neoforge") {
            version("1.21.1")
            version("1.21.11")
            version("26.4.1").buildscript("build.26.gradle.kts")
        }
        vcsVersion = "1.20.1"
    }
}

rootProject.name = "carrionwake"
