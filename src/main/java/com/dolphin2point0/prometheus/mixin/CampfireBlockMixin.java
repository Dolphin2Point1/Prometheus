package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CampfireBlock.class)
public abstract class CampfireBlockMixin implements WorldIgnitableBlock {
    @Shadow
    public static boolean canLight(BlockState state) {
        return false;
    }

    @ModifyReturnValue(method = "getStateForPlacement", at = @At("TAIL"))
    public BlockState modifyPlacementState(BlockState original) {
        return original.setValue(CampfireBlock.LIT, false);
    }

    @Intrinsic(displace = true)
    @Override
    public boolean prometheus$ignite(Level level, BlockPos pos, boolean veryHot) {
        BlockState state = level.getBlockState(pos);
        boolean canLight = canLight(state);
        if(canLight) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL);
        }
        return canLight;
    }
}
