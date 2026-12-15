package virtuoel.pehkui.mixin.client.compat1194plus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import virtuoel.pehkui.util.ScaleRenderUtils;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin
{
	@WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
	private void pehkui$submitArmWithItem(ItemStackRenderState item, PoseStack matrices, SubmitNodeCollector collector, int light, int overlay, int outlineColor, Operation<Void> original)
	{
		final Minecraft client = Minecraft.getInstance();
		final float scale = client.player == null ? 1.0F : ScaleUtils.getHeldItemScale(client.player, ScaleRenderUtils.getTickDelta(client));
		
		matrices.pushPose();
		
		if (scale != 1.0F)
		{
			matrices.scale(scale, scale, scale);
		}
		
		original.call(item, matrices, collector, light, overlay, outlineColor);
		matrices.popPose();
	}
}
