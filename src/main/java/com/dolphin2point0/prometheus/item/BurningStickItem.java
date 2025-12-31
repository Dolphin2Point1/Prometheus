package com.dolphin2point0.prometheus.item;

import com.dolphin2point0.prometheus.Prometheus;
import com.dolphin2point0.prometheus.duck.WorldIgnitableBlock;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public class BurningStickItem extends Item {
    // HACK!
    public static long CLIENT_GAME_TIME;
    public static int SAFE_TICKS = 2;
    public final boolean veryHot;

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    public BurningStickItem(Properties properties, boolean veryHot) {
        super(properties);
        this.veryHot = veryHot;
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel serverLevel, Entity entity, @Nullable EquipmentSlot equipmentSlot) {
        if(serverLevel.isClientSide()) return;

        long startTime = itemStack.getOrDefault(Prometheus.START_TICK, serverLevel.getGameTime());
        int burnTime = itemStack.getOrDefault(Prometheus.BURN_TIME, 100);
        long finishTime = startTime + (long)burnTime + (long) SAFE_TICKS;
        long currTime = serverLevel.getGameTime();
        if(currTime >= finishTime) {
            itemStack.shrink(1);
        }
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return super.getName(itemStack);
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        Player player = useOnContext.getPlayer();
        Level level = useOnContext.getLevel();
        BlockPos blockPos = useOnContext.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);
        ItemStack itemStack = useOnContext.getItemInHand();
        if(blockState.getBlock() instanceof WorldIgnitableBlock wib && wib.prometheus$ignite(level, blockPos, veryHot)) {
            level.playSound(player, blockPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            level.setBlock(blockPos, blockState.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
            if (player != null) {
                itemStack.shrink(1);
            }

            return InteractionResult.SUCCESS;
        }
        if(CampfireBlock.canLight(blockState) || CandleBlock.canLight(blockState) || CandleCakeBlock.canLight(blockState)) {
            level.playSound(player, blockPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            level.setBlock(blockPos, blockState.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
            if (player != null) {
                itemStack.shrink(1);
            }

            return InteractionResult.SUCCESS;
        }
        BlockPos blockPos2 = blockPos.relative(useOnContext.getClickedFace());
        if (BaseFireBlock.canBePlacedAt(level, blockPos2, useOnContext.getHorizontalDirection())) {
            level.playSound(player, blockPos2, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            BlockState blockState2 = BaseFireBlock.getState(level, blockPos2);
            level.setBlock(blockPos2, blockState2, 11);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, blockPos);
            if (player instanceof ServerPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)player, blockPos2, itemStack);
                itemStack.shrink(1);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public boolean isBarVisible(ItemStack itemStack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack itemStack) {
        int burnTime = itemStack.getOrDefault(Prometheus.BURN_TIME, 100);
        long endTime = itemStack.getOrDefault(Prometheus.START_TICK, CLIENT_GAME_TIME) + (long) burnTime;
        float progress = (endTime - CLIENT_GAME_TIME) / (float)burnTime;
        return Math.clamp((int)Math.floor(progress * 12f) + 1, 0, 13);
    }

    @Override
    public int getBarColor(ItemStack itemStack) {
        final float lowHue = 0.0f;
        final float highHue = 50f/360f;
        final float lowValue = 0.6f;
        final float highValue = 1.0f;

        int burnTime = itemStack.getOrDefault(Prometheus.BURN_TIME, 100);
        long endTime = itemStack.getOrDefault(Prometheus.START_TICK, CLIENT_GAME_TIME) + (long) burnTime;
        float p = Math.clamp((endTime - CLIENT_GAME_TIME) / (float)burnTime, 0.0f, 1.0f);

        return Mth.hsvToRgb((float)Mth.lerp(Math.sqrt(p), lowHue, highHue), 1.0F, Mth.lerp(p, lowValue, highValue));
    }
}
