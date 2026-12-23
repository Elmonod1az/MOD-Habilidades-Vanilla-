package com.habilidades.mixin;

import com.habilidades.core.Skill;
import com.habilidades.mc.Bonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ganadería: los padres vuelven a estar listos antes. */
@Mixin(AnimalEntity.class)
public abstract class BreedingMixin {
    @Inject(method = "breed", at = @At("TAIL"))
    private void rpg$cooldown(ServerWorld world, AnimalEntity other, CallbackInfo ci) {
        AnimalEntity self = (AnimalEntity) (Object) this;
        ServerPlayerEntity player = self.getLovingPlayer() != null ? self.getLovingPlayer() : other.getLovingPlayer();
        if (player == null) return;
        float keep = 1f - Bonus.percent(player, Skill.GANADERIA);
        if (self.getBreedingAge() > 0) self.setBreedingAge((int) (self.getBreedingAge() * keep));
        if (other.getBreedingAge() > 0) other.setBreedingAge((int) (other.getBreedingAge() * keep));
    }
}
