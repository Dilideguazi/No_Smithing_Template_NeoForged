package org.dilideguazi.no_smithing_template_neoforged.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.dilideguazi.no_smithing_template_neoforged.Config;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(value = SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {
    @Shadow
    @Nullable
    private RecipeHolder<SmithingRecipe> selectedRecipe;

    @Shadow
    @Final
    private List<RecipeHolder<SmithingRecipe>> recipes;

    @Shadow
    @Final
    private Level level;

    @Shadow
    protected abstract SmithingRecipeInput createRecipeInput();

    public SmithingMenuMixin(@org.jetbrains.annotations.Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    protected void onMayPickup(CallbackInfoReturnable<Boolean> cir) {
        if (this.selectedRecipe != null) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    public void onCreateResult(CallbackInfo ci) {
        ItemStack template = this.inputSlots.getItem(0);
        ItemStack base = this.inputSlots.getItem(1);
        ItemStack addition = this.inputSlots.getItem(2);

        if (template.isEmpty() && !base.isEmpty() && !addition.isEmpty()) {

            if (Config.isTemplateRequired(base)) {
                return;
            }

            for (RecipeHolder<SmithingRecipe> recipe : this.recipes) {
                if (recipe.value().isBaseIngredient(base) && recipe.value().isAdditionIngredient(addition)) {
                    try {
                        ItemStack resultStack = recipe.value().assemble(this.createRecipeInput(), this.level.registryAccess());

                        if (!resultStack.isEmpty() && resultStack.isItemEnabled(this.level.enabledFeatures())) {

                            if (Config.isTemplateRequired(resultStack)) {
                                return;
                            }

                            this.selectedRecipe = recipe;
                            this.resultSlots.setRecipeUsed(recipe);
                            this.resultSlots.setItem(0, resultStack);
                            ci.cancel();
                            return;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }
}
