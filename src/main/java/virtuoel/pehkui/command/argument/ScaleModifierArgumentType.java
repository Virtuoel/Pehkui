package virtuoel.pehkui.command.argument;

import java.util.Map;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.resources.Identifier;
import virtuoel.pehkui.Pehkui;
import virtuoel.pehkui.api.ScaleRegistries;
import virtuoel.pehkui.util.CommandUtils;
import virtuoel.pehkui.util.I18nUtils;
import virtuoel.pehkui.api.ScaleModifier;

/**
 * Minecraft 26.4 only sends vanilla argument types to clients, so this argument is an identifier argument
 * with suggestions computed on the server. The entry is resolved when the command runs.
 */
public final class ScaleModifierArgumentType
{
	public static final DynamicCommandExceptionType INVALID_ENTRY_EXCEPTION = new DynamicCommandExceptionType(arg ->
	{
		return I18nUtils.translate("argument.pehkui.modifier.invalid", "Unknown scale modifier '%s'", arg);
	});
	
	private ScaleModifierArgumentType()
	{
	}
	
	public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(final String name)
	{
		return Commands.argument(name, IdentifierArgument.id()).suggests((context, builder) ->
		{
			return CommandUtils.suggestIdentifiersIgnoringNamespace(Pehkui.MOD_ID, ScaleRegistries.SCALE_MODIFIERS.keySet(), builder);
		});
	}
	
	public static ScaleModifier getScaleModifierArgument(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException
	{
		final Identifier id = context.getArgument(name, Identifier.class);
		final ScaleModifier entry = resolve(ScaleRegistries.SCALE_MODIFIERS, id);
		if (entry == null)
		{
			throw INVALID_ENTRY_EXCEPTION.create(id);
		}
		return entry;
	}
	
	/**
	 * Looks up an entry, treating ids without a namespace as Pehkui ids.
	 */
	static <E> E resolve(final Map<Identifier, E> registry, final Identifier id)
	{
		E entry = ScaleRegistries.getEntry(registry, id);
		if (entry == null && id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE))
		{
			entry = ScaleRegistries.getEntry(registry, Pehkui.id(id.getPath()));
		}
		return entry;
	}
}
