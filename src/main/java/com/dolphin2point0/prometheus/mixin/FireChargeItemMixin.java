package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FireChargeItem.class, priority = 1500)
public abstract class FireChargeItemMixin {
    @Shadow
    protected abstract void playSound(Level level, BlockPos pos);

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    public void prometheus$lightBlocks(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);
        if(blockState.getBlock() instanceof WorldIgnitableBlock wib) {
            wib.prometheus$ignite(level, blockPos);
            this.playSound(level, blockPos);
            level.setBlock(blockPos, blockState.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
            context.getItemInHand().shrink(1);

            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
