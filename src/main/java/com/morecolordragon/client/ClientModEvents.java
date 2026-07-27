package com.morecolordragon.client;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.item.ModItems;
import com.morecolordragon.item.PaintGunItem;
import net.minecraft.util.Identifier;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ClientModEvents {

    public static final KeyBinding RELOAD_KEY = new KeyBinding(
            "key.morecolordragon.reload",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "category.morecolordragon.keys"
    );

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        modEventBus.addListener(ClientModEvents::onClientSetup);
        modEventBus.addListener(ClientModEvents::onRegisterKeyMappings);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.client.item.ModelPredicateProviderRegistry.register(ModItems.PAINT_GUN.get(), Identifier.of(MoreColorDragon.MOD_ID, "ammo"),
                    (stack, level, entity, seed) -> PaintGunItem.getAmmo(stack) > 0 ? 1.0F : 0.0F);
        });
    }

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RELOAD_KEY);
    }
}
