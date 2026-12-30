package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Parte comun de los bloques que guardan objetos. */
public abstract class ContenedorBE extends BaseContainerBlockEntity {
    protected final NonNullList<ItemStack> objetos;

    protected ContenedorBE(BlockEntityType<?> tipo, BlockPos pos, BlockState state, int huecos) {
        super(tipo, pos, state);
        this.objetos = NonNullList.withSize(huecos, ItemStack.EMPTY);
    }

    protected void encender(boolean encendida) {
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(AparatoBlock.ENCENDIDA)
                    && state.getValue(AparatoBlock.ENCENDIDA) != encendida) {
                level.setBlock(worldPosition, state.setValue(AparatoBlock.ENCENDIDA, encendida), 3);
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        objetos.clear();
        ContainerHelper.loadAllItems(tag, objetos);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, objetos, true);
    }

    @Override
    public int getContainerSize() {
        return objetos.size();
    }

    @Override
    public boolean isEmpty() {
        return objetos.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int hueco) {
        return objetos.get(hueco);
    }

    @Override
    public ItemStack removeItem(int hueco, int cantidad) {
        ItemStack sacado = ContainerHelper.removeItem(objetos, hueco, cantidad);
        if (!sacado.isEmpty()) {
            setChanged();
        }
        return sacado;
    }

    @Override
    public ItemStack removeItemNoUpdate(int hueco) {
        return ContainerHelper.takeItem(objetos, hueco);
    }

    @Override
    public void setItem(int hueco, ItemStack stack) {
        objetos.set(hueco, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        objetos.clear();
    }
}
