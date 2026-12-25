package de.mystyles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.mystyles.Config;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class PopMixin {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"))
    private void drachen$before(PoseStack pose, float partial, SubmitNodeCollector nodes, CallbackInfo ci) {
        float s = Config.I.enabled ? Config.I.totemPop : 1f;
        pose.pushPose();
        pose.scale(s, s, 1f);
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("RETURN"))
    private void drachen$after(PoseStack pose, float partial, SubmitNodeCollector nodes, CallbackInfo ci) {
        pose.popPose();
    }
}
