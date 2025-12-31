package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FurnaceBlock;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;

@Debug(export = true)
@Mixin(FurnaceBlock.class)
public class FurnaceBlockMixin implements WorldIgnitableBlock {
    @Intrinsic(displace = true)
    @Override
    public boolean prometheus$ignite(Level level, BlockPos pos, boolean veryHot) {
        return ((WorldIgnitableBlock) level.getBlockEntity(pos)).prometheus$ignite(level, pos, veryHot);
    }
}
