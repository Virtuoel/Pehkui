package virtuoel.pehkui.command.argument;

import java.util.function.DoubleBinaryOperator;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import virtuoel.pehkui.api.ScaleOperations;
import virtuoel.pehkui.api.ScaleRegistries;
import virtuoel.pehkui.mixin.OperationArgumentTypeAccessor;

/**
 * Builds and reads an argument for a scale operation. See {@link ScaleRegistryArgument}.
 */
public final class ScaleOperationArgumentType
{
	private static final SimpleCommandExceptionType INVALID_OPERATION = OperationArgumentTypeAccessor.getInvalidOperationException();
	private static final SimpleCommandExceptionType DIVISION_ZERO_EXCEPTION = OperationArgumentTypeAccessor.getDivisionZeroException();
	
	private ScaleOperationArgumentType()
	{
	}
	
	public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(final String name)
	{
		return ScaleRegistryArgument.argument(name, ScaleRegistries.SCALE_OPERATIONS, entry -> entry != ScaleOperations.NOOP, id -> INVALID_OPERATION.create());
	}
	
	public static Operation getOperation(CommandContext<CommandSourceStack> commandContext, String name) throws CommandSyntaxException
	{
		final DoubleBinaryOperator entry = ScaleRegistryArgument.resolve(ScaleRegistries.SCALE_OPERATIONS, commandContext.getArgument(name, Identifier.class));
		
		if (entry == null || entry == ScaleOperations.NOOP)
		{
			throw INVALID_OPERATION.create();
		}
		else if (entry == ScaleOperations.DIVIDE)
		{
			return (curr, arg) ->
			{
				if (arg == 0)
				{
					throw DIVISION_ZERO_EXCEPTION.create();
				}
				else
				{
					return entry.applyAsDouble(curr, arg);
				}
			};
		}
		
		return entry::applyAsDouble;
	}
	
	@FunctionalInterface
	public interface Operation
	{
		double apply(double curr, double arg) throws CommandSyntaxException;
	}
}
