package com.dolphin2point0.prometheus.block;

import com.dolphin2point0.prometheus.Config;
import com.dolphin2point0.prometheus.Prometheus;
import com.dolphin2point0.prometheus.duck.CampfireBlockEntityDuck;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.gameevent.*;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CampfireListener implements GameEventListener {
    public CampfireBlockEntity blockEntity;
    public BlockPositionSource source;
    public float minCosine;

    public CampfireListener(CampfireBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
        this.source = new BlockPositionSource(blockEntity.getBlockPos());
        this.minCosine = Mth.cos(Math.toRadians(Config.maxFacingAngle));
    }

    @Override
    public PositionSource getListenerSource() {
        return source;
    }

    @Override
    public int getListenerRadius() {
        return 1;
    }

    @Override
    public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> gameEvent, GameEvent.Context context, Vec3 pos) {
        Entity source = context.sourceEntity();
        if(source == null) {
//            Prometheus.LOGGER.info("Recieved non-entity sound event.");
            return false;
        }
        if(!gameEvent.is(Prometheus.LARGE_BREATH_GAME_EVENT_ID)) {
//            Prometheus.LOGGER.info("Recieved non breath sound event.");
            return false;
        }
        Vec3 emitPosition = source.getEyePosition();
        Vec3 recievePosition = this.source.pos().getCenter();
        Vec3 recieveOffset = recievePosition.subtract(emitPosition);
        double dot = source.getViewVector(1.0f).dot(recieveOffset) / recieveOffset.length();

        if(dot < minCosine) {
//            Prometheus.LOGGER.info("Sound emitter is facing away from campfire.");
            return false;
        }

        if(isOccluded(level, emitPosition, recievePosition)) {
//            Prometheus.LOGGER.info("Sound emitter is occluded.");
            return false;
        }

        ((CampfireBlockEntityDuck) blockEntity).prometheus$recieveBreath();

        return true;
    }

    private static boolean isOccluded(Level level, Vec3 eventPos, Vec3 vibrationUserPos) {
        Vec3 vec3 = new Vec3(Mth.floor(eventPos.x) + 0.5, Mth.floor(eventPos.y) + 0.5, Mth.floor(eventPos.z) + 0.5);
        Vec3 vec32 = new Vec3(Mth.floor(vibrationUserPos.x) + 0.5, Mth.floor(vibrationUserPos.y) + 0.5, Mth.floor(vibrationUserPos.z) + 0.5);

        for (Direction direction : Direction.values()) {
            Vec3 vec33 = vec3.relative(direction, 1.0E-5F);
            if (level.isBlockInLine(new ClipBlockStateContext(vec33, vec32, blockState -> blockState.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType()
                    != HitResult.Type.BLOCK) {
                return false;
            }
        }

        return true;
    }
}
