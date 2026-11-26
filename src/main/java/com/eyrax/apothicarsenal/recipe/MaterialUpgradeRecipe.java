package com.eyrax.apothicarsenal.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

public final class MaterialUpgradeRecipe extends SmithingTransformRecipe {
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final ItemStack result;

    public MaterialUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result) {
        super(template, base, addition, result);
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack upgraded = super.assemble(input, registries);
        // Gold has less durability than iron. Carrying the old damage can break the upgrade.
        upgraded.setDamageValue(0);
        return upgraded;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MaterialUpgradeSerializer.INSTANCE;
    }

    public enum MaterialUpgradeSerializer implements RecipeSerializer<MaterialUpgradeRecipe> {
        INSTANCE;

        private static final MapCodec<MaterialUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
            ).apply(instance, MaterialUpgradeRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, MaterialUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
            ItemStack.STREAM_CODEC, recipe -> recipe.result,
            MaterialUpgradeRecipe::new);

        @Override
        public MapCodec<MaterialUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MaterialUpgradeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
