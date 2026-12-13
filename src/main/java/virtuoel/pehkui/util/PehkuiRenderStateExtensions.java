package virtuoel.pehkui.util;

/**
 * Scales captured when an entity's render state is extracted, so rendering code can apply them
 * without access to the entity. All values default to 1.
 */
public interface PehkuiRenderStateExtensions
{
	float pehkui_getModelWidthScale();
	
	float pehkui_getModelHeightScale();
	
	float pehkui_getHeldItemScale();
	
	float pehkui_getBoundingBoxWidthScale();
	
	float pehkui_getBoundingBoxHeightScale();
	
	float pehkui_getEyeHeightScale();
	
	void pehkui_setScales(float modelWidth, float modelHeight, float heldItem, float boundingBoxWidth, float boundingBoxHeight, float eyeHeight);
	
	default void pehkui_resetScales()
	{
		pehkui_setScales(1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
	}
}
