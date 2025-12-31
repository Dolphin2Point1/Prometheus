package com.dolphin2point0.prometheus.duck;

import net.minecraft.core.BlockPos;

import net.minecraft.world.level.Level;

public interface WorldIgnitableBlock {
    boolean prometheus$ignite(Level level, BlockPos pos, boolean veryHot);
}
