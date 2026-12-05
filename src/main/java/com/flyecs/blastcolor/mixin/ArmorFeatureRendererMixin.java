package com.flyecs.blastcolor.mixin;

import com.flyecs.blastcolor.BlastCheck;
import com.flyecs.blastcolor.BlastColorConfig;
import com.flyecs.blastcolor.TintState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks "the armor piece currently being rendered has Blast Protection".
 * renderArmor is called once per worn piece (head/chest/legs/feet) for every player,
 * so other players' armor is covered as well.
 */
@Mixin(ArmorFeatureRenderer.class)
public abstract class ArmorFeatureRendererMixin {

    @Inject(method = "renderArmor", at = @At("HEAD"))
    private void blastcolor$begin(MatrixStack matrices, OrderedRenderCommandQueue queue, ItemStack stack,
                                  EquipmentSlot slot, int light, BipedEntityRenderState state, CallbackInfo ci) {
        TintState.active = BlastColorConfig.enabled && BlastCheck.hasBlastProtection(stack);
    }

    @Inject(method = "renderArmor", at = @At("RETURN"))
    private void blastcolor$end(MatrixStack matrices, OrderedRenderCommandQueue queue, ItemStack stack,
                                EquipmentSlot slot, int light, BipedEntityRenderState state, CallbackInfo ci) {
        TintState.active = false;
    }
}
