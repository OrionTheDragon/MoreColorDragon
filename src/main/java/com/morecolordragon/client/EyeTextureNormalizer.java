package com.morecolordragon.client;

import com.morecolordragon.MoreColorDragon;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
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

/**
 * Глаза драконов в MoreColorDragon хранят полностью прозрачные пиксели как БЕЛЫЕ
 * (RGB = 255,255,255, alpha = 0). Слой {@code RenderLayer.getEyes(...)} — аддитивный и
 * игнорирует альфу, поэтому такие «прозрачные» пиксели добавляют белый цвет по всей модели
 * дракона. Это и есть белая «засветка»/линии, ломающие предпросмотр как в меню Ice and Fire CE,
 * так и в аддоне (фича глаз через миксин добавлена в рендерер дракона и работает во всех контекстах).
 *
 * <p>Здесь мы один раз нормализуем текстуру: каждый пиксель с alpha == 0 переводим в полностью
 * прозрачный чёрный (0x00000000). Аддитивный слой тогда добавляет ноль, а cutout-слой не даёт
 * белой каймы по краям UV. Видимые (непрозрачные) пиксели — сам зрачок/радужка — не трогаем.</p>
 *
 * <p>Результат кешируется по исходному {@link Identifier}; динамический id детерминирован, поэтому
 * повторная регистрация просто перезаписывает текстуру (без неограниченного роста). Кеш очищается
 * при выходе из мира — см. {@code ClientTickHandler#onClientLogout}.</p>
 */
public final class EyeTextureNormalizer {

    private static final Logger LOGGER = LogManager.getLogger(MoreColorDragon.MOD_ID);
    private static final Map<Identifier, Identifier> CACHE = new ConcurrentHashMap<>();

    private EyeTextureNormalizer() {}

    /**
     * Возвращает id нормализованной (прозрачное → чёрное) копии текстуры. При любой ошибке
     * безопасно возвращает исходный id, чтобы не ломать рендер.
     */
    public static Identifier normalize(Identifier sourceId) {
        Identifier cached = CACHE.get(sourceId);
        if (cached != null) {
            return cached;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        ResourceManager resourceManager = client.getResourceManager();
        Optional<Resource> resource = resourceManager.getResource(sourceId);
        if (resource.isEmpty()) {
            return sourceId;
        }

        try {
            NativeImage image;
            try (InputStream in = resource.get().getInputStream()) {
                image = NativeImage.read(in);
            }

            int w = image.getWidth();
            int h = image.getHeight();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int color = image.getColor(x, y);
                    // Старший байт — альфа (формат ABGR / 0xAABBGGRR). Полностью прозрачные
                    // пиксели обнуляем целиком, чтобы убрать «белый» RGB под нулевой альфой.
                    if (((color >> 24) & 0xFF) == 0) {
                        image.setColor(x, y, 0);
                    }
                }
            }

            String safePath = sourceId.getPath().replace("/", "_").replace(".png", "");
            Identifier normalizedId = Identifier.of(MoreColorDragon.MOD_ID, "dynamic/eye_" + safePath);
            client.getTextureManager().registerTexture(normalizedId, new NativeImageBackedTexture(image));
            CACHE.put(sourceId, normalizedId);
            return normalizedId;

        } catch (IOException e) {
            LOGGER.error("Failed to normalize eye texture {}: {}", sourceId, e.getMessage());
            return sourceId;
        }
    }

    /** Очистка кеша при выходе из мира (см. {@code ClientTickHandler#onClientLogout}). */
    public static void clearCache() {
        MinecraftClient client = MinecraftClient.getInstance();
        for (Identifier textureId : CACHE.values()) {
            client.getTextureManager().destroyTexture(textureId);
        }
        CACHE.clear();
    }
}
