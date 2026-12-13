package virtuoel.pehkui.mixin.client.compat1205plus;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ShulkerRenderer;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;

@Mixin(ShulkerRenderer.class)
public class ShulkerEntityRendererMixin
{
	/**
	 * Keeps a scaled shulker flush against the block face it is attached to. The model
	 * scale is applied around the entity origin, so wall and ceiling shulkers need the
	 * scaled-away gap translated back.
	 */
	@Inject(at = @At("RETURN"), method = "setupRotations")
	private void pehkui$setupRotations(ShulkerRenderState state, PoseStack matrices, float bodyRot, float entityScale, CallbackInfo info)
	{
		final Direction face = state.attachFace;
		if (face != Direction.DOWN)
		{
			final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
			final float h = scales.pehkui_getModelHeightScale();
			if (face != Direction.UP)
			{
				final float w = scales.pehkui_getModelWidthScale();
				if (w != 1.0F || h != 1.0F)
				{
					matrices.translate(0.0, -((1.0F - w) * 0.5F) / w, -((1.0F - h) * 0.5F) / h);
				}
			}
			else if (h != 1.0F)
			{
				matrices.translate(0.0, -(1.0F - h) / h, 0.0);
			}
		}
	}
}
