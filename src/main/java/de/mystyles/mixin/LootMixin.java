package de.mystyles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.mystyles.Config;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class LootMixin {
    private static final String RENDER = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void mystyles$before(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector buffer, CameraRenderState camera, CallbackInfo ci) {
        float s = Config.I.enabled ? Config.I.loot : 1f;
        pose.pushPose();
        pose.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void mystyles$after(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector buffer, CameraRenderState camera, CallbackInfo ci) {
        pose.popPose();
    }
}
