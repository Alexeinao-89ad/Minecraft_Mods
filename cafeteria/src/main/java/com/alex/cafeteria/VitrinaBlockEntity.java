package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Guarda hasta cuatro objetos, de uno en uno, y los envia al cliente para dibujarlos. */
public class VitrinaBlockEntity extends ContenedorBE {
    public static final int HUECOS = 4;

    public VitrinaBlockEntity(BlockPos pos, BlockState state) {
        super(CafeteriaMod.VITRINA_BE.get(), pos, state, HUECOS);
    }

    public boolean haySitio() {
        return objetos.stream().anyMatch(ItemStack::isEmpty);
    }

    /** Pone una unidad en el primer hueco libre y la descuenta del monton. */
    public void poner(ItemStack stack) {
        for (int i = 0; i < HUECOS; i++) {
            if (objetos.get(i).isEmpty()) {
                objetos.set(i, stack.split(1));
                setChanged();
                return;
            }
        }
    }

    /** Saca el ultimo objeto puesto. */
    public ItemStack sacar() {
        for (int i = HUECOS - 1; i >= 0; i--) {
            ItemStack s = objetos.get(i);
            if (!s.isEmpty()) {
                objetos.set(i, ItemStack.EMPTY);
                setChanged();
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Nullable
    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventario) {
        return null; // no tiene pantalla
    }
}
