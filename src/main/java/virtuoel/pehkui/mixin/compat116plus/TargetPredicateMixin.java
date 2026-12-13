package virtuoel.pehkui.mixin.compat116plus;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(TargetingConditions.class)
public class TargetPredicateMixin
{
	@Shadow boolean testInvisible;
	
	@ModifyExpressionValue(method = "test(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At(value = "CONSTANT", args = "doubleValue=2.0D"))
	private double pehkui$test$minDistance(double value, ServerLevel level, @Nullable LivingEntity baseEntity, LivingEntity targetEntity)
	{
		if (testInvisible)
		{
			final float scale = ScaleUtils.getVisibilityScale(targetEntity);
			
			return scale != 1.0F ? value * scale : value;
		}
		
		return value;
	}
}
