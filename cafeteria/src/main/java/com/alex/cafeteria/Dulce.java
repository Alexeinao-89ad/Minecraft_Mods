package com.alex.cafeteria;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;

/** Las recetas del horno de reposteria. El orden de los ingredientes da igual. */
public record Dulce(List<Parte> partes, Item resultado, int cantidad) {
    /** Un ingrediente: cualquiera de estos objetos, tantas veces como se pida. */
    public record Parte(List<Item> validos, int veces) {
        boolean vale(ItemStack s) {
            return validos.stream().anyMatch(s::is);
        }
    }

    public static final int INGREDIENTES = 4;
    public static final int SALIDA = 4;
    public static final int HUECOS = 5;

    private static Parte parte(int veces, Item... validos) {
        return new Parte(List.of(validos), veces);
    }

    public static List<Dulce> todos() {
        return List.of(
                new Dulce(List.of(parte(2, Items.WHEAT), parte(1, Items.MILK_BUCKET)),
                        CafeteriaMod.CRUASAN.get(), 2),
                new Dulce(List.of(parte(1, Items.WHEAT), parte(1, Items.EGG), parte(1, Items.SUGAR)),
                        CafeteriaMod.MAGDALENA.get(), 3),
                new Dulce(List.of(parte(1, Items.WHEAT), parte(1, Items.EGG), parte(1, Items.MILK_BUCKET),
                        parte(1, CafeteriaMod.MOLIDO.get(), CafeteriaMod.MOLIDO_CLARO.get(),
                                CafeteriaMod.MOLIDO_OSCURO.get())),
                        CafeteriaMod.TARTA_ITEM.get(), 1));
    }

    public static boolean acepta(int hueco, ItemStack s) {
        return hueco < INGREDIENTES
                && todos().stream().anyMatch(d -> d.partes.stream().anyMatch(p -> p.vale(s)));
    }

    /** Los ingredientes puestos son justo los de esta receta (los cubos vacios no cuentan). */
    public boolean coincide(Container c) {
        for (int i = 0; i < INGREDIENTES; i++) {
            ItemStack s = c.getItem(i);
            if (!s.isEmpty() && !s.is(Items.BUCKET) && partes.stream().noneMatch(p -> p.vale(s))) {
                return false;
            }
        }
        for (Parte p : partes) {
            int hay = 0;
            for (int i = 0; i < INGREDIENTES; i++) {
                if (p.vale(c.getItem(i))) {
                    hay += c.getItem(i).getCount();
                }
            }
            if (hay < p.veces()) {
                return false;
            }
        }
        return true;
    }

    public boolean salidaLibre(Container c) {
        ItemStack salida = c.getItem(SALIDA);
        return salida.isEmpty()
                || (salida.is(resultado) && salida.getCount() + cantidad <= salida.getMaxStackSize());
    }

    public static Optional<Dulce> posible(Container c) {
        return todos().stream().filter(d -> d.coincide(c) && d.salidaLibre(c)).findFirst();
    }
}
