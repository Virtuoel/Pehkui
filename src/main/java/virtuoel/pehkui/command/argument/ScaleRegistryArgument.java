package virtuoel.pehkui.command.argument;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.resources.Identifier;
import virtuoel.pehkui.Pehkui;
import virtuoel.pehkui.util.CommandUtils;

/**
 * An identifier argument that only accepts ids of entries in one of Pehkui's registries.
 * <p>
 * Minecraft 26.4 only syncs vanilla argument types to clients and no longer has an API for modded ones.
 * This argument validates entries on the server, so a value like {@code 0.5} is not mistaken for a scale type,
 * while clients see it as a plain {@link IdentifierArgument} and ask the server for suggestions.
 * Ids without a namespace resolve to Pehkui's namespace.
 */
public final class ScaleRegistryArgument<E> implements SerializableArgument.ContextFree<Identifier>
{
	private static final Collection<String> EXAMPLES = List.of("pehkui:base", "pehkui:height");
	
	private final Map<Identifier, E> registry;
	private final Predicate<E> isValid;
	private final Function<Identifier, CommandSyntaxException> invalidEntry;
	
	private ScaleRegistryArgument(final Map<Identifier, E> registry, final Predicate<E> isValid, final Function<Identifier, CommandSyntaxException> invalidEntry)
	{
		this.registry = registry;
		this.isValid = isValid;
		this.invalidEntry = invalidEntry;
	}
	
	public static <E> RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(final String name, final Map<Identifier, E> registry, final Predicate<E> isValid, final Function<Identifier, CommandSyntaxException> invalidEntry)
	{
		return Commands.argument(name, new ScaleRegistryArgument<>(registry, isValid, invalidEntry).toBrigadier())
			.suggests(SuggestionProviders.serverOnly((server, context, builder) ->
			{
				return CommandUtils.suggestIdentifiersIgnoringNamespace(
					Pehkui.MOD_ID,
					registry.entrySet().stream().filter(e -> isValid.test(e.getValue())).map(Map.Entry::getKey).toList(),
					builder
				);
			}));
	}
	
	/**
	 * Looks up an entry, treating ids without a namespace as Pehkui ids.
	 */
	public static <E> E resolve(final Map<Identifier, E> registry, final Identifier id)
	{
		E entry = registry.get(id);
		if (entry == null && id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE))
		{
			entry = registry.get(Pehkui.id(id.getPath()));
		}
		return entry;
	}
	
	@Override
	public Identifier parse(final StringReader reader) throws CommandSyntaxException
	{
		final int start = reader.getCursor();
		final Identifier id = Identifier.read(reader);
		final E entry = resolve(registry, id);
		
		if (entry == null || !isValid.test(entry))
		{
			reader.setCursor(start);
			throw invalidEntry.apply(id);
		}
		
		return id;
	}
	
	@Override
	public SerializableArgument.Type<? extends SerializableArgument.ContextFree<Identifier>> type()
	{
		return IdentifierArgument.TYPE;
	}
	
	@Override
	public Collection<String> getExamples()
	{
		return EXAMPLES;
	}
	
	/**
	 * The identifier argument type encodes a single instance and checks equality before writing it,
	 * so this argument has to compare equal to that instance to be sent as one.
	 */
	@Override
	public boolean equals(final Object obj)
	{
		return obj == this || obj == IdentifierArgument.INSTANCE;
	}
	
	@Override
	public int hashCode()
	{
		return IdentifierArgument.INSTANCE.hashCode();
	}
}
