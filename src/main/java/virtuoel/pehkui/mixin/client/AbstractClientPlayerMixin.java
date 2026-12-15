package virtuoel.pehkui.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import virtuoel.pehkui.util.PehkuiCapeMotionExtensions;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin
{
	@Shadow @Final private ClientAvatarState clientAvatarState;
	
	@Inject(method = "tick", at = @At("HEAD"))
	private void pehkui$tick(CallbackInfo info)
	{
		((PehkuiCapeMotionExtensions) clientAvatarState).pehkui_setMotionScale(ScaleUtils.getMotionScale((Entity) (Object) this));
	}
}
