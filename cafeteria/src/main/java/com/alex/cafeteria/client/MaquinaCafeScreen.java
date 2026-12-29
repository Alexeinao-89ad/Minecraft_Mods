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

import java.util.List;

public class MaquinaCafeScreen extends AbstractContainerScreen<MaquinaCafeMenu> {
    private static final ResourceLocation FONDO =
            new ResourceLocation(CafeteriaMod.MODID, "textures/gui/maquina_cafe.png");
    private static final int TEXTO = 0x5A3A2A;

    private Button preparar;

    public MaquinaCafeScreen(MaquinaCafeMenu menu, Inventory inventario, Component titulo) {
        super(menu, inventario, titulo);
        imageWidth = 176;
        imageHeight = 192;
        inventoryLabelY = 99;
    }

    @Override
    protected void init() {
        super.init();
        preparar = addRenderableWidget(Button.builder(
                        Component.translatable("gui.cafeteria.preparar"),
                        b -> minecraft.gameMode.handleInventoryButtonClick(
                                menu.containerId, MaquinaCafeMenu.BOTON_PREPARAR))
                .bounds(leftPos + 104, topPos + 65, 66, 20)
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
        Bebida bebida = Bebida.paraTaza(maquina.getItem(Bebida.TAZA)).orElse(null);
        int progreso = menu.progreso();

        if (progreso > 0) {
            int ancho = progreso * 32 / MaquinaCafeBlockEntity.DURACION;
            g.blit(FONDO, x + 105, y + 32, 176, 0, ancho, 13);
            g.blit(FONDO, x + 70, y + 46, 176, 16, 4, 20);
        }

        // Siluetas de lo que falta
        long reloj = System.currentTimeMillis() / 1000;
        if (maquina.getItem(Bebida.TAZA).isEmpty()) {
            List<Bebida> todas = Bebida.todas();
            silueta(g, todas.get((int) (reloj % todas.size())).taza().get(), x + 64, y + 66);
        }
        if (maquina.getItem(Bebida.CAFE).isEmpty()) {
            silueta(g, CafeteriaMod.MOLIDO.get(), x + 14, y + 22);
        }
        if (bebida != null) {
            if (maquina.getItem(Bebida.LIQUIDO).isEmpty()) {
                silueta(g, bebida.liquido(), x + 14, y + 44);
            }
            if (bebida.extra() != null && maquina.getItem(Bebida.EXTRA).isEmpty()) {
                silueta(g, bebida.extra(), x + 14, y + 66);
            }
            if (maquina.getItem(Bebida.SALIDA).isEmpty()) {
                silueta(g, bebida.resultado().get(), x + 144, y + 30);
            }
        }
    }

    private void silueta(GuiGraphics g, Item item, int x, int y) {
        g.renderFakeItem(new ItemStack(item), x, y);
        g.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, 0x99C9AE8C);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, TEXTO, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXTO, false);

        Container maquina = menu.maquina();
        Bebida bebida = Bebida.paraTaza(maquina.getItem(Bebida.TAZA)).orElse(null);
        if (bebida != null) {
            Component nombre = bebida.resultado().get().getDescription();
            g.drawString(font, nombre, 137 - font.width(nombre) / 2, 52, TEXTO, false);
        }

        Component estado;
        if (menu.progreso() > 0) {
            estado = Component.translatable("gui.cafeteria.preparando");
        } else if (bebida == null) {
            estado = Component.translatable("gui.cafeteria.pon_envase");
        } else if (!bebida.salidaLibre(maquina)) {
            estado = Component.translatable("gui.cafeteria.salida_ocupada");
        } else if (!bebida.tieneIngredientes(maquina)) {
            estado = Component.translatable("gui.cafeteria.faltan");
        } else {
            estado = Component.translatable("gui.cafeteria.listo");
        }
        g.drawString(font, estado, imageWidth - 8 - font.width(estado), inventoryLabelY, TEXTO, false);
    }
}
