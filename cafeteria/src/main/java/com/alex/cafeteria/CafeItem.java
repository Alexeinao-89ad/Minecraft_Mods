package com.alex.cafeteria;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/** Bebida que devuelve su envase vacio. */
public class CafeItem extends Item {
    private final Supplier<Item> envase;

    public CafeItem(Properties properties, Supplier<Item> envase) {
        super(properties);
        this.envase = envase;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        Tueste tueste = Tueste.deBebida(stack);
        FoodProperties comida = stack.getFoodProperties(entity);
        ItemStack resto = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && comida != null) {
            aplicarTueste(tueste, comida, entity);
        }
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack vacio = new ItemStack(envase.get());
            if (resto.isEmpty()) {
                return vacio;
            }
            if (!level.isClientSide && !player.getInventory().add(vacio)) {
                player.drop(vacio, false);
            }
        }
        return resto;
    }

    /** Claro: ademas da salto. Oscuro: el efecto dura el doble. */
    private static void aplicarTueste(Tueste tueste, FoodProperties comida, LivingEntity entity) {
        for (Pair<MobEffectInstance, Float> par : comida.getEffects()) {
            MobEffectInstance efecto = par.getFirst();
            if (tueste == Tueste.CLARO) {
                entity.addEffect(new MobEffectInstance(MobEffects.JUMP, efecto.getDuration(), 0));
            } else if (tueste == Tueste.OSCURO) {
                entity.addEffect(new MobEffectInstance(
                        efecto.getEffect(), efecto.getDuration() * 2, efecto.getAmplifier()));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lineas, TooltipFlag flag) {
        Tueste tueste = Tueste.deBebida(stack);
        if (tueste != Tueste.MEDIO) {
            lineas.add(Component.translatable("tooltip.cafeteria.tueste_" + tueste.nombre)
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
