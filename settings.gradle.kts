pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.architectury.dev/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.6"
}

stonecutter {
    create(rootProject) {
        // Un nœud par couple version/loader : versions/<mc>-<loader>/gradle.properties
        fun mc(version: String, vararg loaders: String) =
            loaders.forEach { version("$version-$it", version) }

        mc("1.20.2", "fabric", "forge", "neoforge")
        mc("1.20.4", "fabric", "forge", "neoforge")
        mc("1.21.1", "fabric", "forge", "neoforge")
        mc("1.21.4", "fabric", "forge", "neoforge")
        mc("1.21.8", "fabric", "forge", "neoforge")
        mc("1.21.11", "fabric", "neoforge")

        listOf("26.1.2", "26.2", "26.3", "26.4.1").forEach { mc ->
            listOf("fabric", "neoforge").forEach { loader ->
                version("$mc-$loader", mc).buildscript = "build.unobf.gradle.kts"
            }
        }

        vcsVersion = "1.20.2-fabric"
    }
}

rootProject.name = "simplehealthbar"
