package virtuoel.pehkui.mixin.client.compat115plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;
import virtuoel.pehkui.util.ScaleRenderUtils;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin
{
	@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
	private <S extends EntityRenderState> void pehkui$submit(EntityRenderer<?, S> renderer, S state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera, Operation<Void> original)
	{
		final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
		final float widthScale = scales.pehkui_getModelWidthScale();
		final float heightScale = scales.pehkui_getModelHeightScale();
		
		ScaleRenderUtils.saveLastRenderedEntity(state.entityType);
		
		matrices.pushPose();
		matrices.scale(widthScale, heightScale, widthScale);
		
		try
		{
			original.call(renderer, state, matrices, collector, camera);
		}
		finally
		{
			matrices.popPose();
			ScaleRenderUtils.clearLastRenderedEntity();
		}
	}
}
