package com.morecolordragon;

import com.morecolordragon.network.ModNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import net.neoforged.fml.config.ModConfig;

@Mod(MoreColorDragon.MOD_ID)
public class MoreColorDragon {
    public static final String MOD_ID = "morecolordragon";

    public MoreColorDragon(IEventBus modEventBus, ModContainer container, Dist dist) {
        container.registerConfig(ModConfig.Type.COMMON, com.morecolordragon.ModConfig.COMMON_SPEC);

        // Register network payloads on the mod event bus
        modEventBus.addListener(ModNetwork::register);
        if (dist == Dist.CLIENT) {
            com.morecolordragon.client.ClientModEvents.register(modEventBus);
        }

        com.morecolordragon.item.ModDataComponents.DATA_COMPONENT_TYPES.register(modEventBus);
        com.morecolordragon.item.ModItems.ITEMS.register(modEventBus);
        com.morecolordragon.item.ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        com.morecolordragon.recipe.ModRecipes.SERIALIZERS.register(modEventBus);
    }
}
