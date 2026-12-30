package com.alex.cafeteria;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Lo que prepara la maquina segun el envase que pongas. */
public record Bebida(Supplier<Item> taza, Item liquido, Item extra, Supplier<Item> resultado) {
    public static final int TAZA = 0;
    public static final int CAFE = 1;
    public static final int LIQUIDO = 2;
    public static final int EXTRA = 3;
    public static final int SALIDA = 4;
    public static final int HUECOS = 5;

    public static List<Bebida> todas() {
        return List.of(
                new Bebida(CafeteriaMod.TACITA, Items.WATER_BUCKET, null, CafeteriaMod.ESPRESSO),
                new Bebida(CafeteriaMod.TAZA, Items.MILK_BUCKET, null, CafeteriaMod.CON_LECHE),
                new Bebida(CafeteriaMod.TAZA_CAPUCHINO, Items.MILK_BUCKET, Items.SUGAR, CafeteriaMod.CAPUCHINO),
                new Bebida(CafeteriaMod.VASO, Items.WATER_BUCKET, Items.SNOWBALL, CafeteriaMod.HELADO));
    }

    public static Optional<Bebida> paraTaza(ItemStack envase) {
        return todas().stream().filter(b -> envase.is(b.taza().get())).findFirst();
    }

    public static boolean acepta(int hueco, ItemStack s) {
        return switch (hueco) {
            case TAZA -> paraTaza(s).isPresent();
            case CAFE -> Tueste.deMolido(s) != null;
            case LIQUIDO -> s.is(Items.WATER_BUCKET) || s.is(Items.MILK_BUCKET);
            case EXTRA -> s.is(Items.SUGAR) || s.is(Items.SNOWBALL);
            default -> false;
        };
    }

    public boolean tieneIngredientes(Container c) {
        return c.getItem(TAZA).is(taza.get())
                && Tueste.deMolido(c.getItem(CAFE)) != null
                && c.getItem(LIQUIDO).is(liquido)
                && (extra == null || c.getItem(EXTRA).is(extra));
    }

    public boolean salidaLibre(Container c) {
        ItemStack salida = c.getItem(SALIDA);
        return salida.isEmpty()
                || (ItemStack.isSameItemSameTags(salida, crear(c)) && salida.getCount() < salida.getMaxStackSize());
    }

    /** La bebida que saldria con el cafe que hay puesto. */
    public ItemStack crear(Container c) {
        ItemStack bebida = new ItemStack(resultado.get());
        Tueste tueste = Tueste.deMolido(c.getItem(CAFE));
        return tueste == null ? bebida : tueste.marcar(bebida);
    }

    /** La bebida que se puede preparar ahora mismo, si hay alguna. */
    public static Optional<Bebida> posible(Container c) {
        return paraTaza(c.getItem(TAZA)).filter(b -> b.tieneIngredientes(c) && b.salidaLibre(c));
    }
}
