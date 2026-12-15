package virtuoel.pehkui.test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import java.util.function.IntPredicate;

import javax.imageio.ImageIO;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import virtuoel.pehkui.api.ScaleType;
import virtuoel.pehkui.api.ScaleTypes;
import virtuoel.pehkui.util.I18nUtils;

/**
 * Runs Pehkui in a real client with an integrated server: the /scale command and its arguments,
 * entity selector options, scale data saved with the entity, and scaled rendering checked through screenshots.
 */
public class PehkuiClientTest implements FabricClientGameTest
{
	// Pig skin under daylight shading: red 120-255 with green and blue about equal and well below red.
	private static final IntPredicate PIG_PINK = rgb -> r(rgb) > 120 && r(rgb) - g(rgb) > 30 && r(rgb) - b(rgb) > 30 && Math.abs(g(rgb) - b(rgb)) < 25;
	// First-person diamond shading: teal, with green and blue well above red.
	private static final IntPredicate DIAMOND = rgb -> g(rgb) > 50 && g(rgb) - r(rgb) > 40 && b(rgb) - r(rgb) > 30;
	private static final String PIG = "@e[type=pig,tag=pehkui_test,limit=1]";
	
	@Override
	public void runTest(ClientGameTestContext context)
	{
		String external = System.getenv("PEHKUI_TEST_SERVER");
		if (external != null && !external.isBlank())
		{
			checkExternalServer(context, external);
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().adjustSettings(settings -> settings.setAllowCommands(true)).create())
		{
			sp.getConnection().waitForChunksRender();
			sp.getServer().runCommand("gamemode creative @a");
			sp.getServer().runCommand("time set noon");
			sp.getServer().runCommand("gamerule advance_time false");
			sp.getServer().runCommand("weather clear");
			sp.getServer().runCommand("fill -8 99 -4 8 99 14 stone");
			sp.getServer().runCommand("fill -8 100 -4 8 120 14 air");
			sp.getServer().runCommand("tp @p 0 100 0 0 0");
			sp.getServer().runCommand("summon pig 0 100 5 {NoAI:1b,Silent:1b,Rotation:[90f,0f],Tags:[\"pehkui_test\"],CustomName:\"Scaled Pig\",CustomNameVisible:1b}");
			context.waitTicks(10);
			
			testCommandTreeReachedClient(context);
			testCommands(context, sp);
			testSelectorOptions(sp);
			testSavedScaleData(sp);
			testEntityRendering(context, sp);
			testNameTagRendering(context, sp);
			testHeldItemRendering(context, sp);
			testSulfurCube(context, sp);
		}
	}
	
	/**
	 * The client only accepts vanilla argument types, so if the scale arguments did not serialize the player would be disconnected.
	 */
	private void testCommandTreeReachedClient(ClientGameTestContext context)
	{
		final boolean hasScale = context.computeOnClient(mc ->
		{
			final CommandDispatcher<?> dispatcher = dispatcher(mc.getConnection().commandSuggestions());
			final CommandNode<?> scale = dispatcher.getRoot().getChild("scale");
			return scale != null && scale.getChild("operation") != null && scale.getChild("get") != null;
		});
		check(hasScale, "client command tree has /scale with its operation argument");

		check(I18nUtils.translate("commands.pehkui.scale.reset.success", "Reset scale").getContents() instanceof TranslatableContents, "command feedback uses translation keys when the Fabric resource loader is present");
	}
	
	private void testCommands(ClientGameTestContext context, TestSingleplayerContext sp)
	{
		sp.getServer().runCommand("scale set pehkui:base 2 " + PIG);
		check(targetScale(sp, ScaleTypes.BASE, true) == 2.0F, "scale set with a scale type sets the pig's target base scale");
		
		sp.getServer().runCommand("scale set 0.5 @p");
		check(targetScale(sp, ScaleTypes.BASE, false) == 0.5F, "scale set without a scale type parses the number as the value");
		
		sp.getServer().runCommand("scale multiply pehkui:height 3 @p");
		check(targetScale(sp, ScaleTypes.HEIGHT, false) == 3.0F, "scale multiply applies to the height scale");
		
		sp.getServer().runCommand("scale divide pehkui:height 0 @p");
		check(targetScale(sp, ScaleTypes.HEIGHT, false) == 3.0F, "dividing by zero is rejected");
		
		sp.getServer().runCommand("scale set pehkui:not_a_type 4 @p");
		sp.getServer().runCommand("scale noop pehkui:base 4 @p");
		check(targetScale(sp, ScaleTypes.BASE, false) == 0.5F, "unknown scale types and the noop operation are rejected");
		
		sp.getServer().runCommand("scale reset @p");
		check(targetScale(sp, ScaleTypes.BASE, false) == 1.0F && targetScale(sp, ScaleTypes.HEIGHT, false) == 1.0F, "scale reset restores the defaults");
		
		context.waitTicks(30);
		final float[] pig = sp.getServer().computeOnServer(server ->
		{
			final Pig e = pig(server);
			return new float[] { ScaleTypes.BASE.getScaleData(e).getScale(), e.getBbWidth() };
		});
		System.out.println("[pehkui-test] pig base scale " + pig[0] + ", bounding box width " + pig[1]);
		check(Math.abs(pig[0] - 2.0F) < 0.001F, "pig reaches the target scale after the scale tick delay");
		check(Math.abs(pig[1] - 0.9F * 2.0F) < 0.01F, "pig bounding box width doubles");
	}
	
