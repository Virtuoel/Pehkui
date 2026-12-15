package virtuoel.pehkui.mixin.compat117plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import virtuoel.pehkui.util.ScaleUtils;

/**
 * Slimes, magma cubes and sulfur cubes split through {@link AbstractCubeMob}. The smaller cubes are created with
 * {@code convertTo}, which already copies the scale, so this only scales their spawn height offset.
 */
@Mixin(AbstractCubeMob.class)
public class SlimeEntityMixin
{
	@ModifyExpressionValue(method = "setUpSplitCube", at = @At(value = "CONSTANT", args = "doubleValue=0.5D"))
	private double pehkui$setUpSplitCube$verticalOffset(double value)
	{
		final float scale = ScaleUtils.getBoundingBoxHeightScale((Entity) (Object) this);
		
		return scale != 1.0F ? value * scale : value;
	}
}
