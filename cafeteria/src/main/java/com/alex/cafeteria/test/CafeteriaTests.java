package com.alex.cafeteria.test;

import com.alex.cafeteria.Bebida;
import com.alex.cafeteria.CafeteriaMod;
import com.alex.cafeteria.Dulce;
import com.alex.cafeteria.HornoBlockEntity;
import com.alex.cafeteria.MaquinaCafeBlockEntity;
import com.alex.cafeteria.TostadoraBlockEntity;
import com.alex.cafeteria.Tueste;
import com.alex.cafeteria.VitrinaBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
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
                "grano_tostado_smelting", "espresso", "cafe_con_leche", "capuchino", "cafe_helado",
                "tostadora", "horno_reposteria", "vitrina", "cafe_molido_claro", "cafe_molido_oscuro"};
        for (String nombre : nombres) {
            ResourceLocation id = new ResourceLocation(CafeteriaMod.MODID, nombre);
            if (h.getLevel().getRecipeManager().byKey(id).isEmpty()) {
                h.fail("No carga la receta " + nombre);
            }
        }
        h.succeed();
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void tuesteClaro(GameTestHelper h) {
        tostar(h, Tueste.CLARO);
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void tuesteMedio(GameTestHelper h) {
        tostar(h, Tueste.MEDIO);
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void tuesteOscuro(GameTestHelper h) {
        tostar(h, Tueste.OSCURO);
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void cruasanes(GameTestHelper h) {
        hornear(h, 0);
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void magdalenas(GameTestHelper h) {
        hornear(h, 1);
    }

    @GameTest(template = "vacio", timeoutTicks = 300)
    public static void tarta(GameTestHelper h) {
        hornear(h, 2);
    }

    @GameTest(template = "vacio")
    public static void vitrina(GameTestHelper h) {
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, CafeteriaMod.VITRINA.get());
        VitrinaBlockEntity v = (VitrinaBlockEntity) h.getBlockEntity(pos);
        ItemStack monton = new ItemStack(CafeteriaMod.CRUASAN.get(), 6);
        for (int i = 0; i < 4; i++) {
            v.poner(monton);
        }
        if (v.haySitio() || monton.getCount() != 2) {
            h.fail("La vitrina no guarda cuatro de uno en uno");
        }
        CompoundTag enviado = v.getUpdateTag();
        if (enviado.getList("Items", 10).size() != 4) {
            h.fail("No envia los objetos al cliente");
        }
        if (!v.sacar().is(CafeteriaMod.CRUASAN.get()) || !v.haySitio()) {
            h.fail("No devuelve el objeto");
        }
        h.succeed();
    }

    @GameTest(template = "vacio")
    public static void efectosDelTueste(GameTestHelper h) {
        Player claro = beber(h, Tueste.CLARO);
        if (!claro.hasEffect(MobEffects.JUMP) || !claro.hasEffect(MobEffects.MOVEMENT_SPEED)) {
            h.fail("El tueste claro no da salto");
        }
        Player oscuro = beber(h, Tueste.OSCURO);
        if (oscuro.getEffect(MobEffects.MOVEMENT_SPEED).getDuration() != 1200) {
            h.fail("El tueste oscuro no dura el doble");
        }
        h.succeed();
    }

    private static Player beber(GameTestHelper h, Tueste tueste) {
        Player jugador = h.makeMockPlayer();
        ItemStack bebida = tueste.marcar(new ItemStack(CafeteriaMod.ESPRESSO.get()));
        bebida.getItem().finishUsingItem(bebida, h.getLevel(), jugador);
        return jugador;
    }

    private static void tostar(GameTestHelper h, Tueste tueste) {
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, CafeteriaMod.TOSTADORA.get());
        TostadoraBlockEntity t = (TostadoraBlockEntity) h.getBlockEntity(pos);
        t.elegir(tueste);
        t.setItem(TostadoraBlockEntity.ENTRADA, new ItemStack(CafeteriaMod.CEREZA.get()));
        h.succeedWhen(() -> {
            if (!t.getItem(TostadoraBlockEntity.SALIDA).is(tueste.grano())) {
                h.fail("Todavia no hay grano");
            }
        });
    }

    private static void hornear(GameTestHelper h, int cual) {
        Dulce dulce = Dulce.todos().get(cual);
        BlockPos pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, CafeteriaMod.HORNO.get());
        HornoBlockEntity horno = (HornoBlockEntity) h.getBlockEntity(pos);
        int hueco = 0;
        for (Dulce.Parte p : dulce.partes()) {
            horno.setItem(hueco++, new ItemStack(p.validos().get(0), p.veces()));
        }
        h.succeedWhen(() -> {
            ItemStack salida = horno.getItem(Dulce.SALIDA);
            if (!salida.is(dulce.resultado()) || salida.getCount() != dulce.cantidad()) {
                h.fail("Todavia no esta horneado");
            }
            for (int i = 0; i < Dulce.INGREDIENTES; i++) {
                ItemStack s = horno.getItem(i);
                if (!s.isEmpty() && !s.is(Items.BUCKET)) {
                    h.fail("No gasta los ingredientes");
                }
            }
        });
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
