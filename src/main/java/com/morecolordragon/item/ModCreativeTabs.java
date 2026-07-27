package com.morecolordragon.item;

import com.morecolordragon.MoreColorDragon;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeTabs {
    public static final DeferredRegister<ItemGroup> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.ITEM_GROUP, MoreColorDragon.MOD_ID);

    public static final Supplier<ItemGroup> MORE_COLOR_DRAGON_TAB = CREATIVE_MODE_TABS.register("morecolordragon_tab",
            () -> ItemGroup.create(null, -1)
                    .displayName(Text.translatable("itemGroup.morecolordragon"))
                    .icon(() -> new ItemStack(ModItems.PAINT_GUN.get()))
                    .entries((parameters, output) -> {
                        ItemStack emptyGun = new ItemStack(ModItems.PAINT_GUN.get());
                        emptyGun.set(ModDataComponents.PAINT_AMMO.get(), 0);
                        
                        ItemStack fullGun = new ItemStack(ModItems.PAINT_GUN.get());
                        fullGun.set(ModDataComponents.PAINT_AMMO.get(), 3);
                        
                        output.add(emptyGun);
                        output.add(fullGun);
                        output.add(ModItems.PAINT_FOR_DRAGONS.get());
                    })
                    .build());
}
