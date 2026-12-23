package com.habilidades.mixin;

import com.habilidades.core.Skill;
import com.habilidades.mc.Bonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.potion.PotionUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Alquimia: las pociones que bebes duran un poco más. */
@Mixin(PotionItem.class)
public abstract class PotionMixin {
    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void rpg$longer(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (world.isClient || !(user instanceof ServerPlayerEntity)) return;
        float bonus = Bonus.percent((ServerPlayerEntity) user, Skill.ALQUIMIA);
        if (bonus <= 0) return;
        // Se aplica antes que la poción: con igual potencia, el juego conserva la duración más larga.
        for (StatusEffectInstance e : PotionUtil.getPotionEffects(stack)) {
            if (e.getEffectType().isInstant()) continue;
            user.addStatusEffect(new StatusEffectInstance(e.getEffectType(), Math.round(e.getDuration() * (1f + bonus)),
                    e.getAmplifier(), e.isAmbient(), e.shouldShowParticles(), e.shouldShowIcon()));
        }
    }
}
