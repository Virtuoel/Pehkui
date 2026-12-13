package virtuoel.pehkui.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.client.entity.ClientAvatarState;
import virtuoel.pehkui.util.PehkuiCapeMotionExtensions;

@Mixin(ClientAvatarState.class)
public class ClientAvatarStateMixin implements PehkuiCapeMotionExtensions
{
	@Unique private float pehkui$motionScale = 1.0F;
	
	@Override
	public void pehkui_setMotionScale(float scale)
	{
		pehkui$motionScale = scale;
	}
	
	@ModifyExpressionValue(method = "moveCloak", at = { @At(value = "CONSTANT", args = "doubleValue=10.0D"), @At(value = "CONSTANT", args = "doubleValue=-10.0D") })
	private double pehkui$moveCloak$limits(double value)
	{
		return pehkui$motionScale != 1.0F ? pehkui$motionScale * value : value;
	}
}
