package com.morecolordragon.client;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.network.ReloadGunPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.MinecraftClient;

@EventBusSubscriber(modid = MoreColorDragon.MOD_ID, value = Dist.CLIENT)
public class ClientTickHandler {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null && ClientModEvents.RELOAD_KEY.wasPressed()) {
            PacketDistributor.sendToServer(new ReloadGunPayload());
        }
    }

    /**
     * Чистим клиентские статические кеши при выходе из мира, чтобы они не накапливались
     * между подключениями (UUID драконов, динамические текстуры цвета и нормализованные глаза).
     */
    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientColorCache.clear();
        DragonColorTextureBlender.clearCache();
        EyeTextureNormalizer.clearCache();
    }
}
