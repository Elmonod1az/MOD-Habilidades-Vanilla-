package com.habilidades.mixin;

import com.habilidades.core.Skill;
import com.habilidades.mc.Bonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Random;

/** Fabricación: a veces el equipo no se desgasta. */
@Mixin(ItemStack.class)
public abstract class DurabilityMixin {
    @ModifyVariable(method = "damage(ILjava/util/Random;Lnet/minecraft/server/network/ServerPlayerEntity;)Z",
            at = @At("HEAD"), argsOnly = true)
    private int rpg$durability(int value, int amount, Random random, ServerPlayerEntity player) {
        if (player == null || value != 1) return value;
        return random.nextFloat() < Bonus.percent(player, Skill.FABRICACION) ? 0 : value;
    }
}
