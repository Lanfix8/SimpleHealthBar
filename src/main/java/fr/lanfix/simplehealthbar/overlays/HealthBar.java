package fr.lanfix.simplehealthbar.overlays;

import fr.lanfix.simplehealthbar.Colors;
import fr.lanfix.simplehealthbar.SimpleHealthBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
 *///?}

import java.util.Random;

public class HealthBar {

    Random rng = new Random();

    private static final ResourceLocation fullHealthBar = modTexture("full");
    private static final ResourceLocation witherHealthBar = modTexture("wither");
    private static final ResourceLocation poisonHealthBar = modTexture("poison");
    private static final ResourceLocation frozenHealthBar = modTexture("frozen");
    private static final ResourceLocation intermediateHealthBar = modTexture("intermediate");
    private static final ResourceLocation emptyHealthBar = modTexture("empty");
    private static final ResourceLocation absorptionBar = modTexture("absorption");

    private static final ResourceLocation heartContainer = heartTexture("container");
    private static final ResourceLocation hardcoreHeartContainer = heartTexture("container_hardcore");
    private static final ResourceLocation absorptionHeart = heartTexture("absorbing_full");
    private static final ResourceLocation hardcoreAbsorptionHeart = heartTexture("absorbing_hardcore_full");

    private ResourceLocation currentBar = fullHealthBar;
    private double intermediateHealth = 0;

    public void renderBars(GuiGraphics context, Player player, int x, int y, float tickDelta) {
        updateBarTextures(player);
        if (player.getAbsorptionAmount() > 0) {
            renderAbsorptionBar(context, x, y, player);
        }
        renderHealthBar(context, tickDelta, x, y, player);
    }

    public void renderTexts(Font textRenderer, GuiGraphics context, Player player, int x, int y) {
        updateBarTextures(player);
        if (player.getAbsorptionAmount() > 0) {
            renderAbsorptionValue(textRenderer, context, x, y, player);
        }
        renderHealthValue(textRenderer, context, x, y, player);
    }

    public void updateBarTextures(Player player) {
        if (player.hasEffect(MobEffects.WITHER)) {
            currentBar = witherHealthBar;
        } else if (player.hasEffect(MobEffects.POISON)) {
            currentBar = poisonHealthBar;
        } else if (player.isFullyFrozen()) {
            currentBar = frozenHealthBar;
        } else {
            currentBar = fullHealthBar;
        }
    }

