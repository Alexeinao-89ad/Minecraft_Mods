package com.alex.cafeteria;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class MaquinaCafeMenu extends AbstractContainerMenu {
    public static final int BOTON_PREPARAR = 0;
    private static final int[][] POSICIONES = {{64, 66}, {14, 22}, {14, 44}, {14, 66}, {144, 30}};

    private final Container maquina;
    private final ContainerData datos;

    /** Lado del cliente. */
    public MaquinaCafeMenu(int id, Inventory inventario, FriendlyByteBuf extra) {
        this(id, inventario, new SimpleContainer(Bebida.HUECOS), new SimpleContainerData(1));
    }

    public MaquinaCafeMenu(int id, Inventory inventario, Container maquina, ContainerData datos) {
        super(CafeteriaMod.MENU.get(), id);
        checkContainerSize(maquina, Bebida.HUECOS);
        this.maquina = maquina;
        this.datos = datos;

        for (int i = 0; i < Bebida.HUECOS; i++) {
            final int hueco = i;
            addSlot(new Slot(maquina, i, POSICIONES[i][0], POSICIONES[i][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return Bebida.acepta(hueco, stack);
                }
            });
        }
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventario, col + fila * 9 + 9, 8 + col * 18, 110 + fila * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventario, col, 8 + col * 18, 168));
        }
        addDataSlots(datos);
    }

    public int progreso() {
        return datos.get(0);
    }

    public Container maquina() {
        return maquina;
    }

    @Override
    public boolean clickMenuButton(Player player, int boton) {
        if (boton == BOTON_PREPARAR && maquina instanceof MaquinaCafeBlockEntity entidad) {
            return entidad.empezar();
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copia = stack.copy();
        int inicio = Bebida.HUECOS;
        int fin = inicio + 36;
        if (indice < inicio) {
            if (!moveItemStackTo(stack, inicio, fin, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, Bebida.SALIDA, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copia.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copia;
    }

    @Override
    public boolean stillValid(Player player) {
        return maquina.stillValid(player);
    }
}
