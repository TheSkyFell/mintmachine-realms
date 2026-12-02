package com.mintmachine.realms.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mintmachine.realms.air.BacktankAir;

import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/**
 * Northstar Redux 0.6.5/0.6.6, NorthstarOxygen.onBreathe (its LivingBreatheEvent handler): when a sealed suit has no
 * oxygen of its own left, the player breathes from a Create backtank instead of choking ({@link BacktankAir}).
 * Everything else, including the suit's own tank, stays with Northstar.
 */
@Mixin(targets = "com.lightning.northstar.world.oxygen.NorthstarOxygen")
public abstract class SuitAirMixin {
    @Inject(method = "onBreathe", at = @At("HEAD"), cancellable = true)
    private static void mintmachine_realms$backtankAir(LivingBreatheEvent event, CallbackInfo ci) {
        if (BacktankAir.breathe(event)) {
            ci.cancel();
        }
    }
}
