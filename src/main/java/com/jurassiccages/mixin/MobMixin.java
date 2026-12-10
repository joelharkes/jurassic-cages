package com.jurassiccages.mixin;

import com.jurassiccages.ModContent;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Like a command block that changes vanilla: a mob that is Asleep skips its thinking (no walking, no
 * looking for targets, no attacking). It still falls and can be pushed. Works for every mob, also normal ones.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void jurassicCages$sleep(CallbackInfo ci) {
		Mob mob = (Mob) (Object) this;
		if (mob.hasEffect(ModContent.ASLEEP)) {
			mob.getNavigation().stop();
			mob.setTarget(null);
			mob.setXxa(0.0F);
			mob.setYya(0.0F);
			mob.setZza(0.0F);
			mob.setJumping(false);
			ci.cancel();
		}
	}
}
