package fr.lanfix.simplehealthbar.mixins;

import fr.lanfix.simplehealthbar.overlays.HealthBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class) // VERIFY class name (was InGameHud)
public class HealthBarMixin {

    @Shadow @Final private Minecraft minecraft; // VERIFY field name (was "client" on InGameHud)
    @Unique
    private static final HealthBar healthBar = new HealthBar();

    @Unique
    private int lastTicks;

    @Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHearts(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"), method = "renderPlayerHealth") // VERIFY method name
    public void replaceVanillaHealthBar(Gui instance, GuiGraphics context, Player player, int x, int y, int lines, int regeneratingHeartIndex, float maxHealth, int lastHealth, int health, int absorption, boolean blinking) {
        healthBar.renderBars(context, player, x, y, instance.getGuiTicks() - lastTicks);
        healthBar.renderTexts(minecraft.font, context, minecraft.player, x, y);
        lastTicks = instance.getGuiTicks();
    }

    @Redirect(at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"), method = "renderPlayerHealth")
    public int rowHeight(int a, int b) {
        return 5;
    }

    @Redirect(at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"), method = "renderPlayerHealth")
    public float fakeHealth(float a, float b) {
        return 40;
    }

    // VERIFY the descriptor below (getAbsorptionAmount itself is likely unchanged, but confirm the
    // owner class path Lnet/minecraft/world/entity/player/Player;).
    @Redirect(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F"))
    public float fakeAbsorption(Player player) {
        return (player.getAbsorptionAmount() > 0) ? 40 : 0;
    }


}
