package com.alex.cafeteria;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class HornoMenu extends AparatoMenu {
    public static final int[][] POSICIONES = {{26, 26}, {44, 26}, {26, 44}, {44, 44}, {110, 35}};

    /** Lado del cliente. */
    public HornoMenu(int id, Inventory inventario, FriendlyByteBuf extra) {
        this(id, inventario, new SimpleContainer(Dulce.HUECOS), new SimpleContainerData(1));
    }

    public HornoMenu(int id, Inventory inventario, Container contenedor, ContainerData datos) {
        super(CafeteriaMod.MENU_HORNO.get(), id, inventario, contenedor, datos, POSICIONES, Dulce::acepta);
    }
}
