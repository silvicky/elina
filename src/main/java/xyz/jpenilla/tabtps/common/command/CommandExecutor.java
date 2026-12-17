/*
 * This file is part of TabTPS, licensed under the MIT License.
 *
 * Copyright (c) 2020-2024 Jason Penilla
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package xyz.jpenilla.tabtps.common.command;

import com.mojang.brigadier.Command;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.util.ComponentMessageThrowable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.jpenilla.tabtps.common.Messages;
import xyz.jpenilla.tabtps.common.command.exception.CommandCompletedException;
import xyz.jpenilla.tabtps.common.util.Components;
import xyz.jpenilla.tabtps.common.util.Constants;

import static net.kyori.adventure.text.Component.newline;
import static net.kyori.adventure.text.Component.space;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.event.ClickEvent.copyToClipboard;
import static net.kyori.adventure.text.format.NamedTextColor.GRAY;
import static net.kyori.adventure.text.format.NamedTextColor.RED;
import static net.kyori.adventure.text.format.TextDecoration.ITALIC;

@NullMarked
public final class CommandExecutor {
  private static final Logger LOGGER = LoggerFactory.getLogger("TabTPS");

  private CommandExecutor() {
  }

  public static int execute(final CommandNode node, final CommandInvocation ctx) {
    return execute(node, node.permission, node.permissionTest, node.senderType, ctx);
  }

  public static int execute(
    final CommandNode node,
    final @Nullable String permission,
    final @Nullable Predicate<Commander> permissionTest,
    final @Nullable Class<?> senderType,
    final CommandInvocation ctx
  ) {
    final Commander sender = ctx.sender;
    if (senderType != null && !senderType.isInstance(sender)) {
      decorateAndSend(sender, Messages.COMMAND_EXCEPTION_INVALID_SENDER_TYPE.styled(RED, text("User")));
      return 0;
    }
    if ((permission != null && !sender.hasPermission(permission))
      || (permissionTest != null && !permissionTest.test(sender))) {
      decorateAndSend(sender, Messages.COMMAND_EXCEPTION_NO_PERMISSION.styled(RED));
      return 0;
    }
    if (node.handler == null) {
      return 0;
    }
    try {
      node.handler.handle(ctx);
    } catch (final CommandCompletedException ex) {
      final Component message = ex.componentMessage();
      if (message != null) {
        sender.sendMessage(message);
      }
      return 0;
    } catch (final Throwable cause) {
      LOGGER.warn("An unexpected error occurred during command execution", cause);

      final StringWriter writer = new StringWriter();
      cause.printStackTrace(new PrintWriter(writer));
      final String stackTrace = writer.toString().replaceAll("\t", "    ");
      final TextComponent.Builder hoverText = text();
      final Component throwableMessage = ComponentMessageThrowable.getOrConvertMessage(cause);
      if (throwableMessage != null) {
        hoverText.append(throwableMessage)
          .append(newline())
          .append(newline());
      }
      hoverText.append(text(stackTrace))
        .append(newline())
        .append(text("    "))
        .append(Messages.MISC_TEXT_CLICK_TO_COPY.styled(GRAY, ITALIC));
      final TextComponent.Builder message = text();
      message.append(Messages.COMMAND_EXCEPTION_COMMAND_EXECUTION.styled(RED));
      if (sender.hasPermission(Constants.PERMISSION_COMMAND_ERROR_HOVER_STACKTRACE)) {
        message.hoverEvent(hoverText.build());
        message.clickEvent(copyToClipboard(stackTrace));
      }
      decorateAndSend(sender, message);
      return 0;
    }
    return Command.SINGLE_SUCCESS;
  }

  private static void decorateAndSend(final Commander commander, final ComponentLike componentLike) {
    commander.sendMessage(Components.ofChildren(Constants.PREFIX, space(), componentLike));
  }
}
