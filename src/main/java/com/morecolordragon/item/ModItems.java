package com.morecolordragon.item;

import com.morecolordragon.MoreColorDragon;
import net.minecraft.registry.Registries;
import net.minecraft.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MoreColorDragon.MOD_ID);

    public static final Supplier<Item> PAINT_FOR_DRAGONS = ITEMS.register("paint_for_dragons", () ->
            new Item(new Item.Settings().maxCount(64))
    );

    public static final Supplier<Item> PAINT_GUN = ITEMS.register("paint_gun", () ->
            new PaintGunItem(new Item.Settings().maxCount(1).component(ModDataComponents.PAINT_AMMO.get(), 0))
    );
}
