package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(FireBlock.class)
public class FireBlockMixin {
    @Inject(method = "checkBurnOut", at = @At(value = "INVOKE_ASSIGN", target = "net/minecraft/world/level/Level.getBlockState (Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 1), cancellable = true)
    public void prometheus$testBlockFlammable(Level level, BlockPos pos, int i, RandomSource randomSource, int j, CallbackInfo ci) {
        Block block = level.getBlockState(pos).getBlock();
        if(block instanceof WorldIgnitableBlock iblock) {
            iblock.prometheus$ignite(level, pos, false);
            ci.cancel();
        }
    }
}
