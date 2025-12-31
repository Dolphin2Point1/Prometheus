package com.dolphin2point0.prometheus.voice;

import com.dolphin2point0.prometheus.Config;
import com.dolphin2point0.prometheus.Prometheus;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Largely based on (copied from) Voicechat Interaction
public class VoicePlugin implements VoicechatPlugin {
    @Nullable
    public static VoicechatApi api;

    @Nullable
    private OpusDecoder decoder;

    private static ConcurrentHashMap<UUID, Long> cooldowns;

    @Override
    public String getPluginId() {
        return Prometheus.MOD_ID;
    }

    @Override
    public void initialize(VoicechatApi api) {
        VoicePlugin.api = api;
        cooldowns = new ConcurrentHashMap<>();
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, this::onServerStarted);
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicPacket);
    }

    private void onServerStarted(VoicechatServerStartedEvent event) {
        api = event.getVoicechat();
    }

    private void onMicPacket(MicrophonePacketEvent event) {
        VoicechatConnection senderConnection = event.getSenderConnection();
        if (senderConnection == null) {
            return;
        }

        if (event.getPacket().getOpusEncodedData().length <= 0) {
            // Don't trigger any events when stopping to talk
            return;
        }

        if (!(senderConnection.getPlayer().getPlayer() instanceof Player player)) {
            Prometheus.LOGGER.warn("Received microphone packets from non-player");
            return;
        }

        if(player.level().isClientSide()) {
            return;
        }

        if (decoder == null) {
            decoder = event.getVoicechat().createDecoder();
        }

        decoder.resetState();
        short[] decoded = decoder.decode(event.getPacket().getOpusEncodedData());
        double audioLevel = AudioUtils.calculateAudioLevel(decoded);

        if (audioLevel < Config.breathThreshold) {
            return;
        }

        player.level().getServer().execute(() -> {
            if(activate(player)) {
                player.gameEvent(Prometheus.LARGE_BREATH_EVENT);
            }
        });
    }

    private boolean activate(Player player) {
        Long lastTimestamp = cooldowns.get(player.getUUID());
        long currentTime = player.level().getGameTime();
        if (lastTimestamp == null || currentTime - lastTimestamp > Config.breathCooldown * 20L) {
            cooldowns.put(player.getUUID(), currentTime);
            return true;
        }
        return false;
    }
}
