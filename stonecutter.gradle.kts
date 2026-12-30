plugins {
    id("dev.kikugie.stonecutter")
    id("dev.architectury.loom") version "1.17-SNAPSHOT" apply false
    id("dev.architectury.loom-no-remap") version "1.17-SNAPSHOT" apply false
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
        string {
            direction = current.parsed >= "26.1"
            replace("client.gui.GuiGraphics;", "client.gui.GuiGraphicsExtractor;")
            replace("GuiGraphics context", "GuiGraphicsExtractor context")
            replace("GuiGraphics graphics", "GuiGraphicsExtractor graphics")
            replace("context.drawString(", "context.text(")
            // cibles du mixin Fabric
            replace("renderHearts(Lnet/minecraft/client/gui/GuiGraphics;", "extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;")
            replace("\"renderPlayerHealth\"", "\"extractPlayerHealth\"")
        }
        string {
            direction = current.parsed >= "26.2"
            // mixin Fabric : Gui devient Hud
            replace("import net.minecraft.client.gui.Gui;", "import net.minecraft.client.gui.Hud;")
            replace("Gui.class", "Hud.class")
            replace("Gui instance", "Hud instance")
            replace("client/gui/Gui;", "client/gui/Hud;")
            // NeoForge
            replace("mc.gui.getGuiTicks()", "mc.gui.hud.getGuiTicks()")
            replace("mc.options.hideGui", "mc.gui.hud.isHidden()")
            replace("mc.gui.leftHeight", "mc.gui.hud.leftHeight")
        }
        string {
            direction = current.parsed >= "26.4"
            replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
            replace("import net.minecraft.client.renderer.RenderPipelines;", "import net.minecraft.client.gui.GuiPipeline;")
            replace("RenderGuiLayerEvent", "RenderHudLayerEvent")
            replace("VanillaGuiLayers", "VanillaHudLayers")
        }
    }
}
