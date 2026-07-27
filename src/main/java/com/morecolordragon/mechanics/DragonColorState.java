package com.morecolordragon.mechanics;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DragonColorState extends PersistentState {

    private static final String STORAGE_KEY = "morecolordragon_colors";
    private static final String LIST_TAG = "dragon_colors";

    private final Map<UUID, ColorData> data = new HashMap<>();

    public static DragonColorState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                new PersistentState.Type<>(DragonColorState::new, DragonColorState::fromNbt, null),
                STORAGE_KEY
        );
    }

    public ColorData peek(UUID dragonId) {
        return data.get(dragonId);
    }

    public ColorData getOrCreate(UUID dragonId) {
        return data.computeIfAbsent(dragonId, k -> new ColorData());
    }

    public void markDirty() {
        setDirty(true);
    }

    public void remove(UUID dragonId) {
        data.remove(dragonId);
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, ColorData> e : data.entrySet()) {
            NbtCompound c = new NbtCompound();
            c.putUuid("dragon", e.getKey());
            ColorData d = e.getValue();
            c.putString("abdomen", d.abdomenColor);
            c.putString("back", d.backColor);
            c.putString("sides", d.sidesColor);
            c.putString("left_eye", d.leftEyeColor);
            c.putString("right_eye", d.rightEyeColor);
            
            c.putString("abdomen_a1", d.abdomenAllele1);
            c.putString("abdomen_a2", d.abdomenAllele2);
            c.putString("back_a1", d.backAllele1);
            c.putString("back_a2", d.backAllele2);
            c.putString("sides_a1", d.sidesAllele1);
            c.putString("sides_a2", d.sidesAllele2);
            if (d.originalLeftEyeColor != null) c.putString("orig_left_eye", d.originalLeftEyeColor);
            if (d.originalRightEyeColor != null) c.putString("orig_right_eye", d.originalRightEyeColor);
            list.add(c);
        }
        nbt.put(LIST_TAG, list);
        return nbt;
    }

    public static DragonColorState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        DragonColorState s = new DragonColorState();
        NbtList list = nbt.getList(LIST_TAG, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            try {
                UUID id = c.getUuid("dragon");
                ColorData d = new ColorData();
                d.abdomenColor = c.getString("abdomen");
                d.backColor = c.getString("back");
                d.sidesColor = c.getString("sides");
                d.leftEyeColor = c.contains("left_eye") ? c.getString("left_eye") : "green";
                d.rightEyeColor = c.contains("right_eye") ? c.getString("right_eye") : "green";
                
                d.abdomenAllele1 = c.contains("abdomen_a1") ? c.getString("abdomen_a1") : d.abdomenColor;
                d.abdomenAllele2 = c.contains("abdomen_a2") ? c.getString("abdomen_a2") : d.abdomenColor;
                d.backAllele1 = c.contains("back_a1") ? c.getString("back_a1") : d.backColor;
                d.backAllele2 = c.contains("back_a2") ? c.getString("back_a2") : d.backColor;
                d.sidesAllele1 = c.contains("sides_a1") ? c.getString("sides_a1") : d.sidesColor;
                d.sidesAllele2 = c.contains("sides_a2") ? c.getString("sides_a2") : d.sidesColor;
                
                if (c.contains("orig_left_eye")) d.originalLeftEyeColor = c.getString("orig_left_eye");
                if (c.contains("orig_right_eye")) d.originalRightEyeColor = c.getString("orig_right_eye");
                
                s.data.put(id, d);
            } catch (Exception ignored) {
            }
        }
        return s;
    }

    public static class ColorData {
        public String abdomenColor = "none";
        public String backColor = "none";
        public String sidesColor = "none";
        public String leftEyeColor = "green";
        public String rightEyeColor = "green";

        // Alleles for Mendelian genetics
        public String abdomenAllele1 = "none";
        public String abdomenAllele2 = "none";
        public String backAllele1 = "none";
        public String backAllele2 = "none";
        public String sidesAllele1 = "none";
        public String sidesAllele2 = "none";
        
        // Original eyes (since eyes don't use alleles yet)
        public String originalLeftEyeColor = null;
        public String originalRightEyeColor = null;
        
        public void setPaintedColor(String abdomen, String back, String sides, String leftEye, String rightEye) {
            // Save original eyes if not yet saved
            if (originalLeftEyeColor == null) originalLeftEyeColor = leftEyeColor;
            if (originalRightEyeColor == null) originalRightEyeColor = rightEyeColor;
            
            if (abdomen != null && !abdomen.isEmpty()) abdomenColor = abdomen;
            if (back != null && !back.isEmpty()) backColor = back;
            if (sides != null && !sides.isEmpty()) sidesColor = sides;
            if (leftEye != null && !leftEye.isEmpty()) leftEyeColor = leftEye;
            if (rightEye != null && !rightEye.isEmpty()) rightEyeColor = rightEye;
        }

        public void restoreGeneticColors(String type) {
            abdomenColor = DragonVariantConfig.getActiveColor(type, abdomenAllele1, abdomenAllele2);
            backColor = DragonVariantConfig.getActiveColor(type, backAllele1, backAllele2);
            sidesColor = DragonVariantConfig.getActiveColor(type, sidesAllele1, sidesAllele2);
            if (originalLeftEyeColor != null) {
                leftEyeColor = originalLeftEyeColor;
                originalLeftEyeColor = null;
            }
            if (originalRightEyeColor != null) {
                rightEyeColor = originalRightEyeColor;
                originalRightEyeColor = null;
            }
        }
    }
}
