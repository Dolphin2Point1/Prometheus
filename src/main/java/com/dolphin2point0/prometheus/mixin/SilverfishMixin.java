package com.dolphin2point0.prometheus.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Silverfish.class)
public class SilverfishMixin {
    @Inject(method = "checkSilverfishSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void prometheus$silverfishSpawnUnderground(EntityType<Silverfish> entityType, LevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        int spawnLevel = level.getSeaLevel() - 10;
        if(pos.getY() > spawnLevel || (level instanceof ServerLevelAccessor sLevel && !Monster.isDarkEnoughToSpawn(sLevel, pos, random))) {
            cir.setReturnValue(false);
        }
    }
}
