package com.morecolordragon.jei;

import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.item.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RawShapedRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.util.Identifier;
import net.minecraft.recipe.Ingredient;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class MoreColorDragonJEIPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return Identifier.of(MoreColorDragon.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Item[] dyes = {
                Items.BLACK_DYE, Items.MAGENTA_DYE, Items.LIGHT_GRAY_DYE,
                Items.GRAY_DYE, Items.CYAN_DYE, Items.BROWN_DYE
        };

        // PaintFlaskRecipe принимает 6 красителей в любом порядке (проверка по множеству),
        // а glowstone/lapis — в любом из двух положений. Поэтому для JEI достаточно двух
        // представительных рецептов вместо 6!×2 = 1440 перестановок (огромная экономия памяти
        // и времени загрузки JEI; на саму крафт-логику не влияет).
        List<RecipeEntry<net.minecraft.recipe.CraftingRecipe>> recipes = new ArrayList<>();
        recipes.add(createRecipe(0, dyes, Items.GLOWSTONE_DUST, Items.LAPIS_LAZULI));
        recipes.add(createRecipe(1, dyes, Items.LAPIS_LAZULI, Items.GLOWSTONE_DUST));

        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
    }

    private RecipeEntry<net.minecraft.recipe.CraftingRecipe> createRecipe(int id, Item[] dyes, Item top, Item bottom) {
        // In 1.21.1, ShapedRecipe requires a RawShapedRecipe
        RawShapedRecipe raw = RawShapedRecipe.create(
                java.util.Map.of(
                        'A', Ingredient.ofItems(dyes[0]),
                        'B', Ingredient.ofItems(top),
                        'C', Ingredient.ofItems(dyes[1]),
                        'D', Ingredient.ofItems(dyes[2]),
                        'E', Ingredient.ofItems(Items.GLASS_BOTTLE),
                        'F', Ingredient.ofItems(dyes[3]),
                        'G', Ingredient.ofItems(dyes[4]),
                        'H', Ingredient.ofItems(bottom),
                        'I', Ingredient.ofItems(dyes[5])
                ),
                List.of("ABC", "DEF", "GHI")
        );

        ShapedRecipe recipe = new ShapedRecipe(
                "paint_flask_jei",
                CraftingRecipeCategory.MISC,
                raw,
                new ItemStack(ModItems.PAINT_FOR_DRAGONS.get())
        );

        return new RecipeEntry<>(Identifier.of(MoreColorDragon.MOD_ID, "jei_paint_flask_" + id), recipe);
    }
}
