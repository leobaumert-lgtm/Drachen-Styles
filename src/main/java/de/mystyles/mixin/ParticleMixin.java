package de.mystyles.mixin;

import de.mystyles.Config;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleMixin {
    @Inject(method = "createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V",
            at = @At("HEAD"), cancellable = true)
    private void mystyles$totem(Entity entity, ParticleOptions options, int life, CallbackInfo ci) {
        if (Config.I.enabled && !Config.I.totemParticles && options.getType() == ParticleTypes.TOTEM_OF_UNDYING) ci.cancel();
    }
}
