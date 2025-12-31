package com.dolphin2point0.prometheus.mixin;

import com.dolphin2point0.prometheus.Config;
import com.dolphin2point0.prometheus.Prometheus;
import com.dolphin2point0.prometheus.block.CampfireListener;
import com.dolphin2point0.prometheus.block.VeryHotCampfire;
import com.dolphin2point0.prometheus.duck.CampfireBlockEntityDuck;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEventListener;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CampfireBlockEntity.class)
public class CampfireBlockEntityMixin extends BlockEntity implements GameEventListener.Provider<CampfireListener>, CampfireBlockEntityDuck {
    @Unique
    public double prometheus$heat = 0;

    public CampfireBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Inject(method = "cookTick", at = @At("HEAD"))
    private static void heatTicker(ServerLevel level, BlockPos pos, BlockState state, CampfireBlockEntity campfire,
                                   RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> check, CallbackInfo ci) {
        CampfireBlockEntityMixin mCampfire = ((CampfireBlockEntityMixin) (Object) campfire);
        mCampfire.prometheus$heat -= Config.heatLossPerSecond / 20;
        mCampfire.prometheus$heat = Math.max(mCampfire.prometheus$heat, 0);

        if(!state.is(Prometheus.VERY_HOT_CAMPFIRE) && mCampfire.prometheus$heat >= Config.veryHotCampfireHeat) {
            Prometheus.LOGGER.info("replacing with a very hot campfire!");
            level.getServer().execute(() -> level.setBlock(pos, VeryHotCampfire.getVeryHotCampfireEquivalent(state), 2, 0));

        }

        if(state.is(Prometheus.VERY_HOT_CAMPFIRE) && mCampfire.prometheus$heat < Config.veryHotCampfireHeat - (Config.breathHeatAmount + 1)) {
            level.getServer().execute(() -> level.setBlock(pos, VeryHotCampfire.getCampfireEquivalent(state), 2, 0));
        }
    }

    @Override
    public CampfireListener getListener() {
        return new CampfireListener((CampfireBlockEntity) (Object) this);
    }

    @Intrinsic(displace = true)
    @Override
    public void prometheus$recieveBreath() {
        if(!this.getBlockState().getValue(CampfireBlock.LIT)) {
            return;
        }

        prometheus$heat += Config.breathHeatAmount;
        prometheus$heat = Math.min(prometheus$heat, 200);
        Prometheus.LOGGER.info("Recieved breath! The current heat is " + prometheus$heat + ".");
    }
}
