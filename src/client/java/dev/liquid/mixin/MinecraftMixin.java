package dev.liquid.mixin;

import dev.liquid.LiquidClient;
import dev.liquid.ParticleBudget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void liquid$startTick(CallbackInfo ci) { ParticleBudget.reset(); }

    @Inject(method = "tick", at = @At("TAIL"))
    private void liquid$endTick(CallbackInfo ci) { LiquidClient.onTick((Minecraft)(Object)this); }
}
