package org.modgd.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.modgd.ModgdClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public final class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void modgd$handleChatMessage(String message, CallbackInfo ci) {
        if (ModgdClient.handleChat(message, false)) {
            ci.cancel();
        }
    }

    @Inject(method = "sendChatCommand(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void modgd$handleChatCommand(String command, CallbackInfo ci) {
        if (ModgdClient.handleChat(command, true)) {
            ci.cancel();
        }
    }
}
