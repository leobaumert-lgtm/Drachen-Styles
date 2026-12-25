package de.mystyles.mixin;

import de.mystyles.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class DropMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void mystyles$guard(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || !Config.I.enabled || !Config.I.dropGuard) return;
        String id = BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString();
        if (Config.I.locked.contains(id)) {
            p.displayClientMessage(Component.literal("§cItem ist geschützt"), true);
            cir.setReturnValue(false);
        }
    }
}
