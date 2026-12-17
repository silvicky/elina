package io.silvicky.elina.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.silvicky.elina.flybreak.FlyBreakSync;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static io.silvicky.elina.StateSaver.getServerState;
import static net.minecraft.commands.Commands.literal;

public class FlyBreak
{
    public static LiteralArgumentBuilder<CommandSourceStack> flyBreakArgumentBuilder
            = literal("flybreak")
            .executes(ctx -> status(ctx.getSource()))
            .then(literal("on")
                    .executes(ctx -> set(ctx.getSource(), true)))
            .then(literal("off")
                    .executes(ctx -> set(ctx.getSource(), false)));

    private static boolean isEnabled(CommandSourceStack source)
    {
        return getServerState(source.getServer()).flyBreak;
    }

    private static int status(CommandSourceStack source)
    {
        source.sendSuccess(() -> Component.literal("Fast fly break is " + (isEnabled(source) ? "on." : "off.")), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandSourceStack source, boolean enabled)
    {
        getServerState(source.getServer()).flyBreak = enabled;
        FlyBreakSync.broadcast(source.getServer(), enabled);
        source.sendSuccess(() -> Component.literal("Fast fly break " + (enabled ? "enabled." : "disabled.")), false);
        return Command.SINGLE_SUCCESS;
    }
}
