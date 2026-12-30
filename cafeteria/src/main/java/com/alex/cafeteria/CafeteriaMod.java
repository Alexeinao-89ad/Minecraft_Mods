package com.alex.cafeteria;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(CafeteriaMod.MODID)
public class CafeteriaMod {
    public static final String MODID = "cafeteria";

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredRegister<BlockEntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);

    // Maquina de cafe
    public static final RegistryObject<Block> MAQUINA = BLOCKS.register("maquina_cafe",
            () -> new MaquinaCafeBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(state -> state.getValue(MaquinaCafeBlock.ENCENDIDA) ? 10 : 5)));
    public static final RegistryObject<Item> MAQUINA_ITEM = ITEMS.register("maquina_cafe",
            () -> new BlockItem(MAQUINA.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<MaquinaCafeBlockEntity>> MAQUINA_BE =
            ENTIDADES.register("maquina_cafe", () -> BlockEntityType.Builder
                    .of(MaquinaCafeBlockEntity::new, MAQUINA.get()).build(null));
    public static final RegistryObject<MenuType<MaquinaCafeMenu>> MENU =
            MENUS.register("maquina_cafe", () -> IForgeMenuType.create(MaquinaCafeMenu::new));

    // Planta
    public static final RegistryObject<Block> CAFETO = BLOCKS.register("cafeto",
            () -> new CafetoBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)));
    public static final RegistryObject<Item> SEMILLA = ITEMS.register("semilla_cafe",
            () -> new ItemNameBlockItem(CAFETO.get(), new Item.Properties()));

    // Ingredientes
    public static final RegistryObject<Item> CEREZA = simple("cereza_cafe");
    public static final RegistryObject<Item> GRANO = simple("grano_tostado");
    public static final RegistryObject<Item> MOLIDO = simple("cafe_molido");

    // Utensilios: no se gastan al fabricar
    public static final RegistryObject<Item> MOLINILLO = utensilio("molinillo");
    public static final RegistryObject<Item> CAFETERA = utensilio("cafetera");
    public static final RegistryObject<Item> ESPUMADOR = utensilio("espumador");

    // Envases vacios
    public static final RegistryObject<Item> TACITA = simple("tacita");
    public static final RegistryObject<Item> TAZA = simple("taza");
    public static final RegistryObject<Item> TAZA_CAPUCHINO = simple("taza_capuchino");
    public static final RegistryObject<Item> VASO = simple("vaso");

    // Cafes (600 ticks = 30 segundos)
    public static final RegistryObject<Item> ESPRESSO =
            cafe("espresso", TACITA, 2, MobEffects.MOVEMENT_SPEED, 600, 1);
    public static final RegistryObject<Item> CON_LECHE =
            cafe("cafe_con_leche", TAZA, 6, MobEffects.REGENERATION, 200, 0);
    public static final RegistryObject<Item> CAPUCHINO =
            cafe("capuchino", TAZA_CAPUCHINO, 5, MobEffects.DIG_SPEED, 1200, 0);
    public static final RegistryObject<Item> HELADO =
            cafe("cafe_helado", VASO, 4, MobEffects.FIRE_RESISTANCE, 600, 0);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("cafeteria",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cafeteria"))
                    .icon(() -> new ItemStack(ESPRESSO.get()))
                    .displayItems((params, output) ->
                            ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());

    public CafeteriaMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ENTIDADES.register(bus);
        MENUS.register(bus);
    }

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> utensilio(String name) {
        return ITEMS.register(name, () -> new UtensilioItem(new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> cafe(String name, RegistryObject<Item> envase, int hambre,
                                             MobEffect efecto, int duracion, int nivel) {
        return ITEMS.register(name, () -> {
            FoodProperties comida = new FoodProperties.Builder()
                    .nutrition(hambre)
                    .saturationMod(0.6f)
                    .alwaysEat()
                    .effect(() -> new MobEffectInstance(efecto, duracion, nivel), 1.0f)
                    .build();
            return new CafeItem(new Item.Properties().food(comida).stacksTo(16), envase);
        });
    }
}
