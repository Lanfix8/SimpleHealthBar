plugins {
    id("dev.architectury.loom")
}

val minecraftVersion = stonecutter.current.version
val loader = stonecutter.current.project.substringAfterLast('-')
fun prop(name: String) = property(name) as String
val useMixin = loader == "fabric" ||
        (loader == "forge" && stonecutter.current.parsed >= "1.20.5")

group = prop("maven_group")
version = "${prop("mod_version")}+$minecraftVersion"
base.archivesName = "${prop("archives_name")}-$loader"

repositories {
    maven("https://maven.neoforged.net/releases/")
}

loom {
    silentMojangMappingsLicense()

    if (loader == "forge" && useMixin) {
        forge { mixinConfig("simplehealthbar.mixins.json") }
    }

    runConfigs.configureEach {
        ideConfigGenerated(stonecutter.current.isActive)
        runDir("../../run")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.officialMojangMappings())

    when (loader) {
        "fabric" -> {
            modImplementation("net.fabricmc:fabric-loader:${prop("fabric_loader_version")}")
            modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
        }
        "forge" -> "forge"("net.minecraftforge:forge:${prop("forge_version")}")
        "neoforge" -> "neoForge"("net.neoforged:neoforge:${prop("neoforge_version")}")
    }
}

val javaVersion = if (stonecutter.current.parsed >= "1.20.5") 21 else 17

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
}

tasks.processResources {
    val values = mutableMapOf("version" to project.version.toString(), "minecraft" to minecraftVersion)
    if (loader != "fabric") {
        values["loader"] = loader
        values["loader_range"] = prop("loader_range")
        values["javafml_range"] = prop("javafml_range")
        values["dependency_required"] =
            if (loader == "neoforge" && stonecutter.current.parsed >= "1.20.3") "type = \"required\""
            else "mandatory = true"
    }
    inputs.properties(values)

    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml")) {
        expand(values)
        if (loader == "neoforge" && name == "mods.toml" && stonecutter.current.parsed >= "1.20.5") {
            name = "neoforge.mods.toml"
        }
    }

    // Chaque jar ne garde que ses propres métadonnées
    if (loader == "fabric") exclude("META-INF/mods.toml", "pack.mcmeta")
    else exclude("fabric.mod.json")
    if (!useMixin) exclude("simplehealthbar.mixins.json")
}
