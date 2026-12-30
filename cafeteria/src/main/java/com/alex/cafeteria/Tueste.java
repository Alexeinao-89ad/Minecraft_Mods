package com.alex.cafeteria;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/** Los tres tuestes. Se tuestan en la tostadora y cambian el efecto de la bebida. */
public enum Tueste {
    CLARO("claro", 80, () -> CafeteriaMod.GRANO_CLARO.get(), () -> CafeteriaMod.MOLIDO_CLARO.get()),
    MEDIO("medio", 120, () -> CafeteriaMod.GRANO.get(), () -> CafeteriaMod.MOLIDO.get()),
    OSCURO("oscuro", 160, () -> CafeteriaMod.GRANO_OSCURO.get(), () -> CafeteriaMod.MOLIDO_OSCURO.get());

    public static final String ETIQUETA = "Tueste";

    public final String nombre;
    public final int duracion;
    private final Supplier<Item> grano;
    private final Supplier<Item> molido;

    Tueste(String nombre, int duracion, Supplier<Item> grano, Supplier<Item> molido) {
        this.nombre = nombre;
        this.duracion = duracion;
        this.grano = grano;
        this.molido = molido;
    }

    public Item grano() {
        return grano.get();
    }

    public Item molido() {
        return molido.get();
    }

    /** El tueste de un cafe molido, o null si no es cafe molido. */
    public static Tueste deMolido(ItemStack stack) {
        for (Tueste t : values()) {
            if (stack.is(t.molido())) {
                return t;
            }
        }
        return null;
    }

    /** El tueste de una bebida ya hecha (medio si no lleva etiqueta). */
    public static Tueste deBebida(ItemStack stack) {
        String valor = stack.hasTag() ? stack.getTag().getString(ETIQUETA) : "";
        for (Tueste t : values()) {
            if (t.nombre.equals(valor)) {
                return t;
            }
        }
        return MEDIO;
    }

    public ItemStack marcar(ItemStack bebida) {
        if (this != MEDIO) {
            bebida.getOrCreateTag().putString(ETIQUETA, nombre);
        }
        return bebida;
    }
}
