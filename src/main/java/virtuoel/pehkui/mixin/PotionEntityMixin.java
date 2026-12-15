package virtuoel.pehkui.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.phys.AABB;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(AbstractThrownPotion.class)
public class PotionEntityMixin
{
	@WrapOperation(method = "affectEntitiesAround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
	private AABB pehkui$affectEntitiesAround$expand(AABB obj, double x, double y, double z, Operation<AABB> original)
	{
		return original.call(obj, x * ScaleUtils.getBoundingBoxWidthScale((Entity) (Object) this), y * ScaleUtils.getBoundingBoxHeightScale((Entity) (Object) this), z * ScaleUtils.getBoundingBoxWidthScale((Entity) (Object) this));
	}
	
	@ModifyExpressionValue(method = "affectEntitiesAround", at = @At(value = "CONSTANT", args = "doubleValue=16.0D"))
	private double pehkui$affectEntitiesAround$maxDist(double value)
	{
		final float scale = ScaleUtils.getBoundingBoxWidthScale((Entity) (Object) this);
		
		return scale != 1.0F ? scale * scale * value : value;
	}
}
