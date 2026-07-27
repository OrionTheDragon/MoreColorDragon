package com.morecolordragon.recipe;

import com.morecolordragon.item.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

public class PaintFlaskRecipe extends SpecialCraftingRecipe {

    public PaintFlaskRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        if (input.getWidth() != 3 || input.getHeight() != 3) {
            return false;
        }

        // Check center (slot 4)
        if (input.getStackInSlot(4).getItem() != Items.GLASS_BOTTLE) {
            return false;
        }

        // Check top-mid (slot 1) and bot-mid (slot 7)
        Item top = input.getStackInSlot(1).getItem();
        Item bot = input.getStackInSlot(7).getItem();
        boolean hasGlowstoneAndLapis = (top == Items.GLOWSTONE_DUST && bot == Items.LAPIS_LAZULI) ||
                                       (top == Items.LAPIS_LAZULI && bot == Items.GLOWSTONE_DUST);
        if (!hasGlowstoneAndLapis) {
            return false;
        }

        // Check the remaining 6 slots for the specific dyes
        Set<Item> requiredDyes = new HashSet<>(Set.of(
                Items.BLACK_DYE, Items.MAGENTA_DYE, Items.LIGHT_GRAY_DYE,
                Items.GRAY_DYE, Items.CYAN_DYE, Items.BROWN_DYE
        ));

        int[] dyeSlots = {0, 2, 3, 5, 6, 8};
        for (int slot : dyeSlots) {
            Item item = input.getStackInSlot(slot).getItem();
            if (!requiredDyes.remove(item)) {
                return false; // Item not in required list or duplicate
            }
        }

        return requiredDyes.isEmpty();
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return new ItemStack(ModItems.PAINT_FOR_DRAGONS.get(), 1);
    }

    @Override
    public ItemStack getResult(RegistryWrapper.WrapperLookup registries) {
        return new ItemStack(ModItems.PAINT_FOR_DRAGONS.get(), 1);
    }

    @Override
    public boolean fits(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PAINT_FLASK_SERIALIZER.get();
    }
}
