package virtuoel.pehkui.mixin.client.compat121plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity, S extends EntityRenderState>
{
	// Before finalizeRenderState, so that the shadow it extracts already sees the scales
	@Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;finalizeRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)V"))
	private void pehkui$createRenderState(T entity, float tickDelta, CallbackInfoReturnable<S> info, @Local S state)
	{
		final float widthScale = ScaleUtils.getModelWidthScale(entity, tickDelta);
		final float heightScale = ScaleUtils.getModelHeightScale(entity, tickDelta);
		
		((PehkuiRenderStateExtensions) state).pehkui_setScales(
			widthScale,
			heightScale,
			ScaleUtils.getHeldItemScale(entity, tickDelta),
			ScaleUtils.getBoundingBoxWidthScale(entity, tickDelta),
			ScaleUtils.getBoundingBoxHeightScale(entity, tickDelta),
			ScaleUtils.getEyeHeightScale(entity, tickDelta)
		);
		
	}

	@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
	private void pehkui$submit$nameDisplay(EntityRenderer<T, S> renderer, S state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera, Operation<Void> original)
	{
		final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
		matrices.pushPose();
		matrices.scale(1.0F / scales.pehkui_getModelWidthScale(), 1.0F / scales.pehkui_getModelHeightScale(), 1.0F / scales.pehkui_getModelWidthScale());
		try
		{
			original.call(renderer, state, matrices, collector, camera);
		}
		finally
		{
			matrices.popPose();
		}
	}
	
	@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitLeash(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/EntityRenderState$LeashState;)V"))
	private void pehkui$submit$leash(SubmitNodeCollector collector, PoseStack matrices, EntityRenderState.LeashState leashState, Operation<Void> original, @Local(argsOnly = true) S state)
	{
		final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
		final float widthScale = scales.pehkui_getModelWidthScale();
		final float heightScale = scales.pehkui_getModelHeightScale();
		
		matrices.pushPose();
		matrices.scale(1.0F / widthScale, 1.0F / heightScale, 1.0F / widthScale);
		original.call(collector, matrices, leashState);
		matrices.popPose();
	}
	
	@ModifyExpressionValue(method = "extractShadow", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getShadowRadius(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)F"))
	private float pehkui$extractShadow$radius(float radius, @Local(argsOnly = true) S state)
	{
		return radius * ((PehkuiRenderStateExtensions) state).pehkui_getModelWidthScale();
	}
}
