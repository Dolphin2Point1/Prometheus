package com.dolphin2point0.prometheus;

import com.dolphin2point0.prometheus.block.VeryHotCampfire;
import com.dolphin2point0.prometheus.item.BurningStickItem;
import com.dolphin2point0.prometheus.item.WaterDippedStick;
import com.mojang.serialization.Codec;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public class Prometheus implements ModInitializer {
    public static final String MOD_ID = "prometheus";
    public static Item BURNING_STICK;
    public static Item HOT_BURNING_STICK;
    public static Item WATER_DIPPED_STICK;
    public static Block VERY_HOT_CAMPFIRE;
    public static DataComponentType<@NotNull Integer> BURN_TIME;
    public static DataComponentType<@NotNull Long> START_TICK;
    public static DataComponentType<@NotNull Float> PROGRESS;
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static final Identifier LARGE_BREATH_GAME_EVENT_ID = Identifier.fromNamespaceAndPath(MOD_ID, "large_breath");
    public static Holder<GameEvent> LARGE_BREATH_EVENT;

    @Override
    public void onInitialize() {
        MidnightConfig.init(MOD_ID, Config.class);

        FireBlock block = (FireBlock) Blocks.FIRE;
        block.setFlammable(Blocks.CAMPFIRE, 0, 50);
        BURNING_STICK = registerItem("burning_stick", (p) -> new BurningStickItem(p, false),
                new Item.Properties().stacksTo(1).customDamage(((stack, amount, entity, slot, breakCallback) -> 0)));
        HOT_BURNING_STICK = registerItem("hot_burning_stick", (p) -> new BurningStickItem(p, true),
                new Item.Properties().stacksTo(1).customDamage(((stack, amount, entity, slot, breakCallback) -> 0)));
        WATER_DIPPED_STICK = registerItem("water_dipped_stick", WaterDippedStick::new, new Item.Properties());
        VERY_HOT_CAMPFIRE = registerBlock("hot_campfire", VeryHotCampfire::new,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.PODZOL)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F)
                .sound(SoundType.WOOD)
                .lightLevel(Blocks.litBlockEmission(15))
                .noOcclusion()
                .ignitedByLava()
        );
        BURN_TIME = registerComponent("burn_time", (b) -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
        START_TICK = registerComponent("total_burn_time", (b) -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
        PROGRESS = registerComponent("progress", (b) -> b.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
        LARGE_BREATH_EVENT = Registry.registerForHolder(BuiltInRegistries.GAME_EVENT, LARGE_BREATH_GAME_EVENT_ID, new GameEvent(1));
        BlockEntityType.CAMPFIRE.addSupportedBlock(VERY_HOT_CAMPFIRE);
        UseItemCallback.EVENT.register((ply, world, hand) -> {
            if(world.isClientSide()) return InteractionResult.PASS;

            ItemStack stack = ply.getItemInHand(hand);
            if(ply.gameMode() == GameType.SPECTATOR || !stack.is(Items.STICK)) {
                return InteractionResult.PASS;
            }
            HitResult result = ply.pick(ply.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), 0, true);
            if (result.getType() != HitResult.Type.BLOCK) {
                return InteractionResult.PASS;
            }
            BlockHitResult r = (BlockHitResult) result;
            BlockState blockState = world.getBlockState(r.getBlockPos());
            FluidState fluidState = world.getFluidState(r.getBlockPos());
            if(blockState.is(VERY_HOT_CAMPFIRE)) {
                stack.shrink(1);
                ply.setRemainingFireTicks(160);
                return InteractionResult.CONSUME;
            }
            if(blockState.is(Blocks.FIRE) || blockState.is(Blocks.LAVA) || fluidState.is(Fluids.LAVA) ||
                    (blockState.is(BlockTags.CAMPFIRES) && blockState.getValue(CampfireBlock.LIT))) {
                ItemStack newStack = new ItemStack(BURNING_STICK);
                newStack.set(START_TICK, world.getGameTime());
                newStack.set(BURN_TIME, 40);
                if(stack.getCount() == 1) {
                    ply.setItemInHand(hand, newStack);
                } else {
                    stack.shrink(1);
                    ply.addItem(newStack);
                }
                ply.setRemainingFireTicks(100);
                return InteractionResult.CONSUME;
            }
            if(blockState.is(Blocks.WATER) || fluidState.is(Fluids.WATER)) {
                ItemStack newStack = new ItemStack(WATER_DIPPED_STICK);
                if(stack.getCount() == 1) {
                    ply.setItemInHand(hand, newStack);
                } else {
                    stack.shrink(1);
                    ply.addItem(newStack);
                }
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        });
    }

    public static Item registerItem(String name, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        return register(BuiltInRegistries.ITEM, Registries.ITEM, name, (key) -> itemFactory.apply(settings.setId(key)));
    }

    public static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        return register(BuiltInRegistries.BLOCK, Registries.BLOCK, name, (key) -> blockFactory.apply(properties.setId(key)));
    }

    public static <T> DataComponentType<T> registerComponent(String name, UnaryOperator<DataComponentType.Builder<T>> unaryOperator) {
        return register(BuiltInRegistries.DATA_COMPONENT_TYPE, Registries.DATA_COMPONENT_TYPE, name, (key) -> unaryOperator.apply(DataComponentType.builder()).build());
    }

    public static <T, A extends T> A register(Registry<T> registry, ResourceKey<? extends Registry<T>> type, String name, Function<ResourceKey<T>, A> function) {
        ResourceKey<T> key = ResourceKey.create(type, Identifier.fromNamespaceAndPath(MOD_ID, name));
        A value = function.apply(key);
        Registry.register(registry, key, value);
        return value;
    }
}
