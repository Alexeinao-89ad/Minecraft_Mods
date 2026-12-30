package com.alex.cafeteria;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiPredicate;

/** Menu comun: los huecos del aparato (el ultimo es la salida) y el inventario. */
public abstract class AparatoMenu extends AbstractContainerMenu {
    protected final Container contenedor;
    protected final ContainerData datos;
    private final int huecos;

    protected AparatoMenu(MenuType<?> tipo, int id, Inventory inventario, Container contenedor,
                          ContainerData datos, int[][] posiciones, BiPredicate<Integer, ItemStack> acepta) {
        super(tipo, id);
        this.huecos = posiciones.length;
        checkContainerSize(contenedor, huecos);
        this.contenedor = contenedor;
        this.datos = datos;

        for (int i = 0; i < huecos; i++) {
            final int hueco = i;
            addSlot(new Slot(contenedor, i, posiciones[i][0], posiciones[i][1]) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return acepta.test(hueco, stack);
                }
            });
        }
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventario, col + fila * 9 + 9, 8 + col * 18, 84 + fila * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventario, col, 8 + col * 18, 142));
        }
        addDataSlots(datos);
    }

    public int progreso() {
        return datos.get(0);
    }

    public Container contenedor() {
        return contenedor;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copia = stack.copy();
        if (indice < huecos) {
            if (!moveItemStackTo(stack, huecos, huecos + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, huecos - 1, false)) {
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
        return contenedor.stillValid(player);
    }
}
