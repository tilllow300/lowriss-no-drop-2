package de.lowestnodrop.mixin;

import de.lowestnodrop.LndConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    /** Q-Taste in der Hotbar. */
    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    private void schutz$noDrop(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (LndConfig.isBlocked(self.getMainHandStack())) cir.setReturnValue(false);
    }
}
