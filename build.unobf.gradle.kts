// Script de build des versions non obfusquées (26.1 et plus) : Fabric et NeoForge
plugins {
    id("dev.architectury.loom-no-remap")
}

val minecraftVersion = stonecutter.current.version
val loader = stonecutter.current.project.substringAfterLast('-')
fun prop(name: String) = property(name) as String

group = prop("maven_group")
version = "${prop("mod_version")}+$minecraftVersion"
base.archivesName = "${prop("archives_name")}-$loader"

repositories {
    maven("https://maven.neoforged.net/releases/")
}

loom {
    runConfigs.configureEach {
        ideConfigGenerated(stonecutter.current.isActive)
        runDir("../../run")
    }
}

// Pas de mappings ni de modImplementation : le jeu n'est plus obfusqué
dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")

    when (loader) {
        "fabric" -> {
            implementation("net.fabricmc:fabric-loader:${prop("fabric_loader_version")}")
            implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
        }
        "neoforge" -> "neoForge"("net.neoforged:neoforge:${prop("neoforge_version")}")
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
}

tasks.processResources {
    val values = mutableMapOf("version" to project.version.toString(), "minecraft" to minecraftVersion)
    if (loader == "fabric") {
        values["minecraft_range"] = findProperty("minecraft_range") as String? ?: "~$minecraftVersion"
    } else {
        values["loader"] = loader
        values["loader_range"] = prop("loader_range")
        values["javafml_range"] = prop("javafml_range")
        values["dependency_required"] = "type = \"required\""
    }
    inputs.properties(values)

    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml")) {
        expand(values)
        if (name == "mods.toml") name = "neoforge.mods.toml"
    }

    if (loader == "fabric") exclude("META-INF/mods.toml", "pack.mcmeta")
    else exclude("fabric.mod.json", "simplehealthbar.mixins.json")
}
