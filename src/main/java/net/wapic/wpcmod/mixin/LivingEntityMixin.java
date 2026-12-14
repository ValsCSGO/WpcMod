package net.wapic.wpcmod.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.wapic.wpcmod.events.EntityEvents;
import net.wapic.wpcmod.features.general.Freecam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

	@Inject(at = @At("HEAD"), method = "handleEntityEvent")
	public void onEntityDeath(byte id, CallbackInfo ci) {
		if (id == 3) {
			EntityEvents.DEATH.invoker().onEntityDeath((LivingEntity) (Object) this);
		}
	}

	@Inject(method = "swing", at = @At("HEAD"), cancellable = true)
	private void freecam_disableSwing(InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity, CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.Companion.isEnabled()) {
			cir.setReturnValue(false);
		}
	}
}
