package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.Prometheus;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {
    @Inject(method = "shouldChangedStateKeepBlockEntity", at = @At("HEAD"), cancellable = true)
    public void prometheus$forceCampfireKeepState(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if(((BlockBehaviour) (Object) this) instanceof CampfireBlock && state.is(Prometheus.VERY_HOT_CAMPFIRE)) {
            cir.setReturnValue(true);
        }
    }
}
