package virtuoel.pehkui.util;

/**
 * Lets the owning player pass its motion scale to the client-side cape physics before each tick.
 */
public interface PehkuiCapeMotionExtensions
{
	void pehkui_setMotionScale(float scale);
}
