package virtuoel.pehkui.mixin.client.compat1193plus;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import virtuoel.pehkui.util.ScaleRenderUtils;

/**
 * Shrinks the camera near plane for small entities. The culling frustum uses the
 * same near plane, so the in-wall overlay check (which tests the near plane bounds)
 * follows the scaled camera too.
 */
@Mixin(Camera.class)
public class CameraMixin
{
	@Shadow @Final
	private Minecraft minecraft;
	
	@Shadow
	private @Nullable Entity entity;
	
	@ModifyExpressionValue(method = { "update", "createCullFrustum" }, at = @At(value = "CONSTANT", args = "floatValue=0.05F"))
	private float pehkui$nearPlane(float value)
	{
		return ScaleRenderUtils.modifyProjectionMatrixDepth(value, entity, ScaleRenderUtils.getTickDelta(minecraft));
	}
}
