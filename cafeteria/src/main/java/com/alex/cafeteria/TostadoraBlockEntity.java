package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Tuesta las cerezas una a una con el tueste elegido. */
public class TostadoraBlockEntity extends ContenedorBE {
    public static final int ENTRADA = 0;
    public static final int SALIDA = 1;
    public static final int HUECOS = 2;

    private int progreso;
    private Tueste tueste = Tueste.MEDIO;

    private final ContainerData datos = new ContainerData() {
        @Override
        public int get(int i) {
            return i == 0 ? progreso : tueste.ordinal();
        }

        @Override
        public void set(int i, int valor) {
            if (i == 0) {
                progreso = valor;
            } else {
                tueste = Tueste.values()[valor];
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public TostadoraBlockEntity(BlockPos pos, BlockState state) {
        super(CafeteriaMod.TOSTADORA_BE.get(), pos, state, HUECOS);
    }

    public void elegir(Tueste nuevo) {
        if (nuevo != tueste) {
            tueste = nuevo;
            progreso = 0;
            setChanged();
        }
    }

    public static boolean acepta(int hueco, ItemStack s) {
        return hueco == ENTRADA && s.is(CafeteriaMod.CEREZA.get());
    }

    private boolean puedeTostar() {
        ItemStack salida = objetos.get(SALIDA);
        return objetos.get(ENTRADA).is(CafeteriaMod.CEREZA.get())
                && (salida.isEmpty()
                || (salida.is(tueste.grano()) && salida.getCount() < salida.getMaxStackSize()));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TostadoraBlockEntity t) {
        if (!t.puedeTostar()) {
            if (t.progreso != 0) {
                t.progreso = 0;
                t.setChanged();
            }
            t.encender(false);
            return;
        }
        t.encender(true);
        if (++t.progreso >= t.tueste.duracion) {
            t.progreso = 0;
            t.objetos.get(ENTRADA).shrink(1);
            if (t.objetos.get(SALIDA).isEmpty()) {
                t.objetos.set(SALIDA, new ItemStack(t.tueste.grano()));
            } else {
                t.objetos.get(SALIDA).grow(1);
            }
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.6f);
        }
        t.setChanged();
    }

    @Override
    public boolean canPlaceItem(int hueco, ItemStack stack) {
        return acepta(hueco, stack);
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventario) {
        return new TostadoraMenu(id, inventario, this, datos);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        progreso = tag.getInt("Progreso");
        tueste = tag.contains("Nivel") ? Tueste.values()[tag.getInt("Nivel")] : Tueste.MEDIO;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Progreso", progreso);
        tag.putInt("Nivel", tueste.ordinal());
    }
}
