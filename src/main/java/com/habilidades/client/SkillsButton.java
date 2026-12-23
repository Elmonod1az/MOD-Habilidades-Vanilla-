package com.habilidades.client;

import com.habilidades.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;

/** Icono junto al libro de recetas. Sigue al inventario cuando este se desplaza. */
final class SkillsButton extends ButtonWidget {
    private final InventoryScreen screen;

    SkillsButton(InventoryScreen screen, PressAction onPress) {
        super(0, 0, 20, 18, new LiteralText(""), onPress);
        this.screen = screen;
        follow();
    }

    private void follow() {
        HandledScreenAccessor a = (HandledScreenAccessor) screen;
        x = a.rpg$getX() + 126;
        y = a.rpg$getY() + 61;
    }

    @Override
    public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        follow();
        super.renderButton(matrices, mouseX, mouseY, delta);
        MinecraftClient.getInstance().getItemRenderer().renderInGuiWithOverrides(new ItemStack(Items.ENCHANTED_BOOK), x + 2, y + 1);
    }
}
