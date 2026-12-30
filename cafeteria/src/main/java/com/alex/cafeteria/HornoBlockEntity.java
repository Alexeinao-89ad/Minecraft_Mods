package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Hornea solo en cuanto los ingredientes forman una receta. */
public class HornoBlockEntity extends ContenedorBE {
    public static final int DURACION = 200; // 10 segundos

    private int progreso;
    private String horneando = "";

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

    public HornoBlockEntity(BlockPos pos, BlockState state) {
        super(CafeteriaMod.HORNO_BE.get(), pos, state, Dulce.HUECOS);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HornoBlockEntity h) {
        Dulce dulce = Dulce.posible(h).orElse(null);
        String nombre = dulce == null ? "" : dulce.resultado().getDescriptionId();
        if (!nombre.equals(h.horneando)) {
            // Cambio de receta: se empieza de nuevo
            h.horneando = nombre;
            h.progreso = 0;
            h.setChanged();
        }
        h.encender(dulce != null);
        if (dulce == null) {
            return;
        }
        if (++h.progreso >= DURACION) {
            h.progreso = 0;
            h.hornear(dulce);
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
        h.setChanged();
    }

    private void hornear(Dulce dulce) {
        for (Dulce.Parte parte : dulce.partes()) {
            int faltan = parte.veces();
            for (int i = 0; i < Dulce.INGREDIENTES && faltan > 0; i++) {
                ItemStack s = objetos.get(i);
                if (s.isEmpty() || !parte.validos().contains(s.getItem())) {
                    continue;
                }
                if (s.is(Items.MILK_BUCKET)) {
                    objetos.set(i, new ItemStack(Items.BUCKET));
                    faltan--;
                } else {
                    int usados = Math.min(faltan, s.getCount());
                    s.shrink(usados);
                    faltan -= usados;
                }
            }
        }
        ItemStack salida = objetos.get(Dulce.SALIDA);
        if (salida.isEmpty()) {
            objetos.set(Dulce.SALIDA, new ItemStack(dulce.resultado(), dulce.cantidad()));
        } else {
            salida.grow(dulce.cantidad());
        }
    }

    @Override
    public boolean canPlaceItem(int hueco, ItemStack stack) {
        return Dulce.acepta(hueco, stack);
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventario) {
        return new HornoMenu(id, inventario, this, datos);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        progreso = tag.getInt("Progreso");
        horneando = tag.getString("Horneando");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Progreso", progreso);
        tag.putString("Horneando", horneando);
    }
}
