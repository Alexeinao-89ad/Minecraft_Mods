package com.alex.cafeteria;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

public class CafetoBlock extends CropBlock {
    public CafetoBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return CafeteriaMod.SEMILLA.get();
    }
}
