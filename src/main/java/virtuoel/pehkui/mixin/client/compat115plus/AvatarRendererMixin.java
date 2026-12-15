package virtuoel.pehkui.mixin.client.compat115plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.phys.Vec3;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin
{
	@ModifyReturnValue(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
	private Vec3 pehkui$getRenderOffset(Vec3 original, AvatarRenderState state)
	{
		// The crouching offset is applied before the model scale, so scale it here.
		final float heightScale = ((PehkuiRenderStateExtensions) state).pehkui_getModelHeightScale();
		
		if (state.isCrouching && heightScale != 1.0F)
		{
			return original.add(0.0D, state.scale * -2.0F / 16.0F * (heightScale - 1.0F), 0.0D);
		}
		
		return original;
	}
}
