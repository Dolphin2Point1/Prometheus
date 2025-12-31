package com.dolphin2point0.prometheus.block;

import com.dolphin2point0.prometheus.Prometheus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class VeryHotCampfire extends CampfireBlock {
    public VeryHotCampfire(Properties properties) {
        super(true, 2, properties);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        boolean ret = super.placeLiquid(level, pos, state, fluidState);
        if (ret) {
            level.setBlock(pos, getCampfireEquivalent(state), 0);
        }
        return ret;
    }

    public static BlockState getCampfireEquivalent(BlockState state) {
        return Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, state.getValue(LIT))
                .setValue(CampfireBlock.SIGNAL_FIRE, state.getValue(SIGNAL_FIRE))
                .setValue(CampfireBlock.WATERLOGGED, state.getValue(WATERLOGGED))
                .setValue(CampfireBlock.FACING, state.getValue(FACING));
    }

    public static BlockState getVeryHotCampfireEquivalent(BlockState state) {
        return Prometheus.VERY_HOT_CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, state.getValue(LIT))
                .setValue(CampfireBlock.SIGNAL_FIRE, state.getValue(SIGNAL_FIRE))
                .setValue(CampfireBlock.WATERLOGGED, state.getValue(WATERLOGGED))
                .setValue(CampfireBlock.FACING, state.getValue(FACING));
    }

    @Override
    protected boolean shouldChangedStateKeepBlockEntity(BlockState state) {
        return state.getBlock() instanceof CampfireBlock;
    }
}
