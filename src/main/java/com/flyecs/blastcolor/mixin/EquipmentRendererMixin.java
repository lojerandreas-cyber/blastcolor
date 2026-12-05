package com.flyecs.blastcolor.mixin;

import com.flyecs.blastcolor.BlastColorConfig;
import com.flyecs.blastcolor.TintState;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The vanilla equipment renderer asks getDyeColor(...) for the tint (ARGB) of every armor layer.
 * We multiply that tint with the chosen colour while a Blast Protection piece is being rendered.
 * The armor texture stays untouched, so its details remain visible.
 */
@Mixin(EquipmentRenderer.class)
public abstract class EquipmentRendererMixin {

    @Inject(method = "getDyeColor", at = @At("RETURN"), cancellable = true)
    private static void blastcolor$tint(EquipmentModel.Layer layer, int dyeColor, CallbackInfoReturnable<Integer> cir) {
        if (TintState.active) {
            cir.setReturnValue(BlastColorConfig.applyTo(cir.getReturnValueI()));
        }
    }
}
