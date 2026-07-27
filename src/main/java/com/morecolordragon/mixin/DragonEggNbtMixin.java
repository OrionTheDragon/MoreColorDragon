package com.morecolordragon.mixin;

import com.morecolordragon.mechanics.ParentTrackingEgg;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class DragonEggNbtMixin {

    @Inject(method = {"writeCustomDataToNbt", "addAdditionalSaveData"}, at = @At("RETURN"), remap = false)
    private void morecolordragon$writeParentsToNbt(NbtCompound tag, CallbackInfo ci) {
        if ((Object)this instanceof ParentTrackingEgg egg) {
            if (egg.morecolordragon$getMotherId() != null) {
                tag.putUuid("MotherUUID", egg.morecolordragon$getMotherId());
            }
            if (egg.morecolordragon$getFatherId() != null) {
                tag.putUuid("FatherUUID", egg.morecolordragon$getFatherId());
            }
        }
    }

    @Inject(method = {"readCustomDataFromNbt", "readAdditionalSaveData"}, at = @At("RETURN"), remap = false)
    private void morecolordragon$readParentsFromNbt(NbtCompound tag, CallbackInfo ci) {
        if ((Object)this instanceof ParentTrackingEgg egg) {
            if (tag.containsUuid("MotherUUID")) {
                egg.morecolordragon$setMotherId(tag.getUuid("MotherUUID"));
            }
            if (tag.containsUuid("FatherUUID")) {
                egg.morecolordragon$setFatherId(tag.getUuid("FatherUUID"));
            }
        }
    }
}
