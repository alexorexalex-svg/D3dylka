package com.dedylka.client.mixin;

import com.aegis.visual.DedylkaVisualClient;

import net.minecraft.client.render.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(DebugRenderer.class)
public abstract class DebugRendererMixin {

    @ModifyArgs(
            method = "drawBox(Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/math/Box;FFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/VertexConsumer;vertex(FFFFFFFFF)V"
            ),
            require = 0
    )
    private static void dedylka$blackHitboxLines(Args args) {

        if (DedylkaVisualClient.blackHitboxes) {
            args.set(3, 0.0f);
            args.set(4, 0.0f);
            args.set(5, 0.0f);
        }
    }
}