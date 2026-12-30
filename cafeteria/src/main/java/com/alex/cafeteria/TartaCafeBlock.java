package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Una tarta de siete porciones; cada una da un poco de prisa minera. */
public class TartaCafeBlock extends CakeBlock {
    public TartaCafeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        player.awardStat(Stats.EAT_CAKE_SLICE);
        player.getFoodData().eat(3, 0.3f);
        if (!level.isClientSide) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0));
        }
        level.gameEvent(player, GameEvent.EAT, pos);
        int porciones = state.getValue(BITES);
        if (porciones < 6) {
            level.setBlock(pos, state.setValue(BITES, porciones + 1), 3);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
