package virtuoel.pehkui.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;

public class VersionUtils
{
	private static final List<Predicate<String>> VERSION_PREDICATES = new ArrayList<>();
	
	static
	{
		final int[][] ranges =
		{
			{1, 14, 4},
			{1, 15, 2},
			{1, 16, 5},
			{1, 17, 1},
			{1, 18, 2},
			{1, 19, 4},
			{1, 20, 6},
			{1, 21, 0},
		};
		
		final String prefix = ".compat%s%s";
		
		for (final int[] range : ranges)
		{
			final int major = range[0];
			final int minor = range[1];
			
			final String predicatePrefix = String.format(prefix, major, minor);
			final String predicateMinor = predicatePrefix + ".";
			final String predicateMinorPlus = predicatePrefix + "plus.";
			final String predicateMinorMinus = predicatePrefix + "minus.";
			final String predicateMinorZero = predicatePrefix + "0.";
			final String predicateMinorZeroMinus = predicatePrefix + "0minus.";
			
			VERSION_PREDICATES.add(n -> n.contains(predicateMinor) && VersionUtils.MINOR != minor);
			VERSION_PREDICATES.add(n -> n.contains(predicateMinorPlus) && VersionUtils.MINOR < minor);
			VERSION_PREDICATES.add(n -> n.contains(predicateMinorMinus) && VersionUtils.MINOR > minor);
			VERSION_PREDICATES.add(n -> n.contains(predicateMinorZero) && (VersionUtils.MINOR != minor || VersionUtils.PATCH != 0));
			VERSION_PREDICATES.add(n -> n.contains(predicateMinorZeroMinus) && (VersionUtils.MINOR > minor || (VersionUtils.MINOR == minor && VersionUtils.PATCH > 0)));
			
			final int maxPatch = range[2];
			
			for (int i = 1; i <= maxPatch; i++)
			{
				final int patch = i;
				
				final String predicatePatch = predicatePrefix + patch + ".";
				final String predicatePatchPlus = predicatePrefix + patch + "plus.";
				final String predicatePatchMinus = predicatePrefix + patch + "minus.";
				
				VERSION_PREDICATES.add(n -> n.contains(predicatePatch) && (VersionUtils.MINOR != minor || VersionUtils.PATCH != patch));
				VERSION_PREDICATES.add(n -> n.contains(predicatePatchPlus) && (VersionUtils.MINOR < minor || (VersionUtils.MINOR == minor && VersionUtils.PATCH < patch)));
				VERSION_PREDICATES.add(n -> n.contains(predicatePatchMinus) && (VersionUtils.MINOR > minor || (VersionUtils.MINOR == minor && VersionUtils.PATCH > patch)));
			}
		}
	}
	
	public static boolean shouldApplyCompatibilityMixin(String mixinClassName)
	{
		if (mixinClassName.contains(".compat"))
		{
			for (final Predicate<String> predicate : VERSION_PREDICATES)
			{
				if (predicate.test(mixinClassName))
				{
					return false;
				}
			}
		}
		
		return true;
	}
	
	@Nullable
	public static final SemanticVersion MINECRAFT_VERSION = lookupMinecraftVersion();
	/**
	 * Real version components, e.g. 26, 4 and 0 for Minecraft 26.4.
	 */
	public static final int RELEASE_YEAR = getVersionComponent(0);
	public static final int RELEASE_DROP = getVersionComponent(1);
	public static final int RELEASE_PATCH = getVersionComponent(2);
	
	/**
	 * Legacy "1.MINOR.PATCH" components used by version checks and compat mixin names.
	 * Year-based versions (26.1 and later) count as newer than every 1.x release,
	 * so MAJOR is 1, MINOR is {@link #YEAR_BASED_MINOR} and PATCH is 0.
	 */
	public static final int YEAR_BASED_MINOR = 99;
	public static final boolean YEAR_BASED = RELEASE_YEAR > 1;
	public static final int MAJOR = YEAR_BASED ? 1 : RELEASE_YEAR;
	public static final int MINOR = YEAR_BASED ? YEAR_BASED_MINOR : RELEASE_DROP;
	public static final int PATCH = YEAR_BASED ? 0 : RELEASE_PATCH;
	
	private static SemanticVersion lookupMinecraftVersion()
	{
		final Version version = FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion();
		
		return (SemanticVersion) (version instanceof SemanticVersion ? version : null);
	}
	
	private static int getVersionComponent(int pos)
	{
		return MINECRAFT_VERSION != null ? MINECRAFT_VERSION.getVersionComponent(pos) : -1;
	}
}
