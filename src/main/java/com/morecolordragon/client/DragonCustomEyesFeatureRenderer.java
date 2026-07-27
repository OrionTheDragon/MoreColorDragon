package com.morecolordragon.client;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.mechanics.DragonVariantConfig;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import com.iafenvoy.uranus.client.model.TabulaModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class DragonCustomEyesFeatureRenderer<T extends DragonBaseEntity> extends FeatureRenderer<T, TabulaModel<T>> {

    public DragonCustomEyesFeatureRenderer(MobEntityRenderer<T, TabulaModel<T>> context) {
        super(context);
    }

    private String getDragonTypeStr(T dragon) {
        if (dragon instanceof IceDragonEntity) return "icedragon";
        if (dragon instanceof LightningDragonEntity) return "lightningdragon";
        return "firedragon";
    }

    private String getDefaultEye(T dragon) {
        if (dragon instanceof IceDragonEntity) return "blue";
        if (dragon instanceof LightningDragonEntity) return "new_blue";
        return "green";
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        // Render custom eyes only when the dragon is awake and standard eyes should render
        if (!entity.shouldRenderEyes()) {
            return;
        }

        if (!(entity instanceof FireDragonEntity) && !(entity instanceof IceDragonEntity) && !(entity instanceof LightningDragonEntity)) {
            return;
        }

        ClientColorCache.ColorData data = ClientColorCache.get(entity.getUuid());
        String leftColor = data != null ? data.leftEye.toLowerCase() : "";
        String rightColor = data != null ? data.rightEye.toLowerCase() : "";

        if (com.morecolordragon.client.gui.PaintGunScreen.activeScreen != null) {
            com.morecolordragon.client.gui.PaintGunScreen pgs = com.morecolordragon.client.gui.PaintGunScreen.activeScreen;
            if (pgs.getDragon() != null && pgs.getDragon().getUuid().equals(entity.getUuid())) {
                leftColor = pgs.getSelectedLeftEye().isEmpty() ? leftColor : pgs.getSelectedLeftEye().toLowerCase();
                rightColor = pgs.getSelectedRightEye().isEmpty() ? rightColor : pgs.getSelectedRightEye().toLowerCase();
            }
        }

        if (leftColor.isEmpty() && rightColor.isEmpty()) {
            return;
        }

        int stage = entity.getDragonStage();
        
        String dragonType = getDragonTypeStr(entity);
        String defaultEye = getDefaultEye(entity);

        // 1. Render left eye.
        // Цвет глаза может принадлежать другой стихии (кросс-перекрас) — папку берём по стихии
        // ЦВЕТА; если такой текстуры нет, откатываемся к дефолтному глазу в стихии самого дракона.
        String leftElement = DragonVariantConfig.getEyeElement(leftColor, dragonType);
        Identifier leftEyeTexture = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + leftElement + "/eyes/left_" + leftColor + "_eyes_" + stage + ".png");
        if (!MinecraftClient.getInstance().getResourceManager().getResource(leftEyeTexture).isPresent()) {
            leftEyeTexture = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + dragonType + "/eyes/left_" + defaultEye + "_eyes_" + stage + ".png");
        }
        if (MinecraftClient.getInstance().getResourceManager().getResource(leftEyeTexture).isPresent()) {
            // Нормализуем прозрачные пиксели (белые → чёрные), иначе аддитивный слой getEyes()
            // засвечивает всю модель белым и ломает предпросмотр.
            Identifier leftEye = EyeTextureNormalizer.normalize(leftEyeTexture);
            // Pass 1: Standard alpha-blended layer (draws pupil and base iris over the body color)
            this.getContextModel().render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(leftEye)), light, OverlayTexture.DEFAULT_UV, -1);
            // Pass 2: Additive glowing layer (glows the iris, leaves pupil black)
            this.getContextModel().render(matrices, vertexConsumers.getBuffer(RenderLayer.getEyes(leftEye)), 15728880, OverlayTexture.DEFAULT_UV, -1);
        }

        // 2. Render right eye
        String rightElement = DragonVariantConfig.getEyeElement(rightColor, dragonType);
        Identifier rightEyeTexture = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + rightElement + "/eyes/right_" + rightColor + "_eyes_" + stage + ".png");
        if (!MinecraftClient.getInstance().getResourceManager().getResource(rightEyeTexture).isPresent()) {
            rightEyeTexture = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + dragonType + "/eyes/right_" + defaultEye + "_eyes_" + stage + ".png");
        }
        if (MinecraftClient.getInstance().getResourceManager().getResource(rightEyeTexture).isPresent()) {
            Identifier rightEye = EyeTextureNormalizer.normalize(rightEyeTexture);
            // Pass 1: Standard alpha-blended layer (draws pupil and base iris over the body color)
            this.getContextModel().render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(rightEye)), light, OverlayTexture.DEFAULT_UV, -1);
            // Pass 2: Additive glowing layer (glows the iris, leaves pupil black)
            this.getContextModel().render(matrices, vertexConsumers.getBuffer(RenderLayer.getEyes(rightEye)), 15728880, OverlayTexture.DEFAULT_UV, -1);
        }
    }
}
