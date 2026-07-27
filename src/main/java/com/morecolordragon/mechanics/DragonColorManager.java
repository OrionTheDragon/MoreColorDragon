package com.morecolordragon.mechanics;

import com.morecolordragon.network.DragonColorSyncPayload;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Random;
import java.util.UUID;

public class DragonColorManager {

    private static final Logger LOGGER = LogManager.getLogger("morecolordragon");
    private static final Random RANDOM = new Random();

    private static String getDragonTypeStr(DragonBaseEntity dragon) {
        if (dragon instanceof IceDragonEntity) return "icedragon";
        if (dragon instanceof LightningDragonEntity) return "lightningdragon";
        return "firedragon";
    }

    private static boolean isValidDragon(DragonBaseEntity dragon) {
        return dragon instanceof FireDragonEntity || dragon instanceof IceDragonEntity || dragon instanceof LightningDragonEntity;
    }

    public static void initializeDragonColor(DragonBaseEntity dragon) {
        if (dragon.getWorld().isClient) return;
        if (!isValidDragon(dragon)) return;

        MinecraftServer server = dragon.getServer();
        if (server == null) return;

        DragonColorState state = DragonColorState.get(server);
        DragonColorState.ColorData data = state.peek(dragon.getUuid());

        if (data == null) {
            String type = getDragonTypeStr(dragon);
            
            // Generate random color for each part and eyes
            data = state.getOrCreate(dragon.getUuid());
            data.abdomenColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            data.backColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            data.sidesColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            data.leftEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            data.rightEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            
            // Set initial alleles to the active color
            data.abdomenAllele1 = data.abdomenColor;
            data.abdomenAllele2 = data.abdomenColor;
            data.backAllele1 = data.backColor;
            data.backAllele2 = data.backColor;
            data.sidesAllele1 = data.sidesColor;
            data.sidesAllele2 = data.sidesColor;

            state.markDirty();
            LOGGER.debug("[MoreColorDragon] Initialized {} {} colors: abdomen={}, back={}, sides={}, leftEye={}, rightEye={}",
                    type, dragon.getUuid(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor);
            syncToTrackers(dragon);
        }
    }

    public static void randomizeDragonColor(DragonBaseEntity dragon) {
        if (dragon.getWorld().isClient) return;
        if (!isValidDragon(dragon)) return;

        MinecraftServer server = dragon.getServer();
        if (server == null) return;

        DragonColorState state = DragonColorState.get(server);
        DragonColorState.ColorData data = state.getOrCreate(dragon.getUuid());

        String type = getDragonTypeStr(dragon);

        data.abdomenColor = DragonVariantConfig.getRandomColor(type, RANDOM);
        data.backColor = DragonVariantConfig.getRandomColor(type, RANDOM);
        data.sidesColor = DragonVariantConfig.getRandomColor(type, RANDOM);
        data.leftEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
        data.rightEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);

        // Reset alleles to the randomized color
        data.abdomenAllele1 = data.abdomenColor;
        data.abdomenAllele2 = data.abdomenColor;
        data.backAllele1 = data.backColor;
        data.backAllele2 = data.backColor;
        data.sidesAllele1 = data.sidesColor;
        data.sidesAllele2 = data.sidesColor;

        state.markDirty();
        LOGGER.debug("[MoreColorDragon] Randomized {} {} colors: abdomen={}, back={}, sides={}, leftEye={}, rightEye={}",
                type, dragon.getUuid(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor);
        syncToTrackers(dragon);
    }

    public static void inheritGenetics(DragonBaseEntity baby, DragonBaseEntity mother, DragonBaseEntity father) {
        // Obsolete, left for compatibility if needed.
    }

    public static DragonColorState.ColorData rollGeneticsForEgg(MinecraftServer server, UUID eggId, UUID motherId, UUID fatherId, String type) {
        DragonColorState state = DragonColorState.get(server);

        DragonColorState.ColorData motherData = state.peek(motherId);
        if (motherData == null) {
            motherData = state.getOrCreate(motherId);
            motherData.abdomenColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            motherData.backColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            motherData.sidesColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            motherData.leftEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            motherData.rightEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            motherData.abdomenAllele1 = motherData.abdomenColor;
            motherData.abdomenAllele2 = motherData.abdomenColor;
            motherData.backAllele1 = motherData.backColor;
            motherData.backAllele2 = motherData.backColor;
            motherData.sidesAllele1 = motherData.sidesColor;
            motherData.sidesAllele2 = motherData.sidesColor;
        }

        DragonColorState.ColorData fatherData = state.peek(fatherId);
        if (fatherData == null) {
            fatherData = state.getOrCreate(fatherId);
            fatherData.abdomenColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            fatherData.backColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            fatherData.sidesColor = DragonVariantConfig.getRandomColor(type, RANDOM);
            fatherData.leftEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            fatherData.rightEyeColor = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            fatherData.abdomenAllele1 = fatherData.abdomenColor;
            fatherData.abdomenAllele2 = fatherData.abdomenColor;
            fatherData.backAllele1 = fatherData.backColor;
            fatherData.backAllele2 = fatherData.backColor;
            fatherData.sidesAllele1 = fatherData.sidesColor;
            fatherData.sidesAllele2 = fatherData.sidesColor;
        }

        DragonColorState.ColorData eggData = state.getOrCreate(eggId);

        int geneStrength = com.morecolordragon.ModConfig.COMMON.geneInfluenceStrength.get();

        eggData.abdomenAllele1 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? motherData.abdomenAllele1 : motherData.abdomenAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.abdomenAllele2 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? fatherData.abdomenAllele1 : fatherData.abdomenAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.abdomenColor = DragonVariantConfig.getActiveColor(type, eggData.abdomenAllele1, eggData.abdomenAllele2);

        eggData.backAllele1 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? motherData.backAllele1 : motherData.backAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.backAllele2 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? fatherData.backAllele1 : fatherData.backAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.backColor = DragonVariantConfig.getActiveColor(type, eggData.backAllele1, eggData.backAllele2);

        eggData.sidesAllele1 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? motherData.sidesAllele1 : motherData.sidesAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.sidesAllele2 = RANDOM.nextInt(100) < geneStrength ? (RANDOM.nextBoolean() ? fatherData.sidesAllele1 : fatherData.sidesAllele2) : DragonVariantConfig.getRandomColor(type, RANDOM);
        eggData.sidesColor = DragonVariantConfig.getActiveColor(type, eggData.sidesAllele1, eggData.sidesAllele2);

        // Inherit eyes colors
        String leftEye;
        String rightEye;

        if (RANDOM.nextInt(100) >= geneStrength) {
            // Mutation
            leftEye = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
            rightEye = DragonVariantConfig.getRandomEyeColor(type, RANDOM);
        } else {
            boolean motherHasHeterochromia = !motherData.leftEyeColor.equals(motherData.rightEyeColor);
            boolean fatherHasHeterochromia = !fatherData.leftEyeColor.equals(fatherData.rightEyeColor);

            if (!motherHasHeterochromia && !fatherHasHeterochromia) {
                String motherColor = motherData.leftEyeColor;
                String fatherColor = fatherData.leftEyeColor;
                leftEye = RANDOM.nextBoolean() ? motherColor : fatherColor;
                rightEye = RANDOM.nextBoolean() ? motherColor : fatherColor;
            } else {
                String[] parentEyes = {
                        motherData.leftEyeColor, motherData.rightEyeColor,
                        fatherData.leftEyeColor, fatherData.rightEyeColor
                };
                leftEye = parentEyes[RANDOM.nextInt(4)];
                rightEye = parentEyes[RANDOM.nextInt(4)];
            }
        }

        eggData.leftEyeColor = leftEye;
        eggData.rightEyeColor = rightEye;

        state.markDirty();
        return eggData;
    }

    public static void transferEggGenetics(MinecraftServer server, UUID eggId, DragonBaseEntity baby) {
        if (baby.getWorld().isClient) return;
        if (!isValidDragon(baby)) return;

        DragonColorState state = DragonColorState.get(server);
        DragonColorState.ColorData eggData = state.peek(eggId);

        if (eggData != null) {
            DragonColorState.ColorData babyData = state.getOrCreate(baby.getUuid());
            babyData.abdomenColor = eggData.abdomenColor;
            babyData.backColor = eggData.backColor;
            babyData.sidesColor = eggData.sidesColor;
            babyData.leftEyeColor = eggData.leftEyeColor;
            babyData.rightEyeColor = eggData.rightEyeColor;
            
            babyData.abdomenAllele1 = eggData.abdomenAllele1;
            babyData.abdomenAllele2 = eggData.abdomenAllele2;
            babyData.backAllele1 = eggData.backAllele1;
            babyData.backAllele2 = eggData.backAllele2;
            babyData.sidesAllele1 = eggData.sidesAllele1;
            babyData.sidesAllele2 = eggData.sidesAllele2;
            
            state.markDirty();
            syncToTrackers(baby);
            
            // Clean up egg data to prevent memory leak
            state.remove(eggId);
        } else {
            initializeDragonColor(baby);
        }
    }



    public static void syncTo(ServerPlayerEntity player, DragonBaseEntity dragon) {
        MinecraftServer server = dragon.getServer();
        if (server == null) return;
        if (!isValidDragon(dragon)) return;

        DragonColorState.ColorData data = DragonColorState.get(server).peek(dragon.getUuid());
        if (data != null) {
            String type = getDragonTypeStr(dragon);
            LOGGER.debug("[MoreColorDragon] Syncing dragon {} colors to player {}: abdomen={}, back={}, sides={}, leftEye={}, rightEye={}",
                    dragon.getUuid(), player.getName().getString(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor);
            PacketDistributor.sendToPlayer(player, new DragonColorSyncPayload(
                    dragon.getUuid(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor,
                    DragonVariantConfig.getActiveColor(type, data.abdomenAllele1, data.abdomenAllele2),
                    DragonVariantConfig.getActiveColor(type, data.backAllele1, data.backAllele2),
                    DragonVariantConfig.getActiveColor(type, data.sidesAllele1, data.sidesAllele2),
                    data.originalLeftEyeColor != null ? data.originalLeftEyeColor : data.leftEyeColor,
                    data.originalRightEyeColor != null ? data.originalRightEyeColor : data.rightEyeColor
            ));
        } else {
            LOGGER.warn("[MoreColorDragon] No color data for dragon {} when syncing to player {}", 
                    dragon.getUuid(), player.getName().getString());
        }
    }

    public static void syncToTrackers(DragonBaseEntity dragon) {
        MinecraftServer server = dragon.getServer();
        if (server == null) return;
        if (!isValidDragon(dragon)) return;

        DragonColorState.ColorData data = DragonColorState.get(server).peek(dragon.getUuid());
        if (data != null) {
            String type = getDragonTypeStr(dragon);
            LOGGER.debug("[MoreColorDragon] Syncing dragon {} colors to all trackers: abdomen={}, back={}, sides={}, leftEye={}, rightEye={}",
                    dragon.getUuid(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(dragon, new DragonColorSyncPayload(
                    dragon.getUuid(), data.abdomenColor, data.backColor, data.sidesColor, data.leftEyeColor, data.rightEyeColor,
                    DragonVariantConfig.getActiveColor(type, data.abdomenAllele1, data.abdomenAllele2),
                    DragonVariantConfig.getActiveColor(type, data.backAllele1, data.backAllele2),
                    DragonVariantConfig.getActiveColor(type, data.sidesAllele1, data.sidesAllele2),
                    data.originalLeftEyeColor != null ? data.originalLeftEyeColor : data.leftEyeColor,
                    data.originalRightEyeColor != null ? data.originalRightEyeColor : data.rightEyeColor
            ));
        }
    }
}
