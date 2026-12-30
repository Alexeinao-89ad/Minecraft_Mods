package com.alex.cafeteria.client;

import com.alex.cafeteria.AparatoMenu;
import com.alex.cafeteria.CafeteriaMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Pantalla comun de estilo vanilla: fondo, titulo centrado y siluetas. */
public abstract class AparatoScreen<M extends AparatoMenu> extends AbstractContainerScreen<M> {
    protected final ResourceLocation fondo;

    protected AparatoScreen(M menu, Inventory inventario, Component titulo, String nombre) {
        super(menu, inventario, titulo);
        this.fondo = new ResourceLocation(CafeteriaMod.MODID, "textures/gui/" + nombre + ".png");
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(fondo, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    protected void silueta(GuiGraphics g, Item item, int x, int y) {
        g.renderFakeItem(new ItemStack(item), x, y);
        g.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, 0xAA8B8B8B);
    }
}
