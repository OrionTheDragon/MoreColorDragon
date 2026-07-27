package com.morecolordragon.client;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClientColorCache {
    private static final Logger LOGGER = LogManager.getLogger("morecolordragon");
    private static final Map<UUID, ColorData> CACHE = new ConcurrentHashMap<>();

    public static void put(UUID dragonId, String abdomen, String back, String sides, String leftEye, String rightEye, String origAbdomen, String origBack, String origSides, String origLeftEye, String origRightEye) {
        LOGGER.debug("[MoreColorDragon CLIENT] Received color sync for dragon {}: abdomen={}, back={}, sides={}, leftEye={}, rightEye={}",
                dragonId, abdomen, back, sides, leftEye, rightEye);
        CACHE.put(dragonId, new ColorData(abdomen, back, sides, leftEye, rightEye, origAbdomen, origBack, origSides, origLeftEye, origRightEye));
    }

    public static ColorData get(UUID dragonId) {
        return CACHE.get(dragonId);
    }

    public static void remove(UUID dragonId) {
        CACHE.remove(dragonId);
    }

    /** Полная очистка кеша цветов при выходе из мира (см. ClientTickHandler#onClientLogout). */
    public static void clear() {
        CACHE.clear();
    }

    public static class ColorData {
        public final String abdomen;
        public final String back;
        public final String sides;
        public final String leftEye;
        public final String rightEye;
        public final String origAbdomen;
        public final String origBack;
        public final String origSides;
        public final String origLeftEye;
        public final String origRightEye;

        public ColorData(String abdomen, String back, String sides, String leftEye, String rightEye, String origAbdomen, String origBack, String origSides, String origLeftEye, String origRightEye) {
            this.abdomen = abdomen != null ? abdomen : "none";
            this.back = back != null ? back : "none";
            this.sides = sides != null ? sides : "none";
            this.leftEye = leftEye != null ? leftEye : "green";
            this.rightEye = rightEye != null ? rightEye : "green";
            this.origAbdomen = origAbdomen != null ? origAbdomen : "none";
            this.origBack = origBack != null ? origBack : "none";
            this.origSides = origSides != null ? origSides : "none";
            this.origLeftEye = origLeftEye != null ? origLeftEye : "green";
            this.origRightEye = origRightEye != null ? origRightEye : "green";
        }
    }
}
