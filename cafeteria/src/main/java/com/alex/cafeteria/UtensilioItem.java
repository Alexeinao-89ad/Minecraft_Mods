package com.alex.cafeteria;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Se queda en la mesa de trabajo despues de fabricar. */
public class UtensilioItem extends Item {
    public UtensilioItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack copia = stack.copy();
        copia.setCount(1);
        return copia;
    }
}
