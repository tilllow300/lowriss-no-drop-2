package de.lowestnodrop.mixin;

import de.lowestnodrop.LndConfig;
import de.lowestnodrop.LockOverlay;
import de.lowestnodrop.Protectable;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    /** Klick aufs Schloss entsperrt/sperrt das Item (statt es aufzunehmen). */
    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void schutz$lockClick(Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
        if (slot == null || !LndConfig.data.showLock) return;
        Protectable p = LndConfig.lockIconFor(slot.getStack());
        if (p == null) return;
        if (LockOverlay.hitIcon((HandledScreenAccessor) this, slot)) {
            LndConfig.toggleTempUnlock(p);
            ci.cancel();
        }
    }
}
