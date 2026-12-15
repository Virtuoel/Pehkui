package virtuoel.pehkui.mixin.compat117plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin
{
	@ModifyExpressionValue(method = "dealDefaultKnockback", at = @At(value = "CONSTANT", args = "doubleValue=0.4000000059604645D"))
	private double pehkui$dealDefaultKnockback$knockback(double value, DamageSource source)
	{
		final float scale = ScaleUtils.getKnockbackScale(source.getEntity());
		
		return scale != 1.0F ? scale * value : value;
	}
	
	@ModifyExpressionValue(method = "blockedByItem", at = @At(value = "CONSTANT", args = "doubleValue=0.5D"))
	private double pehkui$blockedByItem$knockback(double value)
	{
		final float scale = ScaleUtils.getKnockbackScale((Entity) (Object) this);
		
		return scale != 1.0F ? scale * value : value;
	}
	
	/**
	 * Attack knockback from mobs and players goes through this method in 26.4, so it replaces the old per-attack constants.
	 */
	@ModifyVariable(method = "causeExtraKnockback", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float pehkui$causeExtraKnockback$knockback(float value)
	{
		final float scale = ScaleUtils.getKnockbackScale((Entity) (Object) this);
		
		return scale != 1.0F ? scale * value : value;
	}
	
	@Inject(at = @At("RETURN"), method = "createItemStackToDrop")
	private void pehkui$createItemStackToDrop(ItemStack stack, boolean randomly, boolean thrown, CallbackInfoReturnable<ItemEntity> info)
	{
		final ItemEntity entity = info.getReturnValue();
		
		if (entity != null && (Object) this instanceof Player)
		{
			ScaleUtils.setScaleOfDrop(entity, (Entity) (Object) this);
			
			final float scale = ScaleUtils.getEyeHeightScale((Entity) (Object) this);
			
			if (scale != 1.0F)
			{
				final Vec3 pos = entity.position();
				
				entity.setPos(pos.x, pos.y + ((1.0F - scale) * 0.3D), pos.z);
			}
		}
	}
}
