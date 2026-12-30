package com.alex.cafeteria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Clic con un objeto para exponerlo, clic con la mano vacia para recogerlo. */
public class VitrinaBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public VitrinaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VitrinaBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VitrinaBlockEntity vitrina)) {
            return InteractionResult.PASS;
        }
        ItemStack enMano = player.getItemInHand(hand);
        boolean hecho;
        if (!enMano.isEmpty()) {
            hecho = vitrina.haySitio();
            if (hecho && !level.isClientSide) {
                vitrina.poner(player.getAbilities().instabuild ? enMano.copy() : enMano);
            }
        } else if (hand == InteractionHand.MAIN_HAND) {
            hecho = !vitrina.isEmpty();
            if (hecho && !level.isClientSide) {
                ItemStack sacado = vitrina.sacar();
                if (!player.getInventory().add(sacado)) {
                    player.drop(sacado, false);
                }
            }
        } else {
            hecho = false;
        }
        if (!hecho) {
            return InteractionResult.PASS;
        }
        level.playSound(player, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean movido) {
        if (!state.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof VitrinaBlockEntity vitrina) {
            Containers.dropContents(level, pos, vitrina);
        }
        super.onRemove(state, level, pos, nuevo, movido);
    }
}
