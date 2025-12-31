package com.dolphin2point0.prometheus.client;

import com.dolphin2point0.prometheus.Prometheus;
import com.dolphin2point0.prometheus.item.BurningStickItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;

public class PrometheusClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_WORLD_TICK.register((l) -> BurningStickItem.CLIENT_GAME_TIME = l.getGameTime());
        BlockRenderLayerMap.putBlock(Prometheus.VERY_HOT_CAMPFIRE, ChunkSectionLayer.CUTOUT);
    }
}
