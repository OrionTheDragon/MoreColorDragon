package com.morecolordragon.mechanics;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.ArrayList;

public class DragonVariantConfig {

    public static final Map<String, Integer> FIRE_DOMINANCE = Map.of(
            "truly_golden", 5,
            "platinum", 4,
            "purple_ash", 3,
            "emerald_flame", 2,
            "coral_heat", 1,
            "none", 0
    );
    public static final List<String> FIRE_COLORS = List.of("truly_golden", "platinum", "purple_ash", "emerald_flame", "coral_heat");
    public static final List<String> FIRE_EYES = List.of("green", "gold", "red", "lime", "magenta", "orange", "purple", "white", "yellow");

    public static final Map<String, Integer> ICE_DOMINANCE = Map.of(
            "abyssal_ice", 5,
            "frost_rose", 4,
            "frozen_obsidian", 3,
            "glacier_cyan", 2,
            "northern_lights", 1,
            "none", 0
    );
    public static final List<String> ICE_COLORS = List.of("abyssal_ice", "frost_rose", "frozen_obsidian", "glacier_cyan", "northern_lights");
    public static final List<String> ICE_EYES = List.of("blue", "pink", "sapphire", "turquoise", "coral", "emerald", "indigo", "mint", "ruby");

    public static final Map<String, Integer> LIGHTNING_DOMINANCE = Map.of(
            "black_hole", 5,
            "dandd_mirage", 4,
            "distorted_drake", 3,
            "new_amethyst", 2,
            "thunderstorm", 1,
            "none", 0
    );
    public static final List<String> LIGHTNING_COLORS = List.of("black_hole", "dandd_mirage", "distorted_drake", "new_amethyst", "thunderstorm");
    public static final List<String> LIGHTNING_EYES = List.of("new_blue", "new_pink", "new_sapphire", "azure", "mustard", "olive", "rose", "slate", "teal");

    public static String getRandomColor(String type, Random random) {
        if (com.morecolordragon.ModConfig.COMMON.disableElementCheck.get()) {
            List<String> allColors = new java.util.ArrayList<>();
            allColors.addAll(FIRE_COLORS);
            allColors.addAll(ICE_COLORS);
            allColors.addAll(LIGHTNING_COLORS);
            return allColors.get(random.nextInt(allColors.size()));
        }

        return switch (type) {
            case "icedragon" -> ICE_COLORS.get(random.nextInt(ICE_COLORS.size()));
            case "lightningdragon" -> LIGHTNING_COLORS.get(random.nextInt(LIGHTNING_COLORS.size()));
            default -> FIRE_COLORS.get(random.nextInt(FIRE_COLORS.size()));
        };
    }

    public static String getRandomEyeColor(String type, Random random) {
        if (com.morecolordragon.ModConfig.COMMON.disableElementCheck.get()) {
            List<String> allEyes = new java.util.ArrayList<>();
            allEyes.addAll(FIRE_EYES);
            allEyes.addAll(ICE_EYES);
            allEyes.addAll(LIGHTNING_EYES);
            return allEyes.get(random.nextInt(allEyes.size()));
        }

        return switch (type) {
            case "icedragon" -> ICE_EYES.get(random.nextInt(ICE_EYES.size()));
            case "lightningdragon" -> LIGHTNING_EYES.get(random.nextInt(LIGHTNING_EYES.size()));
            default -> FIRE_EYES.get(random.nextInt(FIRE_EYES.size()));
        };
    }

    public static int getDominance(String type, String allele) {
        return switch (type) {
            case "icedragon" -> ICE_DOMINANCE.getOrDefault(allele, 0);
            case "lightningdragon" -> LIGHTNING_DOMINANCE.getOrDefault(allele, 0);
            default -> FIRE_DOMINANCE.getOrDefault(allele, 0);
        };
    }

    public static String getActiveColor(String type, String allele1, String allele2) {
        int dom1 = getDominance(type, allele1);
        int dom2 = getDominance(type, allele2);
        return dom1 >= dom2 ? allele1 : allele2;
    }

    public static List<String> getAvailableColors(String type) {
        return switch (type) {
            case "icedragon" -> ICE_COLORS;
            case "lightningdragon" -> LIGHTNING_COLORS;
            default -> FIRE_COLORS;
        };
    }

    public static List<String> getAvailableEyeColors(String type) {
        return switch (type) {
            case "icedragon" -> ICE_EYES;
            case "lightningdragon" -> LIGHTNING_EYES;
            default -> FIRE_EYES;
        };
    }

    public static List<String> getAllColors() {
        List<String> colors = new ArrayList<>();
        colors.addAll(FIRE_COLORS);
        colors.addAll(ICE_COLORS);
        colors.addAll(LIGHTNING_COLORS);
        return List.copyOf(colors);
    }

    public static List<String> getAllEyeColors() {
        List<String> eyes = new ArrayList<>();
        eyes.addAll(FIRE_EYES);
        eyes.addAll(ICE_EYES);
        eyes.addAll(LIGHTNING_EYES);
        return List.copyOf(eyes);
    }

    public static boolean isValidColor(String color) {
        return color == null || color.isEmpty() || "none".equals(color) || getAllColors().contains(color);
    }

    public static boolean isValidEyeColor(String color) {
        return color == null || color.isEmpty() || getAllEyeColors().contains(color);
    }

    /**
     * Возвращает «родную» стихию (папку текстур) для данного цвета тела. Текстуры-оверлеи цвета
     * лежат только в папке стихии, которой принадлежит цвет (truly_golden — в firedragon/,
     * abyssal_ice — в icedragon/ и т.д.). Поэтому при кросс-перекрасе (напр. ледяной → золото)
     * путь к оверлею надо строить от стихии ЦВЕТА, а не от стихии дракона.
     * Для "none"/пустого/неизвестного цвета возвращаем стихию самого дракона (fallbackType),
     * что сохраняет прежнее поведение одностихийного перекраса.
     */
    public static String getColorElement(String color, String fallbackType) {
        if (color == null || color.isEmpty() || "none".equals(color)) return fallbackType;
        if (FIRE_COLORS.contains(color)) return "firedragon";
        if (ICE_COLORS.contains(color)) return "icedragon";
        if (LIGHTNING_COLORS.contains(color)) return "lightningdragon";
        return fallbackType;
    }

    /**
     * Аналогично {@link #getColorElement} — стихия (папка) для цвета глаз. Списки глаз не
     * пересекаются между стихиями, поэтому имя однозначно определяет стихию. Общие/неизвестные
     * имена остаются в стихии самого дракона (fallbackType).
     */
    public static String getEyeElement(String eye, String fallbackType) {
        if (eye == null || eye.isEmpty()) return fallbackType;
        if (FIRE_EYES.contains(eye)) return "firedragon";
        if (ICE_EYES.contains(eye)) return "icedragon";
        if (LIGHTNING_EYES.contains(eye)) return "lightningdragon";
        return fallbackType;
    }
}
