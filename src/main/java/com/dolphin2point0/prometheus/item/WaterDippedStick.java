package com.dolphin2point0.prometheus.item;

import com.dolphin2point0.prometheus.Prometheus;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import static com.dolphin2point0.prometheus.Prometheus.*;

public class WaterDippedStick extends Item {
    public WaterDippedStick(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if(level.isClientSide()) return InteractionResult.PASS;

        HitResult result = player.pick(player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), 0, true);
        if (result.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockHitResult r = (BlockHitResult) result;
        BlockState blockState = level.getBlockState(r.getBlockPos());
        FluidState fluidState = level.getFluidState(r.getBlockPos());
        if(blockState.is(VERY_HOT_CAMPFIRE)) {
            ItemStack originalStack = player.getItemInHand(interactionHand);
            ItemStack newStack = new ItemStack(HOT_BURNING_STICK);
            newStack.set(START_TICK, level.getGameTime());
            newStack.set(BURN_TIME, 100);
            if(originalStack.getCount() == 1) {
                player.setItemInHand(interactionHand, newStack);
            } else {
                originalStack.shrink(1);
                player.addItem(newStack);
            }

            return InteractionResult.CONSUME;
        }
        if(blockState.is(Blocks.FIRE) || blockState.is(Blocks.LAVA) || fluidState.is(Fluids.LAVA) ||
                (blockState.is(BlockTags.CAMPFIRES) && blockState.getValue(CampfireBlock.LIT))) {
            ItemStack originalStack = player.getItemInHand(interactionHand);
            ItemStack newStack = new ItemStack(BURNING_STICK);
            newStack.set(START_TICK, level.getGameTime());
            newStack.set(BURN_TIME, 100);
            if(originalStack.getCount() == 1) {
                player.setItemInHand(interactionHand, newStack);
            } else {
                originalStack.shrink(1);
                player.addItem(newStack);
            }

            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }
}
