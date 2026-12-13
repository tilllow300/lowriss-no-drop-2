package de.lowestnodrop.mixin;

import de.lowestnodrop.LndConfig;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class InteractionManagerMixin {
    /** Kein Droppen aus Inventar (Q / Strg+Q / Item außerhalb ablegen). */
    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    private void schutz$noDrop(int syncId, int slotId, int button, SlotActionType actionType,
                               PlayerEntity player, CallbackInfo ci) {
        ScreenHandler h = player.currentScreenHandler;
        if (actionType == SlotActionType.THROW && slotId >= 0 && slotId < h.slots.size()) {
            if (LndConfig.isBlocked(h.slots.get(slotId).getStack())) ci.cancel();
        } else if (slotId == -999 && actionType == SlotActionType.PICKUP) {
            if (LndConfig.isBlocked(h.getCursorStack())) ci.cancel();
        }
    }

    /** Elytra nicht in den Armor-Stand legen, solange die Option aus ist. */
    @Inject(method = "interactEntityAtLocation", at = @At("HEAD"), cancellable = true)
    private void lnd$armorStand(PlayerEntity player, Entity entity, EntityHitResult hit, Hand hand,
                                CallbackInfoReturnable<ActionResult> cir) {
        if (entity instanceof ArmorStandEntity && LndConfig.blocksArmorStand(player.getStackInHand(hand))) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