    private void renderHealthValue(Font textRenderer, GuiGraphics context, int x, int y, Player player) {
        double health = Math.ceil(player.getHealth() * 10) / 10;
        float maxHealth = player.getMaxHealth();
        String text = health + "/" + (int) player.getMaxHealth();
        text = text.replace(".0", "");

        boolean isLowHealth = health / maxHealth <= 0.2;

        boolean playerHasRegen = player.hasEffect(MobEffects.REGENERATION)
                //? if >=1.21.5 {
                /*|| player.hasEffect(MobEffects.INSTANT_HEALTH);
                *///?} else {
                || player.hasEffect(MobEffects.HEAL);
                 //?}

        if (health <= 0) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null) {
                boolean isHardcore = level.getLevelData().isHardcore();
                text = Component.translatable("gui.simplehealthbar.zero_health" + (isHardcore ? ".hardcore" : "")).getString();
            }
        }

        int offX = 4;
        int offY = -4;
        if (isLowHealth && health > 0)
            offY += rng.nextInt(-1, 2);

        int healthColor = Colors.WHITE;
        if (isLowHealth)
            healthColor = Colors.LIGHT_PINK;
        if (playerHasRegen)
            healthColor = Colors.GREEN;

        context.drawString(textRenderer, text, x + offX + 1, y + offY, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX - 1, y + offY, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY + 1, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY - 1, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY, healthColor, false);
    }

    private void renderHealthBar(GuiGraphics context, float tickDelta, float x, float y, Player player) {
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();

        double healthProportion;
        double intermediateProportion;
        if (health < intermediateHealth) {
            healthProportion = health / maxHealth;
            intermediateProportion = (intermediateHealth - health) / maxHealth;
        } else {
            healthProportion = intermediateHealth / maxHealth;
            intermediateProportion = 0;
        }
        if (healthProportion > 1) healthProportion = 1F;
        if (healthProportion + intermediateProportion > 1) intermediateProportion = 1 - healthProportion;
        int healthWidth = (int) Math.ceil(80 * healthProportion);
        int intermediateWidth = (int) Math.ceil(80 * intermediateProportion);

        draw(context, currentBar,
                (int) x, (int) y,
                0, 0,
                healthWidth, 9,
                80, 9);

        draw(context, intermediateHealthBar,
                (int) x + healthWidth, (int) y,
                healthWidth, 0,
                intermediateWidth, 9,
                80, 9);

        draw(context, emptyHealthBar,
                (int) x + healthWidth + intermediateWidth, (int) y,
                healthWidth + intermediateWidth, 0,
                80 - healthWidth - intermediateWidth, 9,
                80, 9);

        this.intermediateHealth += (health - intermediateHealth) * tickDelta * 0.08;
        if (Math.abs(health - intermediateHealth) <= 0.25) {
            this.intermediateHealth = health;
        }
    }

    private void renderAbsorptionValue(Font textRenderer, GuiGraphics context, int x, int y, Player player) {
        double absorption = Math.ceil(player.getAbsorptionAmount() * 10) / 10;
        String text = String.valueOf(absorption);
        text = text.replace(".0", "");

        int offX = 12;
        int offY = -14;

        context.drawString(textRenderer, text, x + offX + 1, y + offY, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX - 1, y + offY, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY + 1, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY - 1, Colors.BLACK, false);
        context.drawString(textRenderer, text, x + offX, y + offY, Colors.LIGHT_YELLOW, false);
    }

    private void renderAbsorptionBar(GuiGraphics context, int x, int y, Player player) {
        float absorption = player.getAbsorptionAmount();
        float maxHealth = player.getMaxHealth();

        float absorptionProportion = absorption / maxHealth;
        if (absorptionProportion > 1) absorptionProportion = 1F;
        int absorptionWidth = (int) Math.ceil(80 * absorptionProportion);

        draw(context, absorptionBar,
                x, y - 10,
                0, 0,
                absorptionWidth, 9,
                80, 9);

        draw(context, emptyHealthBar,
                x + absorptionWidth, y - 10,
                absorptionWidth, 0,
                80 - absorptionWidth, 9,
                80, 9);

        int offX = 1;
        int offY = -15;

        if (player.level().getLevelData().isHardcore()) {
            draw(context, hardcoreHeartContainer,
                    x + offX, y + offY,
                    0, 0,
                    9, 9,
                    9, 9);
            draw(context, hardcoreAbsorptionHeart,
                    x + offX, y + offY,
                    0, 0,
                    9, 9,
                    9, 9);
        } else {
            draw(context, heartContainer,
                    x + offX, y + offY,
                    0, 0,
                    9, 9,
                    9, 9);
            draw(context, absorptionHeart,
                    x + offX, y + offY,
                    0, 0,
                    9, 9,
                    9, 9);
        }
    }

    private static ResourceLocation modTexture(String name) {
        String path = "textures/gui/healthbars/" + name + ".png";
        //? if >=1.21 {
        /*return ResourceLocation.fromNamespaceAndPath(SimpleHealthBar.MOD_ID, path);
        *///?} else {
        return new ResourceLocation(SimpleHealthBar.MOD_ID, path);
         //?}
    }

    private static ResourceLocation heartTexture(String name) {
        String path = "textures/gui/sprites/hud/heart/" + name + ".png";
        //? if >=1.21 {
        /*return ResourceLocation.withDefaultNamespace(path);
        *///?} else {
        return new ResourceLocation(path);
         //?}
    }

    private static void draw(GuiGraphics context, ResourceLocation texture,
                             int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        //? if >=1.21.6 {
        /*context.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} elif >=1.21.2 {
        /*context.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} else {
        context.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
         //?}
    }

}
