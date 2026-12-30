package com.alex.cafeteria;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class TostadoraMenu extends AparatoMenu {
    public static final int[][] POSICIONES = {{44, 30}, {116, 30}};

    /** Lado del cliente. */
    public TostadoraMenu(int id, Inventory inventario, FriendlyByteBuf extra) {
        this(id, inventario, new SimpleContainer(TostadoraBlockEntity.HUECOS), new SimpleContainerData(2));
    }

    public TostadoraMenu(int id, Inventory inventario, Container contenedor, ContainerData datos) {
        super(CafeteriaMod.MENU_TOSTADORA.get(), id, inventario, contenedor, datos,
                POSICIONES, TostadoraBlockEntity::acepta);
    }

    public Tueste tueste() {
        return Tueste.values()[datos.get(1)];
    }

    /** Los botones 0, 1 y 2 eligen el tueste. */
    @Override
    public boolean clickMenuButton(Player player, int boton) {
        if (boton >= 0 && boton < Tueste.values().length
                && contenedor instanceof TostadoraBlockEntity tostadora) {
            tostadora.elegir(Tueste.values()[boton]);
            return true;
        }
        return false;
    }
}
