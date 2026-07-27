package com.morecolordragon.mixin;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.DragonEggEntity;
import com.morecolordragon.mechanics.DragonColorManager;
import com.morecolordragon.mechanics.ParentTrackingEgg;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

@Mixin(value = DragonEggEntity.class)
public class DragonEggEntityMixin implements ParentTrackingEgg {

    @Unique
    private UUID morecolordragon$motherId;

    @Unique
    private UUID morecolordragon$fatherId;

    @Override
    public UUID morecolordragon$getMotherId() {
        return this.morecolordragon$motherId;
    }

    @Override
    public void morecolordragon$setMotherId(UUID uuid) {
        this.morecolordragon$motherId = uuid;
    }

    @Override
    public UUID morecolordragon$getFatherId() {
        return this.morecolordragon$fatherId;
    }

    @Override
    public void morecolordragon$setFatherId(UUID uuid) {
        this.morecolordragon$fatherId = uuid;
    }

    @Redirect(method = "updateEggCondition", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
    private boolean morecolordragon$spawnBabyAndInheritGenetics(World world, Entity entity) {
        if (entity instanceof DragonBaseEntity baby) {
            UUID motherId = this.morecolordragon$motherId;
            UUID fatherId = this.morecolordragon$fatherId;
            if (motherId != null && fatherId != null) {
                DragonColorManager.transferEggGenetics(world.getServer(), ((net.minecraft.entity.Entity) (Object) this).getUuid(), baby);
            }
        }
        return world.spawnEntity(entity);
    }
}
