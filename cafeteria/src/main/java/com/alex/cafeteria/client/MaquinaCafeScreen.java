package com.alex.cafeteria.client;

import com.alex.cafeteria.Bebida;
import com.alex.cafeteria.CafeteriaMod;
import com.alex.cafeteria.MaquinaCafeBlockEntity;
import com.alex.cafeteria.MaquinaCafeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MaquinaCafeScreen extends AbstractContainerScreen<MaquinaCafeMenu> {
    private static final ResourceLocation FONDO =
            new ResourceLocation(CafeteriaMod.MODID, "textures/gui/maquina_cafe.png");

    private Button preparar;

    public MaquinaCafeScreen(MaquinaCafeMenu menu, Inventory inventario, Component titulo) {
        super(menu, inventario, titulo);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        preparar = addRenderableWidget(Button.builder(
                        Component.translatable("gui.cafeteria.preparar"),
                        b -> minecraft.gameMode.handleInventoryButtonClick(
                                menu.containerId, MaquinaCafeMenu.BOTON_PREPARAR))
                .bounds(leftPos + 30, topPos + 52, 52, 18)
                .build());
        actualizar();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        actualizar();
    }

    private void actualizar() {
        preparar.active = menu.progreso() == 0 && Bebida.posible(menu.maquina()).isPresent();
    }

    private Bebida bebida() {
        return Bebida.paraTaza(menu.maquina().getItem(Bebida.TAZA)).orElse(null);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.blit(FONDO, x, y, 0, 0, imageWidth, imageHeight);

        Container maquina = menu.maquina();
        Bebida bebida = bebida();
        int progreso = menu.progreso();

        if (progreso > 0) {
            int ancho = progreso * 24 / MaquinaCafeBlockEntity.DURACION;
            g.blit(FONDO, x + 92, y + 24, 176, 0, ancho, 17);
            g.blit(FONDO, x + 49, y + 42, 176, 20, 14, 10);
        }

        // Siluetas de lo que falta
        long reloj = System.currentTimeMillis() / 1000;
        if (maquina.getItem(Bebida.TAZA).isEmpty()) {
            List<Bebida> todas = Bebida.todas();
            silueta(g, todas.get((int) (reloj % todas.size())).taza().get(), x + 97, y + 55);
        }
        if (maquina.getItem(Bebida.CAFE).isEmpty()) {
            silueta(g, CafeteriaMod.MOLIDO.get(), x + 30, y + 25);
        }
        if (bebida != null) {
            if (maquina.getItem(Bebida.LIQUIDO).isEmpty()) {
                silueta(g, bebida.liquido(), x + 48, y + 25);
            }
            if (bebida.extra() != null && maquina.getItem(Bebida.EXTRA).isEmpty()) {
                silueta(g, bebida.extra(), x + 66, y + 25);
            }
            // Vista de la bebida que va a salir
            g.renderFakeItem(new ItemStack(bebida.resultado().get()), x + 129, y + 22);
        }
    }

    private void silueta(GuiGraphics g, Item item, int x, int y) {
        g.renderFakeItem(new ItemStack(item), x, y);
        g.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, 0xAA8B8B8B);
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        super.renderTooltip(g, mouseX, mouseY);
        Bebida bebida = bebida();
        if (bebida != null && isHovering(122, 14, 36, 32, mouseX, mouseY)) {
            List<Component> lineas = new ArrayList<>();
            lineas.add(bebida.resultado().get().getDescription());
            lineas.add(CafeteriaMod.MOLIDO.get().getDescription());
            lineas.add(bebida.liquido().getDescription());
            if (bebida.extra() != null) {
                lineas.add(bebida.extra().getDescription());
            }
            g.renderComponentTooltip(font, lineas, mouseX, mouseY);
        } else if (isHovering(92, 24, 24, 17, mouseX, mouseY) || isHovering(49, 42, 14, 10, mouseX, mouseY)) {
            g.renderTooltip(font, estado(bebida), mouseX, mouseY);
        }
    }

    private Component estado(Bebida bebida) {
        String clave;
        if (menu.progreso() > 0) {
            clave = "preparando";
        } else if (bebida == null) {
            clave = "pon_envase";
        } else if (!bebida.salidaLibre(menu.maquina())) {
            clave = "salida_ocupada";
        } else if (!bebida.tieneIngredientes(menu.maquina())) {
            clave = "faltan";
        } else {
            clave = "listo";
        }
        return Component.translatable("gui.cafeteria." + clave);
    }
}
