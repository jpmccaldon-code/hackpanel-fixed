package com.hackpanel.mixin;

import com.hackpanel.Modules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class XrayMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hackpanel$xray(BlockState state, BlockState otherState, Direction side,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (Modules.XRAY.enabled) cir.setReturnValue(Modules.XRAY.isTarget(state));
    }
}
