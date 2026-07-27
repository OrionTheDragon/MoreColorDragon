package com.morecolordragon.event;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.command.ColorCommands;
import com.morecolordragon.command.ModCommands;
import com.morecolordragon.mechanics.DragonColorManager;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = MoreColorDragon.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClient) return;
        if (event.getEntity() instanceof DragonBaseEntity dragon) {
            DragonColorManager.initializeDragonColor(dragon);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof DragonBaseEntity dragon) {
            if (event.getEntity() instanceof ServerPlayerEntity player) {
                DragonColorManager.syncTo(player, dragon);
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ColorCommands.register(event.getDispatcher());
        ModCommands.register(event.getDispatcher());
    }
}
