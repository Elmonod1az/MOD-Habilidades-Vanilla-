package com.habilidades.mixin;

import com.habilidades.mc.Activities;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marca solo las pociones que de verdad cambian en esta destilación. */
@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingMixin {
    @Shadow private DefaultedList<ItemStack> inventory;
    @Unique private final boolean[] rpg$changes = new boolean[3];

    @Inject(method = "craft", at = @At("HEAD"))
    private void rpg$before(CallbackInfo ci) {
        for (int i = 0; i < 3; i++) rpg$changes[i] = BrewingRecipeRegistry.hasRecipe(inventory.get(i), inventory.get(3));
    }

    @Inject(method = "craft", at = @At("TAIL"))
    private void rpg$after(CallbackInfo ci) {
        for (int i = 0; i < 3; i++) {
            if (rpg$changes[i]) inventory.get(i).getOrCreateTag().putBoolean(Activities.BREWED, true);
        }
    }
}
