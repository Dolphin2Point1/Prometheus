package com.dolphin2point0.prometheus.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public abstract class AnimalMixin extends AgeableMob {
    protected AnimalMixin(EntityType<? extends AgeableMob> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "removeWhenFarAway", at = @At("HEAD"), cancellable = true)
    public void removeWhenFarAway(double distanceToClosestPlayer, CallbackInfoReturnable<Boolean> cir) {
        if(this.getType() == EntityType.POLAR_BEAR || this.getType() == EntityType.FOX) {
            cir.setReturnValue(true);
        }
    }

    public abstract @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent);
}
