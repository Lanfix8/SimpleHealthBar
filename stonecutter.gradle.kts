plugins {
    id("dev.kikugie.stonecutter")
    id("dev.architectury.loom") version "1.17-SNAPSHOT" apply false
}

stonecutter active "1.20.2-fabric" /* [SC] DO NOT EDIT */

stonecutter parameters {
    // Permet d'écrire //? if fabric, //? if forge, //? if neoforge
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "forge", "neoforge")

    replacements {
        string {
            direction = current.parsed >= "1.21.11"
            replace("ResourceLocation", "Identifier")
        }
    }
}
