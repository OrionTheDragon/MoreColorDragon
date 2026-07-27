package com.morecolordragon.client;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.mechanics.DragonVariantConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DragonColorTextureBlender {

    private static final Logger LOGGER = LogManager.getLogger(MoreColorDragon.MOD_ID);
    private static final Map<String, Identifier> BLENDED_CACHE = new ConcurrentHashMap<>();

    // Cached reflection for DragonCare Dirt mechanics
    private static Class<?> dirtCacheClass = null;
    private static java.lang.reflect.Method dirtGetMethod = null;
    private static boolean dirtReflectionAttempted = false;

    private DragonColorTextureBlender() {}

    private static int getDirtLevel(java.util.UUID dragonId) {
        if (!dirtReflectionAttempted) {
            dirtReflectionAttempted = true;
            try {
                dirtCacheClass = Class.forName("com.dragoncare.client.ClientDirtCache");
                dirtGetMethod = dirtCacheClass.getMethod("get", java.util.UUID.class);
            } catch (Exception ignored) {
            }
        }
        if (dirtGetMethod != null) {
            try {
                return (Integer) dirtGetMethod.invoke(null, dragonId);
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    /**
     * Retrieves or dynamically generates a color-blended texture.
     */
    public static Identifier getOrCreateBlendedTexture(Identifier baseId, String dragonType, String abdomen, String back, String sides, int stage, java.util.UUID dragonId) {
        int dirtLevel = getDirtLevel(dragonId);

        if ("none".equals(abdomen) && "none".equals(back) && "none".equals(sides) && dirtLevel <= 0) {
            return baseId;
        }

        String cacheKey = baseId.toString() + "_color_" + abdomen + "_" + back + "_" + sides + "_s" + stage + "_d" + dirtLevel;
        Identifier cached = BLENDED_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        ResourceManager resourceManager = client.getResourceManager();

        // 1. Load the original dragon texture
        Optional<Resource> baseResource = resourceManager.getResource(baseId);
        if (baseResource.isEmpty()) {
            LOGGER.warn("Could not find base resource: {}", baseId);
            return baseId;
        }

        try {
            NativeImage baseImage;
            try (InputStream in = baseResource.get().getInputStream()) {
                baseImage = NativeImage.read(in);
            }

            int baseW = baseImage.getWidth();
            int baseH = baseImage.getHeight();

            // 2. Blend abdomen if not none.
            // Папку берём по стихии ЦВЕТА (а не дракона), иначе кросс-перекрас (напр. ice→gold)
            // указывает на несуществующий файл и тихо ничего не красит.
            if (!"none".equals(abdomen)) {
                String element = DragonVariantConfig.getColorElement(abdomen, dragonType);
                Identifier overlayId = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + element + "/option_abdomen/" + abdomen + "_" + stage + ".png");
                blendOverlay(resourceManager, baseImage, baseW, baseH, overlayId, dragonType, element);
            }

            // 3. Blend back if not none
            if (!"none".equals(back)) {
                String element = DragonVariantConfig.getColorElement(back, dragonType);
                Identifier overlayId = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + element + "/option_back/" + back + "_" + stage + ".png");
                blendOverlay(resourceManager, baseImage, baseW, baseH, overlayId, dragonType, element);
            }

            // 4. Blend sides if not none
            if (!"none".equals(sides)) {
                String element = DragonVariantConfig.getColorElement(sides, dragonType);
                Identifier overlayId = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + element + "/option_sides_and_base/" + sides + "_" + stage + ".png");
                blendOverlay(resourceManager, baseImage, baseW, baseH, overlayId, dragonType, element);
            }
            
            // 5. Blend dirt if present
            if (dirtLevel > 0) {
                Identifier dirtId = Identifier.of("dragoncare", "textures/entity/overlay/dirt_" + dirtLevel + ".png");
                blendOverlay(resourceManager, baseImage, baseW, baseH, dirtId, dragonType, dragonType);
            }

            // 6. Wrap base image in a NativeImageBackedTexture and register it
            NativeImageBackedTexture blendedTexture = new NativeImageBackedTexture(baseImage);

            // Generate a unique identifier for the registered texture
            String safePath = baseId.getPath().replace("/", "_").replace(".png", "");
            Identifier blendedId = Identifier.of(MoreColorDragon.MOD_ID, "dynamic/colored_" + safePath + "_" + abdomen + "_" + back + "_" + sides + "_s" + stage + "_d" + dirtLevel);

            // Register texture with standard client TextureManager
            client.getTextureManager().registerTexture(blendedId, blendedTexture);

            BLENDED_CACHE.put(cacheKey, blendedId);
            LOGGER.debug("Successfully generated and registered dynamic colored/dirt texture: {}", blendedId);
            return blendedId;

        } catch (IOException e) {
            LOGGER.error("Failed to dynamically blend colors/dirt for base {}: {}", baseId, e.getMessage(), e);
            return baseId;
        }
    }

    private static void blendOverlay(ResourceManager resourceManager, NativeImage baseImage, int baseW, int baseH, Identifier overlayId, String dragonType, String overlayElement) {
        Optional<Resource> overlayResource = resourceManager.getResource(overlayId);
        if (overlayResource.isEmpty()) {
            LOGGER.warn("Could not find overlay resource: {}", overlayId);
            return;
        }

        try (InputStream in = overlayResource.get().getInputStream();
             NativeImage overlayImage = NativeImage.read(in)) {

            NativeImage processedOverlay = overlayImage;

            if (!dragonType.equals(overlayElement)) {
                String maskColor = "abyssal_ice";
                if (dragonType.equals("firedragon")) maskColor = "coral_heat";
                else if (dragonType.equals("lightningdragon")) maskColor = "black_hole";

                String[] pathParts = overlayId.getPath().split("/");
                if (pathParts.length >= 5) {
                    String optionPart = pathParts[3];
                    String fileName = pathParts[4];
                    String stageStr = fileName.substring(fileName.lastIndexOf('_') + 1); // e.g. "3.png"
                    Identifier maskId = Identifier.of(MoreColorDragon.MOD_ID, "textures/entity/" + dragonType + "/" + optionPart + "/" + maskColor + "_" + stageStr);

                    Optional<Resource> maskResource = resourceManager.getResource(maskId);
                    if (maskResource.isPresent()) {
                        try (InputStream maskIn = maskResource.get().getInputStream();
                             NativeImage maskImage = NativeImage.read(maskIn)) {
                            processedOverlay = TextureMorpher.morph(overlayImage, maskImage);
                        } catch (Exception e) {
                            LOGGER.error("Error reading mask {}: {}", maskId, e.getMessage());
                        }
                    } else {
                        LOGGER.warn("Could not find mask for morphing: {}", maskId);
                    }
                }
            }

            int overlayW = processedOverlay.getWidth();
            int overlayH = processedOverlay.getHeight();

            // Calculate uniform scale based on width to maintain aspect ratio
            float scale = (float) baseW / overlayW;

            for (int y = 0; y < baseH; y++) {
                for (int x = 0; x < baseW; x++) {
                    int ox = (int) (x / scale);
                    int oy = (int) (y / scale);

                    // Skip if out of bounds of the overlay (e.g. base image is taller than overlay in relative aspect ratio)
                    if (ox >= overlayW || oy >= overlayH || ox < 0 || oy < 0) {
                        continue;
                    }

                    int baseCol = baseImage.getColor(x, y);
                    int overlayCol = processedOverlay.getColor(ox, oy);

                    int blendedCol = blendPixels(baseCol, overlayCol);
                    baseImage.setColor(x, y, blendedCol);
                }
            }

            if (processedOverlay != overlayImage) {
                processedOverlay.close();
            }
        } catch (IOException e) {
            LOGGER.error("Error blending overlay {}: {}", overlayId, e.getMessage());
        }
    }

    private static int blendPixels(int baseColor, int overlayColor) {
        int aO = (overlayColor >> 24) & 0xFF;
        if (aO == 0) {
            return baseColor;
        }
        if (aO == 255) {
            return overlayColor;
        }

        int aB = (baseColor >> 24) & 0xFF;
        int rB = baseColor & 0xFF;
        int gB = (baseColor >> 8) & 0xFF;
        int bB = (baseColor >> 16) & 0xFF;

        int rO = overlayColor & 0xFF;
        int gO = (overlayColor >> 8) & 0xFF;
        int bO = (overlayColor >> 16) & 0xFF;

        int aOut = aO + (aB * (255 - aO) / 255);
        if (aOut == 0) {
            return 0;
        }

        int rOut = (rO * aO + rB * aB * (255 - aO) / 255) / aOut;
        int gOut = (gO * aO + gB * aB * (255 - aO) / 255) / aOut;
        int bOut = (bO * aO + bB * aB * (255 - aO) / 255) / aOut;

        rOut = Math.min(255, Math.max(0, rOut));
        gOut = Math.min(255, Math.max(0, gOut));
        bOut = Math.min(255, Math.max(0, bOut));
        aOut = Math.min(255, Math.max(0, aOut));

        return (aOut << 24) | (bOut << 16) | (gOut << 8) | rOut;
    }

    /** Очистка кеша динамических текстур при выходе из мира (см. ClientTickHandler#onClientLogout). */
    public static void clearCache() {
        MinecraftClient client = MinecraftClient.getInstance();
        for (Identifier textureId : BLENDED_CACHE.values()) {
            client.getTextureManager().destroyTexture(textureId);
        }
        BLENDED_CACHE.clear();
    }
}
