package virtuoel.pehkui.mixin.compat121plus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(SulfurCube.class)
public abstract class SulfurCubeEntityMixin
{
	/**
	 * Players push a cube that carries a block when their centers are within a fixed 1.3 blocks.
	 * Divide the distance by the cube's width scale so a large cube can still be pushed from its side,
	 * and a small one only from close by.
	 */
	@ModifyExpressionValue(method = "playerPush", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;horizontalDistance()D"))
	private double pehkui$playerPush$distance(double distance)
	{
		final float scale = ScaleUtils.getBoundingBoxWidthScale((SulfurCube) (Object) this);
		
		return scale != 1.0F && scale > 0.0F ? distance / scale : distance;
	}
}
