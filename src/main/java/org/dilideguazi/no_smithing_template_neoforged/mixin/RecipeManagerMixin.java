package org.dilideguazi.no_smithing_template_neoforged.mixin;

import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = RecipeManager.class)
public class RecipeManagerMixin {
    @Shadow
    private RecipeMap recipes;

    @Inject(method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("HEAD"), cancellable = true)
    public <I extends RecipeInput, T extends Recipe<I>> void onGetRecipeFor(RecipeType<T> recipeType, I input, Level level,
                                                                            CallbackInfoReturnable<Optional<RecipeHolder<T>>> cir) {
        if (recipeType == RecipeType.SMITHING) {
            for (RecipeHolder<?> recipe : this.recipes.values()) {
                if (recipe.value() instanceof SmithingTransformRecipe
                        && input instanceof SmithingRecipeInput
                        && ((SmithingRecipeInput) input).template().isEmpty()
                        && Ingredient.testOptionalIngredient(((SmithingRecipe) recipe.value()).baseIngredient(),
                        ((SmithingRecipeInput) input).base())
                        && Ingredient.testOptionalIngredient(((SmithingRecipe) recipe.value()).additionIngredient() ,
                        ((SmithingRecipeInput) input).addition())) {
                    @SuppressWarnings("unchecked")
                    Optional<RecipeHolder<T>> result = Optional.of((RecipeHolder<T>) recipe);
                    cir.setReturnValue(result);
                    cir.cancel();
                    return;
                }
            }
        }
    }
}
