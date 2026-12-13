package virtuoel.pehkui.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;
import virtuoel.pehkui.util.ScaleUtils;

/**
 * Shows entities at their normal size in inventory portraits, like vanilla does for the scale attribute.
 */
@Mixin(EntityPortraitWidget.class)
public class EntityPortraitWidgetMixin
{
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
	private static void pehkui$extractRenderState(Entity entity, CallbackInfoReturnable<EntityRenderState> info)
	{
		final EntityRenderState state = info.getReturnValue();
		final PehkuiRenderStateExtensions scales = (PehkuiRenderStateExtensions) state;
		
		state.boundingBoxWidth = ScaleUtils.divideClamped(state.boundingBoxWidth, scales.pehkui_getBoundingBoxWidthScale());
		state.boundingBoxHeight = ScaleUtils.divideClamped(state.boundingBoxHeight, scales.pehkui_getBoundingBoxHeightScale());
		state.eyeHeight = ScaleUtils.divideClamped(state.eyeHeight, scales.pehkui_getEyeHeightScale());
		
		if (state.nameTagAttachment != null)
		{
			state.nameTagAttachment = state.nameTagAttachment.multiply(scales.pehkui_getModelWidthScale(), scales.pehkui_getModelHeightScale(), scales.pehkui_getModelWidthScale());
		}
		
		scales.pehkui_resetScales();
	}
}
