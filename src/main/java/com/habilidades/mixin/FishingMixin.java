package com.habilidades.mixin;

import com.habilidades.core.Skill;
import com.habilidades.mc.Bonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pesca: la espera avanza un poco más rápido. */
@Mixin(FishingBobberEntity.class)
public abstract class FishingMixin {
    @Shadow private int waitCountdown;

    @Inject(method = "tickFishingLogic", at = @At("HEAD"))
    private void rpg$faster(BlockPos pos, CallbackInfo ci) {
        FishingBobberEntity bobber = (FishingBobberEntity) (Object) this;
        PlayerEntity owner = bobber.getPlayerOwner();
        // un 11 % de ticks dobles equivale a un 10 % menos de espera
        if (owner != null && waitCountdown > 1 && bobber.world.random.nextFloat() < 1.11f * Bonus.percent(owner, Skill.PESCA)) {
            waitCountdown--;
        }
    }
}
