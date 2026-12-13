package virtuoel.pehkui.command.argument;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import virtuoel.pehkui.api.ScaleRegistries;
import virtuoel.pehkui.util.I18nUtils;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;

/**
 * Builds and reads an argument for a Pehkui registry entry. See {@link ScaleRegistryArgument}.
 */
public final class ScaleEasingArgumentType
{
	public static final DynamicCommandExceptionType INVALID_ENTRY_EXCEPTION = new DynamicCommandExceptionType(arg ->
	{
		return I18nUtils.translate("argument.pehkui.easing.invalid", "Unknown easing '%s'", arg);
	});
	
	private ScaleEasingArgumentType()
	{
	}
	
	public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(final String name)
	{
		return ScaleRegistryArgument.argument(name, ScaleRegistries.SCALE_EASINGS, entry -> true, INVALID_ENTRY_EXCEPTION::create);
	}
	
	public static Float2FloatFunction getScaleEasingArgument(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException
	{
		final Identifier id = context.getArgument(name, Identifier.class);
		final Float2FloatFunction entry = ScaleRegistryArgument.resolve(ScaleRegistries.SCALE_EASINGS, id);
		if (entry == null)
		{
			throw INVALID_ENTRY_EXCEPTION.create(id);
		}
		return entry;
	}
	
}
