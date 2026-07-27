package com.morecolordragon.mixin;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.DragonEggEntity;
import com.iafenvoy.iceandfire.entity.ai.DragonAIMateGoal;
import com.morecolordragon.mechanics.ParentTrackingEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DragonAIMateGoal.class, remap = false)
public class DragonAIMateGoalMixin {

    @Shadow
    private DragonBaseEntity dragon;

    @Shadow
    private DragonBaseEntity targetMate;

    @Redirect(method = "spawnBaby", at = @At(value = "INVOKE", target = "Lcom/iafenvoy/iceandfire/entity/DragonBaseEntity;createEgg()Lcom/iafenvoy/iceandfire/entity/DragonEggEntity;"))
    private DragonEggEntity morecolordragon$setParentsOnEgg(DragonBaseEntity mother) {
        DragonEggEntity egg = mother.createEgg();
        if (egg instanceof ParentTrackingEgg trackingEgg) {
            if (mother != null && this.targetMate != null) {
                trackingEgg.morecolordragon$setMotherId(mother.getUuid());
                trackingEgg.morecolordragon$setFatherId(this.targetMate.getUuid());

                if (!mother.getWorld().isClient && mother.getServer() != null) {
                    String type = "firedragon";
                    if (mother instanceof com.iafenvoy.iceandfire.entity.IceDragonEntity) type = "icedragon";
                    else if (mother instanceof com.iafenvoy.iceandfire.entity.LightningDragonEntity) type = "lightningdragon";

                    com.morecolordragon.mechanics.DragonColorState.ColorData childData = 
                        com.morecolordragon.mechanics.DragonColorManager.rollGeneticsForEgg(
                            mother.getServer(), egg.getUuid(), mother.getUuid(), this.targetMate.getUuid(), type
                        );

                    if (!com.morecolordragon.command.ModCommands.DEBUG_PLAYERS.isEmpty()) {
                        int geneStrength = com.morecolordragon.ModConfig.COMMON.geneInfluenceStrength.get();
                        boolean disableElement = com.morecolordragon.ModConfig.COMMON.disableElementCheck.get();

                        net.minecraft.text.MutableText msg = net.minecraft.text.Text.translatable("morecolordragon.debug.mating", 
                            egg.getUuid().toString(),
                            net.minecraft.text.Text.translatable("color.morecolordragon." + childData.abdomenColor).getString(),
                            net.minecraft.text.Text.translatable("color.morecolordragon." + childData.backColor).getString(),
                            net.minecraft.text.Text.translatable("color.morecolordragon." + childData.sidesColor).getString(),
                            net.minecraft.text.Text.translatable("color.morecolordragon." + childData.leftEyeColor).getString(),
                            net.minecraft.text.Text.translatable("color.morecolordragon." + childData.rightEyeColor).getString(),
                            geneStrength, disableElement
                        );

                        for (java.util.UUID adminId : com.morecolordragon.command.ModCommands.DEBUG_PLAYERS) {
                            net.minecraft.server.network.ServerPlayerEntity admin = mother.getServer().getPlayerManager().getPlayer(adminId);
                            if (admin != null) {
                                admin.sendMessage(msg, false);
                            }
                        }
                    }
                }
            }
        }
        return egg;
    }
}
