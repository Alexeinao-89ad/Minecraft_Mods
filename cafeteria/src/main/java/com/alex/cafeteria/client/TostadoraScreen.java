package com.alex.cafeteria.client;

import com.alex.cafeteria.CafeteriaMod;
import com.alex.cafeteria.TostadoraMenu;
import com.alex.cafeteria.Tueste;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TostadoraScreen extends AparatoScreen<TostadoraMenu> {
    private final Button[] botones = new Button[Tueste.values().length];

    public TostadoraScreen(TostadoraMenu menu, Inventory inventario, Component titulo) {
        super(menu, inventario, titulo, "tostadora");
    }

    @Override
    protected void init() {
        super.init();
        for (Tueste t : Tueste.values()) {
            botones[t.ordinal()] = addRenderableWidget(Button.builder(
                            Component.translatable("gui.cafeteria.tueste_" + t.nombre),
                            b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, t.ordinal()))
                    .tooltip(Tooltip.create(Component.translatable("tooltip.cafeteria.tueste_" + t.nombre)))
                    .bounds(leftPos + 13 + t.ordinal() * 51, topPos + 52, 48, 18)
                    .build());
        }
        actualizar();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        actualizar();
    }

    /** El tueste elegido queda hundido. */
    private void actualizar() {
        for (Tueste t : Tueste.values()) {
            botones[t.ordinal()].active = menu.tueste() != t;
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        super.renderBg(g, partial, mouseX, mouseY);
        int progreso = menu.progreso();
        if (progreso > 0) {
            int ancho = Math.min(24, progreso * 24 / menu.tueste().duracion);
            g.blit(fondo, leftPos + 82, topPos + 29, 176, 0, ancho, 17);
            g.blit(fondo, leftPos + 64, topPos + 33, 176, 20, 14, 10);
        }
        if (menu.contenedor().getItem(0).isEmpty()) {
            silueta(g, CafeteriaMod.CEREZA.get(), leftPos + 44, topPos + 30);
        }
        if (menu.contenedor().getItem(1).isEmpty()) {
            silueta(g, menu.tueste().grano(), leftPos + 116, topPos + 30);
        }
    }
}
