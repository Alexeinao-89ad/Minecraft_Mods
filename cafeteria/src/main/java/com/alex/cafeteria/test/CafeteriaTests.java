package com.alex.cafeteria.test;

import com.alex.cafeteria.Bebida;
import com.alex.cafeteria.CafeteriaMod;
import com.alex.cafeteria.MaquinaCafeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Pruebas automaticas (no se incluyen en el .jar). */
@GameTestHolder(CafeteriaMod.MODID)
@PrefixGameTestTemplate(false)
public class CafeteriaTests {
    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void espresso(GameTestHelper h) {
        preparar(h, 0);
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void cafeConLeche(GameTestHelper h) {
        preparar(h, 1);
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void capuchino(GameTestHelper h) {
        preparar(h, 2);
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void cafeHelado(GameTestHelper h) {
        preparar(h, 3);
    }

    @GameTest(template = "vacio")
    public static void recetas(GameTestHelper h) {
        String[] nombres = {"maquina_cafe", "semilla_cafe", "semilla_de_cereza", "molinillo", "cafetera",
                "espumador", "tacita", "taza", "taza_capuchino", "vaso", "cafe_molido",
                "grano_tostado_smelting", "espresso", "cafe_con_leche", "capuchino", "cafe_helado"};
        for (String nombre : nombres) {
            ResourceLocation id = new ResourceLocation(CafeteriaMod.MODID, nombre);
            if (h.getLevel().getRecipeManager().byKey(id).isEmpty()) {
                h.fail("No carga la receta " + nombre);
            }
        }
        h.succeed();
    }

    private static void preparar(GameTestHelper h, int cual) {
        Bebida bebida = Bebida.todas().get(cual);
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, CafeteriaMod.MAQUINA.get());
        MaquinaCafeBlockEntity maquina = (MaquinaCafeBlockEntity) h.getBlockEntity(pos);

        maquina.setItem(Bebida.TAZA, new ItemStack(bebida.taza().get()));
        maquina.setItem(Bebida.CAFE, new ItemStack(CafeteriaMod.MOLIDO.get()));
        maquina.setItem(Bebida.LIQUIDO, new ItemStack(bebida.liquido()));
        if (bebida.extra() != null) {
            maquina.setItem(Bebida.EXTRA, new ItemStack(bebida.extra()));
        }
        if (!maquina.empezar()) {
            h.fail("La maquina no arranca");
        }

        h.succeedWhen(() -> {
            if (!maquina.getItem(Bebida.SALIDA).is(bebida.resultado().get())) {
                h.fail("Todavia no hay bebida");
            }
            if (!maquina.getItem(Bebida.LIQUIDO).is(Items.BUCKET)) {
                h.fail("No queda el cubo vacio");
            }
            if (!maquina.getItem(Bebida.TAZA).isEmpty() || !maquina.getItem(Bebida.CAFE).isEmpty()) {
                h.fail("No gasta los ingredientes");
            }
        });
    }
}