	private void testSelectorOptions(TestSingleplayerContext sp)
	{
		sp.getServer().runCommand("tag @e[type=pig,pehkui.scale_type=pehkui:base,pehkui.scale=1.9..2.1] add pehkui_selected");
		sp.getServer().runCommand("tag @e[type=pig,pehkui.scale_type=pehkui:base,pehkui.scale=..1.5] add pehkui_wrong");
		final boolean[] tags = sp.getServer().computeOnServer(server ->
		{
			final Pig e = pig(server);
			return new boolean[] { e.entityTags().contains("pehkui_selected"), e.entityTags().contains("pehkui_wrong") };
		});
		check(tags[0] && !tags[1], "pehkui.scale selector option matches the scaled pig only for its range");
	}
	
	private void testSavedScaleData(TestSingleplayerContext sp)
	{
		final float[] loaded = sp.getServer().computeOnServer(server ->
		{
			final Pig e = pig(server);
			final ServerLevel level = server.overworld();
			final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
			e.saveWithoutId(output);
			final CompoundTag saved = output.buildResult();
			
			final Pig copy = EntityTypes.PIG.create(level, EntitySpawnReason.COMMAND);
			copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
			return new float[] { saved.contains("pehkui:scale_data_types") ? 1.0F : 0.0F, ScaleTypes.BASE.getScaleData(copy).getBaseScale() };
		});
		check(loaded[0] == 1.0F, "saved entity data contains pehkui:scale_data_types");
		check(loaded[1] == 2.0F, "a pig loaded from the saved data keeps base scale 2");
	}
	
	/**
	 * Builds a fresh render state for the test pig, the way the level renderer does each frame, and reads its shadow radius.
	 */
	private static float pigShadowRadius(ClientGameTestContext context)
	{
		return context.computeOnClient(mc ->
		{
			final Pig pig = mc.level.getEntitiesOfClass(Pig.class, mc.player.getBoundingBox().inflate(32.0D)).getFirst();
			return mc.getEntityRenderDispatcher().getRenderer(pig).createRenderState(pig, 1.0F).shadowRadius;
		});
	}
	
	private void testEntityRendering(ClientGameTestContext context, TestSingleplayerContext sp)
	{
		context.runOnClient(mc -> mc.gui.hud.toggle());
		context.waitTicks(5);
		final int large = count(context.takeScreenshot("pehkui-pig-scale-2"), PIG_PINK);
		final float largeShadow = pigShadowRadius(context);
		
		sp.getServer().runCommand("scale set pehkui:base 1 " + PIG);
		context.waitTicks(30);
		final int normal = count(context.takeScreenshot("pehkui-pig-scale-1"), PIG_PINK);
		final float normalShadow = pigShadowRadius(context);
		System.out.println("[pehkui-test] pink pixels at scale 1: " + normal + ", at scale 2: " + large);
		check(normal > 500, "pig is visible at scale 1");
		check(large > normal * 2.5F, "pig model is drawn larger at scale 2");
		System.out.println("[pehkui-test] pig shadow radius at scale 1: " + normalShadow + ", at scale 2: " + largeShadow);
		check(normalShadow > 0.0F && Math.abs(largeShadow - normalShadow * 2.0F) < 0.01F, "pig shadow radius doubles at scale 2");
		
		sp.getServer().runCommand("scale set pehkui:base 0.5 @p");
		sp.getServer().runCommand("scale set pehkui:base 3 " + PIG);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		context.waitTicks(30);
		context.takeScreenshot("pehkui-small-player-large-pig");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		sp.getServer().runCommand("scale reset @p");
		sp.getServer().runCommand("scale set pehkui:base 1 " + PIG);
		context.runOnClient(mc -> mc.gui.hud.toggle());
		context.waitTicks(30);
	}
	
	private void testNameTagRendering(ClientGameTestContext context, TestSingleplayerContext sp)
	{
		for (String scale : new String[] { "1", "3", "0.3" })
		{
			sp.getServer().runCommand("scale set pehkui:base " + scale + " " + PIG);
			context.waitTicks(30);
			context.runOnClient(mc -> mc.gui.hud.getChat().clearMessages(false));
			context.waitTicks(2);
			context.takeScreenshot("pehkui-name-tag-scale-" + scale);
		}
		sp.getServer().runCommand("scale set pehkui:base 1 " + PIG);
		context.waitTicks(30);
	}

