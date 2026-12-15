package virtuoel.pehkui.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import virtuoel.pehkui.util.PehkuiRenderStateExtensions;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements PehkuiRenderStateExtensions
{
	@Unique private float pehkui$modelWidthScale = 1.0F;
	@Unique private float pehkui$modelHeightScale = 1.0F;
	@Unique private float pehkui$heldItemScale = 1.0F;
	@Unique private float pehkui$boundingBoxWidthScale = 1.0F;
	@Unique private float pehkui$boundingBoxHeightScale = 1.0F;
	@Unique private float pehkui$eyeHeightScale = 1.0F;
	
	@Override
	public float pehkui_getModelWidthScale()
	{
		return pehkui$modelWidthScale;
	}
	
	@Override
	public float pehkui_getModelHeightScale()
	{
		return pehkui$modelHeightScale;
	}
	
	@Override
	public float pehkui_getHeldItemScale()
	{
		return pehkui$heldItemScale;
	}
	
	@Override
	public float pehkui_getBoundingBoxWidthScale()
	{
		return pehkui$boundingBoxWidthScale;
	}
	
	@Override
	public float pehkui_getBoundingBoxHeightScale()
	{
		return pehkui$boundingBoxHeightScale;
	}
	
	@Override
	public float pehkui_getEyeHeightScale()
	{
		return pehkui$eyeHeightScale;
	}
	
	@Override
	public void pehkui_setScales(float modelWidth, float modelHeight, float heldItem, float boundingBoxWidth, float boundingBoxHeight, float eyeHeight)
	{
		pehkui$modelWidthScale = modelWidth;
		pehkui$modelHeightScale = modelHeight;
		pehkui$heldItemScale = heldItem;
		pehkui$boundingBoxWidthScale = boundingBoxWidth;
		pehkui$boundingBoxHeightScale = boundingBoxHeight;
		pehkui$eyeHeightScale = eyeHeight;
	}
}
