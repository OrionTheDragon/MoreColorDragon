package com.morecolordragon.recipe;

import com.morecolordragon.MoreColorDragon;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MoreColorDragon.MOD_ID);

    public static final Supplier<RecipeSerializer<PaintFlaskRecipe>> PAINT_FLASK_SERIALIZER = SERIALIZERS.register("paint_flask", () -> new net.minecraft.recipe.SpecialRecipeSerializer<>(PaintFlaskRecipe::new));
}
