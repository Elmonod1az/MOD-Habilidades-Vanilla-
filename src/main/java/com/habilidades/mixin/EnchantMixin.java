package com.habilidades.mixin;

import com.habilidades.core.Skill;
import com.habilidades.mc.Bonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Encantamiento: a veces recuperas uno de los niveles gastados. */
@Mixin(PlayerEntity.class)
public abstract class EnchantMixin {
    @Inject(method = "applyEnchantmentCosts", at = @At("TAIL"))
    private void rpg$refund(ItemStack stack, int levels, CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (!player.world.isClient && levels > 0 && player.getRandom().nextFloat() < Bonus.percent(player, Skill.ENCANTAMIENTO)) {
            player.addExperienceLevels(1);
        }
    }
}
