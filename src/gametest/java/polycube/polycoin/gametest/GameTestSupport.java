package polycube.polycoin.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseContext;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicReference;

public final class GameTestSupport {
    private GameTestSupport() {}

    @SuppressWarnings("removal")
    public static ServerPlayer player(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.setPos(helper.absoluteVec(new Vec3(1.5D, 2.0D, 1.5D)));
        return player;
    }

    public static int execute(GameTestHelper helper, ServerPlayer player, String command)
            throws CommandSyntaxException {
        return execute(helper, player.createCommandSourceStack(), command);
    }

    public static int executeAsAdmin(GameTestHelper helper, ServerPlayer player, String command)
            throws CommandSyntaxException {
        return execute(helper, player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS), command);
    }

    private static int execute(GameTestHelper helper, CommandSourceStack source, String command)
            throws CommandSyntaxException {
        var parsed = helper.getLevel().getServer().getCommands().parseBox().parse(command, ParseContext.of(source));
        parsed.unpack();
        var result = new AtomicReference<Integer>();
        Commands.performCommand(source.withCallback((_, value) -> result.set(value)), parsed, command);
        if (result.get() == null) throw new AssertionError("No command result: " + command);
        return result.get();
    }
}