	private void testHeldItemRendering(ClientGameTestContext context, TestSingleplayerContext sp)
	{
		sp.getServer().runCommand("item replace entity @p weapon.mainhand with diamond");
		context.waitTicks(20);
		final int normal = countInHandArea(context.takeScreenshot("pehkui-held-item-1"), DIAMOND);
		
		// At held item scale 2 the diamond runs off the screen edge, so the pixel check compares scale 1 with 0.5.
		// The scale 2 screenshot is kept as visual evidence.
		sp.getServer().runCommand("scale set pehkui:held_item 0.5 @p");
		context.waitTicks(30);
		final int small = countInHandArea(context.takeScreenshot("pehkui-held-item-0.5"), DIAMOND);
		
		sp.getServer().runCommand("scale set pehkui:held_item 2 @p");
		context.waitTicks(30);
		final int large = countInHandArea(context.takeScreenshot("pehkui-held-item-2"), DIAMOND);
		System.out.println("[pehkui-test] diamond pixels in hand at held item scale 0.5: " + small + ", 1: " + normal + ", 2: " + large);
		check(normal > 2000, "held diamond is visible");
		check(normal > small * 2.0F, "held item is drawn smaller at held item scale 0.5");
		check(large > normal, "held item is drawn larger at held item scale 2");
		
		sp.getServer().runCommand("scale reset @p");
	}
	
	/**
	 * A cube that carries a block is pushed by players whose center is within 1.3 blocks of its center.
	 * At base scale 6 a player touching its side is farther than that, so Pehkui scales the check.
	 */
	private void testSulfurCube(ClientGameTestContext context, TestSingleplayerContext sp)
	{
		sp.getServer().runCommand("summon sulfur_cube 4.5 100 9.5 {NoAI:1b,Silent:1b,Tags:[\"pehkui_cube\"]}");
		sp.getServer().runCommand("scale set pehkui:base 6 @e[type=sulfur_cube,tag=pehkui_cube,limit=1]");
		context.waitTicks(30);
		final double[] push = sp.getServer().computeOnServer(server ->
		{
			final net.minecraft.world.entity.monster.cubemob.SulfurCube cube = server.overworld().getEntities(EntityTypeTest.forClass(net.minecraft.world.entity.monster.cubemob.SulfurCube.class), e -> e.entityTags().contains("pehkui_cube")).get(0);
			cube.setItemSlot(net.minecraft.world.entity.EquipmentSlot.BODY, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE));
			final net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayers().get(0);
			// Stand the player against the cube's east face, walking into it.
			final double touching = cube.getBbWidth() / 2.0 + player.getBbWidth() / 2.0 - 0.05;
			player.teleportTo(cube.getX() + touching, cube.getY(), cube.getZ());
			try
			{
				final Field movement = net.minecraft.server.level.ServerPlayer.class.getDeclaredField("lastKnownClientMovement");
				movement.setAccessible(true);
				movement.set(player, new net.minecraft.world.phys.Vec3(-0.2, 0.0, 0.0));
			}
			catch (ReflectiveOperationException e)
			{
				throw new AssertionError("Could not set the player's movement", e);
			}
			cube.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			cube.playerTouch(player);
			return new double[] { cube.getBbWidth(), touching, cube.getDeltaMovement().x };
		});
		System.out.println("[pehkui-test] sulfur cube width " + push[0] + ", player center " + push[1] + " blocks away, push velocity x " + push[2]);
		check(push[1] > 1.3, "a player touching the side of a base scale 6 sulfur cube is more than 1.3 blocks from its center");
		check(push[2] < -0.001, "that player still pushes the cube away");
		
