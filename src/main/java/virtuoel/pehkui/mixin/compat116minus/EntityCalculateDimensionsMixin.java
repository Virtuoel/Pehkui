package virtuoel.pehkui.mixin.compat116minus;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import virtuoel.pehkui.util.ReflectionUtils;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(Entity.class)
public abstract class EntityCalculateDimensionsMixin
{
	@Shadow Level level;
	@Shadow @Final @Mutable EntityType<?> type;
	@Shadow abstract void move(MoverType type, Vec3 movement);
	
	@Inject(method = "refreshDimensions", at = @At(value = "INVOKE", shift = Shift.AFTER, ordinal = 1, target = "Lnet/minecraft/world/entity/Entity;setBoundingBox(Lnet/minecraft/world/phys/AABB;)V"))
	private void pehkui$calculateDimensions(CallbackInfo info, @Local(ordinal = 0) EntityDimensions previous, @Local(ordinal = 1) EntityDimensions current)
	{
		final float currentWidth = ReflectionUtils.getDimensionsWidth(current);
		final float previousWidth = ReflectionUtils.getDimensionsWidth(previous);
		if (this.level.isClientSide && type == EntityType.PLAYER && currentWidth > previousWidth)
		{
			final float scale = ScaleUtils.getBoundingBoxWidthScale((Entity) (Object) this);
			final float dist = (previousWidth - currentWidth) / 2.0F;
			
			move(MoverType.SELF, new Vec3(dist / scale, 0.0D, dist / scale));
		}
	}
	
	@ModifyVariable(method = "refreshDimensions", at = @At("STORE"))
	private float pehkui$calculateDimensions$vector(float value)
	{
		final float scale = ScaleUtils.getBoundingBoxWidthScale((Entity) (Object) this);
		
		return (scale != 1.0F ? value / scale : value) / 2.0F;
	}
}
