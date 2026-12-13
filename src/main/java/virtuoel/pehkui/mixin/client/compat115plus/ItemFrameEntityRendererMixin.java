package virtuoel.pehkui.mixin.client.compat115plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;

@Mixin(ItemFrameRenderer.class)
public class ItemFrameEntityRendererMixin
{
	@ModifyVariable(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "STORE"))
	private Vec3 pehkui$submit(Vec3 value, @Local(argsOnly = true) ItemFrameRenderState state)
	{
		final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
		final float widthScale = scales.pehkui_getBoundingBoxWidthScale();
		final float heightScale = scales.pehkui_getBoundingBoxHeightScale();
		
		if (widthScale != 1.0F || heightScale != 1.0F)
		{
			value = value.multiply(1.0F / widthScale, 1.0F / heightScale, 1.0F / widthScale);
			
			final Direction facing = state.direction;
			
			final double widthOffset = ((0.0625D - (0.03125D * widthScale)) - 0.03125D) / widthScale;
			final double heightOffset = ((0.0625D - (0.03125D * heightScale)) - 0.03125D) / heightScale;
			
			value = value.add(widthOffset * facing.getStepX(), heightOffset * facing.getStepY(), widthOffset * facing.getStepZ());
		}
		
		return value;
	}
}
