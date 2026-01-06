package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.duck.FurnaceBlockEntityDuck;
import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin extends BaseContainerBlockEntity implements WorldIgnitableBlock, FurnaceBlockEntityDuck {
    @Shadow int litTimeRemaining;
    @Shadow protected abstract int getBurnDuration(FuelValues fuelValues, ItemStack stack);
    @Shadow protected NonNullList<ItemStack> items;
    @Shadow int litTotalTime;
    @Shadow protected abstract boolean isLit();
    @Unique boolean prometheus$updated = false;
    @Unique boolean prometheus$wasLit;

    @Inject(method = "serverTick", at = @At(value = "INVOKE_ASSIGN", target = "net/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity.getBurnDuration (Lnet/minecraft/world/level/block/entity/FuelValues;Lnet/minecraft/world/item/ItemStack;)I"), cancellable = true)
    private static void prometheus$preventFurnaceFromBeingLitAutomatically(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        if(state.getBlock() instanceof WorldIgnitableBlock && !((FurnaceBlockEntityDuck) furnace).prometheus$wasLit()) {
            ci.cancel();
        }
    }

    @Inject(method = "serverTick", at = @At(value = "HEAD"))
    private static void prometheus$updateBlockState(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        FurnaceBlockEntityDuck duck = (FurnaceBlockEntityDuck) furnace;
        // wow mixin this is a crazy amount of indirection.
        // the person at mojang made servertick static makes me sad
        duck.prometheus$setWasLit(((AbstractFurnaceBlockEntityAccessor) furnace).prometheus$isLit());
        if (duck.prometheus$furnaceUpdated()) {
            state = state.setValue(AbstractFurnaceBlock.LIT, true);
            level.setBlock(pos, state, 3);
            setChanged(level, pos, state);
        }
    }

    @Intrinsic(displace = true)
    @Override
    public boolean prometheus$furnaceUpdated() {
        boolean ret = prometheus$updated;
        prometheus$updated = false;
        return ret;
    }

    @Intrinsic(displace = true)
    @Override
    public boolean prometheus$wasLit() {
        return prometheus$wasLit;
    }

    @Intrinsic(displace = true)
    @Override
    public void prometheus$setWasLit(boolean prometheus$wasLit) {
        this.prometheus$wasLit = prometheus$wasLit;
    }

    @Intrinsic(displace = true)
    public boolean prometheus$ignite(Level level, BlockPos pos, boolean veryHot) {
        if(isLit() || !veryHot) return false;
        ItemStack fuelItem = this.items.get(1);
        this.litTimeRemaining = this.getBurnDuration(level.fuelValues(), fuelItem);
        this.litTotalTime = this.litTimeRemaining;
        if (this.isLit() && !fuelItem.isEmpty()) {
            Item item = fuelItem.getItem();
            fuelItem.shrink(1);
            if (fuelItem.isEmpty()) {
                this.items.set(1, item.getCraftingRemainder());
            }
            prometheus$updated = true;
        }
        return true;
    }

    // necessary unfortunately
    protected AbstractFurnaceBlockEntityMixin(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }
}
