package fr.lanfix.forge;

import fr.lanfix.simplehealthbar.SimpleHealthBar;
import fr.lanfix.simplehealthbar.overlays.HealthBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiOverlayEvent;
import net.neoforged.neoforge.client.gui.overlay.ExtendedGui;
import net.neoforged.neoforge.client.gui.overlay.VanillaGuiOverlay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SimpleHealthBar.MOD_ID, value = Dist.CLIENT,  bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HudEvents {

    private static final HealthBar HEALTH_BAR = new HealthBar();
    private static int lastTicks;

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_HEALTH.id())) return;

        Minecraft mc = Minecraft.getInstance();
        ExtendedGui gui = (ExtendedGui) mc.gui;
        if (mc.options.hideGui || !gui.shouldDrawSurvivalElements()) return;

        event.setCanceled(true); // hides vanilla hearts

        GuiGraphics graphics = event.getGuiGraphics();
        int x = event.getWindow().getGuiScaledWidth() / 2 - 91;
        int y = event.getWindow().getGuiScaledHeight() - gui.leftHeight;

        HEALTH_BAR.renderBars(graphics, mc.player, x, y, gui.getGuiTicks() - lastTicks);
        HEALTH_BAR.renderTexts(mc.font, graphics, mc.player, x, y);
        lastTicks = gui.getGuiTicks();

        // pushes the armor bar above your bar and text
        assert mc.player != null;
        gui.leftHeight += mc.player.getAbsorptionAmount() > 0 ? 25 : 15;
    }

}
