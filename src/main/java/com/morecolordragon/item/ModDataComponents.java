package com.morecolordragon.item;

import com.morecolordragon.MoreColorDragon;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModDataComponents {
    public static final DeferredRegister<ComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MoreColorDragon.MOD_ID);

    public static final Supplier<ComponentType<Integer>> PAINT_AMMO = DATA_COMPONENT_TYPES.register("paint_ammo", () ->
            ComponentType.<Integer>builder()
                    .codec(com.mojang.serialization.Codec.INT)
                    .packetCodec(net.minecraft.network.codec.PacketCodecs.VAR_INT)
                    .build()
    );
}
