package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MaquinaCafeBlockEntity extends BaseContainerBlockEntity {
    public static final int DURACION = 100; // 5 segundos

    private final NonNullList<ItemStack> objetos = NonNullList.withSize(Bebida.HUECOS, ItemStack.EMPTY);
    private int progreso;

    private final ContainerData datos = new ContainerData() {
        @Override
        public int get(int i) {
            return progreso;
        }

        @Override
        public void set(int i, int valor) {
            progreso = valor;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public MaquinaCafeBlockEntity(BlockPos pos, BlockState state) {
        super(CafeteriaMod.MAQUINA_BE.get(), pos, state);
    }

    /** Se llama al pulsar el boton "Preparar". */
    public boolean empezar() {
        if (progreso > 0 || Bebida.posible(this).isEmpty()) {
            return false;
        }
        progreso = 1;
        encender(true);
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MaquinaCafeBlockEntity m) {
        if (m.progreso <= 0) {
            if (state.getValue(MaquinaCafeBlock.ENCENDIDA)) {
                m.encender(false);
            }
            return;
        }
        Bebida bebida = Bebida.posible(m).orElse(null);
        if (bebida == null) {
            m.progreso = 0;
            m.encender(false);
        } else if (++m.progreso >= DURACION) {
            m.servir(bebida);
            m.progreso = 0;
            m.encender(false);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        m.setChanged();
    }

    private void servir(Bebida bebida) {
        ItemStack nueva = bebida.crear(this);
        objetos.get(Bebida.TAZA).shrink(1);
        objetos.get(Bebida.CAFE).shrink(1);
        objetos.set(Bebida.LIQUIDO, new ItemStack(Items.BUCKET));
        if (bebida.extra() != null) {
            objetos.get(Bebida.EXTRA).shrink(1);
        }
        ItemStack salida = objetos.get(Bebida.SALIDA);
        if (salida.isEmpty()) {
            objetos.set(Bebida.SALIDA, nueva);
        } else {
            salida.grow(1);
        }
    }

    private void encender(boolean encendida) {
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.is(CafeteriaMod.MAQUINA.get())) {
                level.setBlock(worldPosition, state.setValue(MaquinaCafeBlock.ENCENDIDA, encendida), 3);
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.cafeteria.maquina_cafe");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventario) {
        return new MaquinaCafeMenu(id, inventario, this, datos);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        objetos.clear();
        ContainerHelper.loadAllItems(tag, objetos);
        progreso = tag.getInt("Progreso");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, objetos);
        tag.putInt("Progreso", progreso);
    }

    @Override
    public int getContainerSize() {
        return Bebida.HUECOS;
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
    public boolean canPlaceItem(int hueco, ItemStack stack) {
        return Bebida.acepta(hueco, stack);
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
