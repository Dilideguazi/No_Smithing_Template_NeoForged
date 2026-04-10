package org.dilideguazi.no_smithing_template_neoforged.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.dilideguazi.no_smithing_template_neoforged.Config;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {

    @Shadow
    protected abstract SmithingRecipeInput createRecipeInput();

    @Shadow
    @Final
    private Level level;

    public SmithingMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slotDefinition) {
        super(menuType, containerId, inventory, access, slotDefinition);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    public void onCreateResult(CallbackInfo ci) {
        ItemStack template = this.createRecipeInput().getItem(0);
        ItemStack base = this.createRecipeInput().getItem(1);
        ItemStack result = this.resultSlots.getItem(0);

        if (template.isEmpty() && (Config.isTemplateRequired(base) || Config.isTemplateRequired(result))
                || !result.isItemEnabled(this.level.enabledFeatures())) {
            this.resultSlots.setRecipeUsed(null);
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            ci.cancel();
        }
    }
}
