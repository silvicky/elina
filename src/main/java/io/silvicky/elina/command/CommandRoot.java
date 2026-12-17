package io.silvicky.elina.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static io.silvicky.elina.command.FakeWhiteList.fwlArgumentBuilder;
import static io.silvicky.elina.command.Farm.farmArgumentBuilder;
import static io.silvicky.elina.command.FlyBreak.flyBreakArgumentBuilder;
import static io.silvicky.elina.command.Locate.locateArgumentBuilder;
import static io.silvicky.elina.command.Map.mapArgumentBuilder;
import static io.silvicky.elina.command.Subway.subwayArgumentBuilder;
import static net.minecraft.commands.Commands.literal;

public class CommandRoot
{
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> root = literal("elina")
                .requires(new PermissionProviderCheck<>(PermissionCheck.AlwaysPass.INSTANCE))
                .executes(context->help(context.getSource()))
                .then(locateArgumentBuilder)
                .then(mapArgumentBuilder)
                .then(subwayArgumentBuilder)
                .then(farmArgumentBuilder)
                .then(fwlArgumentBuilder)
                .then(flyBreakArgumentBuilder);
        for (LiteralArgumentBuilder<CommandSourceStack> builder : TabTps.argumentBuilders())
        {
            root.then(builder);
        }
        dispatcher.register(root);
    }
    private static int help(CommandSourceStack source)
    {
        source.sendSuccess(()-> Component.literal("Usage: /elina <command> ..."),false);
        return Command.SINGLE_SUCCESS;
    }
}