		sp.getServer().runCommand("tp @p 4.5 101 0.5 0 15");
		context.runOnClient(mc -> mc.gui.hud.toggle());
		context.waitTicks(20);
		context.takeScreenshot("pehkui-sulfur-cube-scale-6");
		context.runOnClient(mc -> mc.gui.hud.toggle());
		sp.getServer().runCommand("kill @e[type=sulfur_cube]");
	}
	
	private static Pig pig(MinecraftServer server)
	{
		final List<? extends Pig> pigs = server.overworld().getEntities(EntityTypeTest.forClass(Pig.class), e -> e.entityTags().contains("pehkui_test"));
		check(pigs.size() == 1, "exactly one test pig exists");
		return pigs.get(0);
	}
	
	private static float targetScale(TestSingleplayerContext sp, ScaleType type, boolean ofPig)
	{
		return sp.getServer().computeOnServer(server ->
		{
			final Entity e = ofPig ? pig(server) : server.getPlayerList().getPlayers().get(0);
			return type.getScaleData(e).getTargetScale();
		});
	}
	
	private static CommandDispatcher<?> dispatcher(CommandBox<?> box)
	{
		try
		{
			final Field field = CommandBox.class.getDeclaredField("dispatcher");
			field.setAccessible(true);
			return (CommandDispatcher<?>) field.get(box);
		}
		catch (ReflectiveOperationException e)
		{
			throw new AssertionError("Could not read the client command tree", e);
		}
	}
	
	private static int count(Path screenshot, IntPredicate predicate)
	{
		return count(screenshot, predicate, 0, 0);
	}
	
	/**
	 * Counts matches in the lower right area, where the first person hand is.
	 */
	private static int countInHandArea(Path screenshot, IntPredicate predicate)
	{
		return count(screenshot, predicate, 2, 2);
	}
	
	private static int count(Path screenshot, IntPredicate predicate, int skipXQuarters, int skipYQuarters)
	{
		try
		{
			final BufferedImage image = ImageIO.read(screenshot.toFile());
			int matches = 0;
			for (int y = image.getHeight() * skipYQuarters / 4; y < image.getHeight(); y++)
			{
				for (int x = image.getWidth() * skipXQuarters / 4; x < image.getWidth(); x++)
				{
					if (predicate.test(image.getRGB(x, y)))
					{
						matches++;
					}
				}
			}
			return matches;
		}
		catch (IOException e)
		{
			throw new AssertionError("Could not read " + screenshot, e);
		}
	}
	
	/**
	 * Joins a separately started dedicated server (./gradlew runServer) whose JVM has no client classes.
	 * The server must list Player0 in ops.json.
	 */
	private static void checkExternalServer(ClientGameTestContext context, String address)
	{
		System.out.println("[pehkui-test] joining external server " + address);
		context.runOnClient(mc -> net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(), mc,
			net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
			new net.minecraft.client.multiplayer.ServerData("Pehkui test server", address, net.minecraft.client.multiplayer.ServerData.Type.OTHER), false, null));
		context.waitFor(mc -> mc.level != null && mc.player != null, 1200);
		context.waitTicks(20);
		float width = context.computeOnClient(mc -> mc.player.getBbWidth());
		context.runOnClient(mc -> mc.player.connection.sendCommand("scale set pehkui:base 2 @s"));
		context.waitFor(mc -> Math.abs(ScaleTypes.BASE.getScaleData(mc.player).getScale() - 2.0F) < 0.001F, 200);
		check(true, "the external server synced a base scale of 2 to the client");
		float scaledWidth = context.computeOnClient(mc -> mc.player.getBbWidth());
		System.out.println("[pehkui-test] external server player width " + width + " -> " + scaledWidth);
		check(Math.abs(scaledWidth - width * 2.0F) < 0.01F, "the client player's hitbox doubled on the external server");
		context.runOnClient(mc -> mc.player.connection.sendCommand("summon pig ~2 ~ ~ {Tags:[\"pehkui_ext\"]}"));
		context.runOnClient(mc -> mc.player.connection.sendCommand("scale set pehkui:height 3 @e[tag=pehkui_ext,limit=1]"));
		context.waitFor(mc -> mc.level.getEntitiesOfClass(net.minecraft.world.entity.animal.pig.Pig.class, mc.player.getBoundingBox().inflate(8))
			.stream().anyMatch(p -> Math.abs(ScaleTypes.HEIGHT.getScaleData(p).getScale() - 3.0F) < 0.001F), 200);
		check(true, "the external server synced a height scale of 3 on a pig");
		context.runOnClient(mc -> mc.player.connection.sendCommand("kill @e[tag=pehkui_ext]"));
		context.runOnClient(mc -> mc.player.connection.sendCommand("scale reset @s"));
		context.waitFor(mc -> Math.abs(ScaleTypes.BASE.getScaleData(mc.player).getScale() - 1.0F) < 0.001F, 200);
		check(true, "resetting the scale on the external server reaches the client");
		context.runOnClient(mc -> mc.disconnectFromWorld(net.minecraft.network.chat.Component.literal("Leaving the test server")));
		context.waitFor(mc -> mc.level == null, 600);
		context.setScreen(net.minecraft.client.gui.screens.TitleScreen::new);
	}

	private static void check(boolean condition, String what)
	{
		if (!condition)
		{
			throw new AssertionError("Failed: " + what);
		}
		System.out.println("[pehkui-test] ok: " + what);
	}
	
	private static int r(int rgb)
	{
		return (rgb >> 16) & 0xFF;
	}
	
	private static int g(int rgb)
	{
		return (rgb >> 8) & 0xFF;
	}
	
	private static int b(int rgb)
	{
		return rgb & 0xFF;
	}
}
