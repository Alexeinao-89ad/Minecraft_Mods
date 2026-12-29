package com.alex.cafeteria;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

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
        ItemStack resto = super.finishUsingItem(stack, level, entity);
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
}
