package com.morecolordragon.mixin.client;

import com.morecolordragon.client.ClientColorCache;
import com.morecolordragon.client.DragonColorTextureBlender;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import com.iafenvoy.iceandfire.render.texture.DragonTextureProvider;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DragonTextureProvider.class, priority = 1100)
public class DragonTextureProviderMixin {

    @Unique
    private static final Logger morecolordragon$LOGGER = LogManager.getLogger("morecolordragon");
    @Unique
    private static boolean morecolordragon$loggedOnce = false;

    @Inject(method = "getTextureByEntity", at = @At("RETURN"), cancellable = true, remap = false)
    private void morecolordragon$applyColorTexture(DragonBaseEntity dragon, CallbackInfoReturnable<Identifier> cir) {
        if (!(dragon instanceof FireDragonEntity) && !(dragon instanceof IceDragonEntity) && !(dragon instanceof LightningDragonEntity)) {
            return;
        }

        if (dragon.isModelDead() && dragon.getDeathStage() >= dragon.getAgeInDays() / 10) {
            return; // Don't apply custom colors to skeletons
        }

        ClientColorCache.ColorData data = ClientColorCache.get(dragon.getUuid());
        String abdomen = data != null ? data.abdomen : "none";
        String back = data != null ? data.back : "none";
        String sides = data != null ? data.sides : "none";

        if (com.morecolordragon.client.gui.PaintGunScreen.activeScreen != null) {
            com.morecolordragon.client.gui.PaintGunScreen pgs = com.morecolordragon.client.gui.PaintGunScreen.activeScreen;
            if (pgs.getDragon() != null && pgs.getDragon().getUuid().equals(dragon.getUuid())) {
                abdomen = pgs.getSelectedAbdomen().isEmpty() ? abdomen : pgs.getSelectedAbdomen();
                back = pgs.getSelectedBack().isEmpty() ? back : pgs.getSelectedBack();
                sides = pgs.getSelectedSides().isEmpty() ? sides : pgs.getSelectedSides();
            }
        }

        Identifier original = cir.getReturnValue();
        int stage = dragon.getDragonStage();
        
        String type = "firedragon";
        if (dragon instanceof IceDragonEntity) type = "icedragon";
        else if (dragon instanceof LightningDragonEntity) type = "lightningdragon";
        
        if (!morecolordragon$loggedOnce) {
            morecolordragon$LOGGER.debug("[MoreColorDragon MIXIN] Applying color for {} {}: abdomen={}, back={}, sides={}, stage={}, baseTexture={}",
                    type, dragon.getUuid(), abdomen, back, sides, stage, original);
            morecolordragon$loggedOnce = true;
        }
        
        Identifier blended = DragonColorTextureBlender.getOrCreateBlendedTexture(
                original, type, abdomen, back, sides, stage, dragon.getUuid()
        );
        cir.setReturnValue(blended);
    }
}
