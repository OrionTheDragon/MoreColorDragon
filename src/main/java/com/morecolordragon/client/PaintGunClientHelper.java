package com.morecolordragon.client;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.morecolordragon.client.gui.PaintGunScreen;
import net.minecraft.client.MinecraftClient;

public class PaintGunClientHelper {
    public static void openPaintGunScreen(DragonBaseEntity dragon) {
        MinecraftClient.getInstance().setScreen(new PaintGunScreen(dragon));
    }
}
