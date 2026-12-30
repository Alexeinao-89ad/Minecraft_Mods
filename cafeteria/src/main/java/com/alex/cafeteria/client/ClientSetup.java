package com.alex.cafeteria.client;

import com.alex.cafeteria.CafeteriaMod;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = CafeteriaMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void alIniciar(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(CafeteriaMod.MENU.get(), MaquinaCafeScreen::new);
            MenuScreens.register(CafeteriaMod.MENU_TOSTADORA.get(), TostadoraScreen::new);
            MenuScreens.register(CafeteriaMod.MENU_HORNO.get(), HornoScreen::new);
        });
    }

    @SubscribeEvent
    public static void dibujantes(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CafeteriaMod.VITRINA_BE.get(), VitrinaRenderer::new);
    }
}
