package com.alex.cafeteria.client;

import com.alex.cafeteria.Dulce;
import com.alex.cafeteria.HornoBlockEntity;
import com.alex.cafeteria.HornoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class HornoScreen extends AparatoScreen<HornoMenu> {
    // Columna de recetas a la derecha
    private static final int RECETAS_X = 147;
    private static final int RECETAS_Y = 17;

    public HornoScreen(HornoMenu menu, Inventory inventario, Component titulo) {
        super(menu, inventario, titulo, "horno_reposteria");
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        super.renderBg(g, partial, mouseX, mouseY);
        int progreso = menu.progreso();
        if (progreso > 0) {
            int ancho = progreso * 24 / HornoBlockEntity.DURACION;
            g.blit(fondo, leftPos + 72, topPos + 34, 176, 0, ancho, 17);
            g.blit(fondo, leftPos + 77, topPos + 54, 176, 20, 14, 10);
        }
        List<Dulce> dulces = Dulce.todos();
        for (int i = 0; i < dulces.size(); i++) {
            g.renderFakeItem(new ItemStack(dulces.get(i).resultado()),
                    leftPos + RECETAS_X, topPos + RECETAS_Y + i * 20);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        super.renderTooltip(g, mouseX, mouseY);
        List<Dulce> dulces = Dulce.todos();
        for (int i = 0; i < dulces.size(); i++) {
            if (isHovering(RECETAS_X, RECETAS_Y + i * 20, 16, 16, mouseX, mouseY)) {
                Dulce d = dulces.get(i);
                List<Component> lineas = new ArrayList<>();
                lineas.add(Component.literal(d.cantidad() + " x ")
                        .append(d.resultado().getDescription()));
                for (Dulce.Parte p : d.partes()) {
                    lineas.add(Component.literal("- " + p.veces() + " ")
                            .append(p.validos().get(0).getDescription()));
                }
                g.renderComponentTooltip(font, lineas, mouseX, mouseY);
            }
        }
    }
}
