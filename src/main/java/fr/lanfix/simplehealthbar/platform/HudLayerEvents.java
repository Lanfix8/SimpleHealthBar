package fr.lanfix.simplehealthbar.platform;

//? if neoforge && >=1.20.5 {
/*import fr.lanfix.simplehealthbar.SimpleHealthBar;
import fr.lanfix.simplehealthbar.overlays.HealthBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = SimpleHealthBar.MOD_ID, value = Dist.CLIENT)
public class HudLayerEvents {

    private static final HealthBar HEALTH_BAR = new HealthBar();
    private static int lastTicks;

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.options.hideGui || !mc.gameMode.canHurtPlayer()) return;

        event.setCanceled(true);

        GuiGraphics graphics = event.getGuiGraphics();
        int x = graphics.guiWidth() / 2 - 91;
        int y = graphics.guiHeight() - mc.gui.leftHeight;

        HEALTH_BAR.renderBars(graphics, mc.player, x, y, mc.gui.getGuiTicks() - lastTicks);
        HEALTH_BAR.renderTexts(mc.font, graphics, mc.player, x, y);
        lastTicks = mc.gui.getGuiTicks();

        mc.gui.leftHeight += mc.player.getAbsorptionAmount() > 0 ? 25 : 15;
    }
}
*///?}