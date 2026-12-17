package io.silvicky.elina.tabtps;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import xyz.jpenilla.tabtps.common.User;
import xyz.jpenilla.tabtps.common.command.ArgumentKind;
import xyz.jpenilla.tabtps.common.command.CommandExecutor;
import xyz.jpenilla.tabtps.common.command.CommandInvocation;
import xyz.jpenilla.tabtps.common.command.CommandNode;
import xyz.jpenilla.tabtps.common.command.Commander;
import xyz.jpenilla.tabtps.common.command.DelegateUser;
import xyz.jpenilla.tabtps.common.command.NodeKind;

/**
 * Turns the platform-neutral TabTPS command tree into Brigadier nodes using
 * 26.4 vanilla argument types. No permission predicates are attached to the
 * Brigadier tree; CommandExecutor enforces them at execution time.
 */
public final class FabricCommandAdapter
{
    private FabricCommandAdapter()
    {
    }

    public static List<LiteralArgumentBuilder<CommandSourceStack>> buildRoots(
            List<CommandNode> roots,
            Function<ServerPlayer, User<?>> userOf)
    {
        List<LiteralArgumentBuilder<CommandSourceStack>> out = new ArrayList<>();
        for (CommandNode root : roots)
        {
            out.add(buildLiteral(root.name, root, Checks.NONE, List.of(), userOf));
            for (String alias : root.aliases)
            {
                out.add(buildLiteral(alias, root, Checks.NONE, List.of(), userOf));
            }
        }
        return out;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildLiteral(
            String name,
            CommandNode node,
            Checks inherited,
            List<CommandNode> argumentPath,
            Function<ServerPlayer, User<?>> userOf)
    {
        Checks checks = Checks.resolve(node, inherited);
        LiteralArgumentBuilder<CommandSourceStack> builder = net.minecraft.commands.Commands.literal(name);
        if (node.handler != null)
        {
            builder.executes(ctx -> invoke(node, checks, ctx, argumentPath, userOf));
        }
        for (CommandNode child : node.children)
        {
            if (child.kind == NodeKind.LITERAL)
            {
                builder.then(buildLiteral(child.name, child, checks, argumentPath, userOf));
            }
            else
            {
                builder.then(buildArgument(child, checks, argumentPath, userOf));
            }
        }
        return builder;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, ?> buildArgument(
            CommandNode node,
            Checks inherited,
            List<CommandNode> argumentPath,
            Function<ServerPlayer, User<?>> userOf)
    {
        Checks checks = Checks.resolve(node, inherited);
        RequiredArgumentBuilder<CommandSourceStack, ?> builder;
        switch (node.argKind)
        {
            case INTEGER -> builder = net.minecraft.commands.Commands.argument(node.name, IntegerArgument.integer(node.min, node.max));
            case PLAYERS -> builder = net.minecraft.commands.Commands.argument(node.name, EntityArgument.players());
            case GREEDY_STRING -> builder = net.minecraft.commands.Commands.argument(node.name, StringArgument.greedyString());
            default -> throw new IllegalStateException("Unknown argument kind: " + node.argKind);
        }
        List<CommandNode> newPath = new ArrayList<>(argumentPath);
        newPath.add(node);
        if (node.handler != null)
        {
            builder.executes(ctx -> invoke(node, checks, ctx, newPath, userOf));
        }
        for (CommandNode child : node.children)
        {
            if (child.kind == NodeKind.LITERAL)
            {
                builder.then(buildLiteral(child.name, child, checks, newPath, userOf));
            }
            else
            {
                builder.then(buildArgument(child, checks, newPath, userOf));
            }
        }
        return builder;
    }

    private static int invoke(
            CommandNode node,
            Checks checks,
            CommandContext<CommandSourceStack> ctx,
            List<CommandNode> argumentPath,
            Function<ServerPlayer, User<?>> userOf) throws CommandSyntaxException
    {
        Commander sender = mapSender(ctx.getSource(), userOf);
        Map<String, Object> args = new HashMap<>();
        Map<String, String> rawArgs = new HashMap<>();
        for (CommandNode arg : argumentPath)
        {
            if (!hasArgument(ctx, arg.name))
            {
                continue;
            }
            switch (arg.argKind)
            {
                case INTEGER -> args.put(arg.name, IntegerArgument.getInteger(ctx, arg.name));
                case PLAYERS ->
                {
                    List<User<?>> users = new ArrayList<>();
                    for (ServerPlayer player : EntityArgument.getPlayers(ctx, arg.name))
                    {
                        users.add(userOf.apply(player));
                    }
                    args.put(arg.name, List.copyOf(users));
                }
                case GREEDY_STRING -> args.put(arg.name, StringArgument.getString(ctx, arg.name));
                default -> throw new IllegalStateException("Unknown argument kind: " + arg.argKind);
            }
            String raw = rawNodeText(ctx, arg.name);
            if (raw != null)
            {
                rawArgs.put(arg.name, raw);
            }
        }
        CommandInvocation invocation = new CommandInvocation(sender, args, ctx.getInput(), rawArgs);
        return CommandExecutor.execute(node, checks.permission, checks.permissionTest, checks.senderType, invocation);
    }

    private static boolean hasArgument(CommandContext<?> ctx, String name)
    {
        for (ParsedCommandNode<?> parsed : ctx.getNodes())
        {
            if (parsed.getNode().getName().equals(name))
            {
                return true;
            }
        }
        return false;
    }

    private static String rawNodeText(CommandContext<?> ctx, String name)
    {
        for (ParsedCommandNode<?> parsed : ctx.getNodes())
        {
            if (parsed.getNode().getName().equals(name))
            {
                return parsed.getRange().get(ctx.getInput());
            }
        }
        return null;
    }

    private static Commander mapSender(CommandSourceStack source, Function<ServerPlayer, User<?>> userOf)
    {
        Entity entity = source.getEntity();
        if (entity instanceof ServerPlayer player)
        {
            return new DelegateUser<>(userOf.apply(player), source);
        }
        return new ElinaConsoleCommander(source);
    }

    private record Checks(String permission, Predicate<Commander> permissionTest, Class<?> senderType)
    {
        static final Checks NONE = new Checks(null, null, null);

        static Checks resolve(CommandNode node, Checks inherited)
        {
            return new Checks(
                    node.permission != null ? node.permission : inherited.permission,
                    node.permissionTest != null ? node.permissionTest : inherited.permissionTest,
                    node.senderType != null ? node.senderType : inherited.senderType
            );
        }
    }
}
