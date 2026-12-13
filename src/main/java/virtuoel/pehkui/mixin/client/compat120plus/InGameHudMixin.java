package virtuoel.pehkui.mixin.client.compat120plus;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import virtuoel.pehkui.util.ScaleRenderUtils;
import virtuoel.pehkui.util.ScaleUtils;

@Mixin(Hud.class)
public abstract class InGameHudMixin
{
	@Shadow
	abstract @Nullable Player getCameraPlayer();
	
	@Shadow @Final
	private Minecraft minecraft;
	
	@ModifyArg(method = "extractPlayerHealth", index = 0, at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
	private float pehkui$extractPlayerHealth$maxHealth(float value)
	{
		final float healthScale = ScaleUtils.getHealthScale(getCameraPlayer(), ScaleRenderUtils.getTickDelta(minecraft));
		
		return healthScale != 1.0F ? value * healthScale : value;
	}
}
