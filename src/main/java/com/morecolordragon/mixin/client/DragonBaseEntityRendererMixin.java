package com.morecolordragon.mixin.client;

import com.morecolordragon.client.DragonCustomEyesFeatureRenderer;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.render.entity.DragonBaseEntityRenderer;
import com.iafenvoy.uranus.client.model.TabulaModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DragonBaseEntityRenderer.class)
public abstract class DragonBaseEntityRendererMixin<T extends DragonBaseEntity> extends MobEntityRenderer<T, TabulaModel<T>> {

    public DragonBaseEntityRendererMixin(EntityRendererFactory.Context context, TabulaModel<T> entityModel, float shadowRadius) {
        super(context, entityModel, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void morecolordragon$addCustomEyesFeature(EntityRendererFactory.Context context, TabulaModel<T> model, CallbackInfo ci) {
        this.addFeature(new DragonCustomEyesFeatureRenderer<>(this));
    }
}
