package virtuoel.pehkui.command.argument;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import virtuoel.pehkui.api.ScaleRegistries;
import virtuoel.pehkui.util.I18nUtils;
import virtuoel.pehkui.api.ScaleType;

/**
 * Builds and reads an argument for a Pehkui registry entry. See {@link ScaleRegistryArgument}.
 */
public final class ScaleTypeArgumentType
{
	public static final DynamicCommandExceptionType INVALID_ENTRY_EXCEPTION = new DynamicCommandExceptionType(arg ->
	{
		return I18nUtils.translate("argument.pehkui.type.invalid", "Unknown scale type '%s'", arg);
	});
	
	private ScaleTypeArgumentType()
	{
	}
	
	public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(final String name)
	{
		return ScaleRegistryArgument.argument(name, ScaleRegistries.SCALE_TYPES, entry -> true, INVALID_ENTRY_EXCEPTION::create);
	}
	
	public static ScaleType getScaleTypeArgument(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException
	{
		final Identifier id = context.getArgument(name, Identifier.class);
		final ScaleType entry = ScaleRegistryArgument.resolve(ScaleRegistries.SCALE_TYPES, id);
		if (entry == null)
		{
			throw INVALID_ENTRY_EXCEPTION.create(id);
		}
		return entry;
	}
	
}
