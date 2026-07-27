package com.morecolordragon.network;

import com.morecolordragon.client.ClientColorCache;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(
                DragonColorSyncPayload.ID,
                DragonColorSyncPayload.CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ClientColorCache.put(payload.dragonId(), payload.abdomen(), payload.back(), payload.sides(), payload.leftEye(), payload.rightEye(), payload.origAbdomen(), payload.origBack(), payload.origSides(), payload.origLeftEye(), payload.origRightEye())
                )
        );

        registrar.playToServer(
                ReloadGunPayload.ID,
                ReloadGunPayload.CODEC,
                ReloadGunPayload::handle
        );

        registrar.playToServer(
                PaintDragonPayload.ID,
                PaintDragonPayload.CODEC,
                PaintDragonPayload::handle
        );
    }
}
