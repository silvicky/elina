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

import java.util.List;
import java.util.function.Predicate;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CommandNodeBuilder {
  private final CommandNode node;

  private CommandNodeBuilder(final CommandNode node) {
    this.node = node;
  }

  public static CommandNodeBuilder literal(final String name, final String... aliases) {
    return new CommandNodeBuilder(new CommandNode(NodeKind.LITERAL, name, List.of(aliases), null));
  }

  public static CommandNodeBuilder argument(final String name, final ArgumentKind kind) {
    return new CommandNodeBuilder(new CommandNode(NodeKind.ARGUMENT, name, List.of(), kind));
  }

  public static CommandNodeBuilder argument(
    final String name,
    final ArgumentKind kind,
    final int min,
    final int max
  ) {
    final CommandNode node = new CommandNode(NodeKind.ARGUMENT, name, List.of(), kind);
    node.min = min;
    node.max = max;
    return new CommandNodeBuilder(node);
  }

  public CommandNodeBuilder child(final CommandNodeBuilder child) {
    this.node.children.add(child.build());
    return this;
  }

  public CommandNodeBuilder permission(final String permission) {
    this.node.permission = permission;
    return this;
  }

  public CommandNodeBuilder permissionTest(final Predicate<Commander> permissionTest) {
    this.node.permissionTest = permissionTest;
    return this;
  }

  public CommandNodeBuilder senderType(final Class<?> senderType) {
    this.node.senderType = senderType;
    return this;
  }

  public CommandNodeBuilder executes(final CommandHandler handler) {
    this.node.handler = handler;
    return this;
  }

  public CommandNodeBuilder defaultValue(final Object defaultValue) {
    this.node.defaultValue = defaultValue;
    return this;
  }

  public CommandNodeBuilder optional() {
    this.node.optional = true;
    return this;
  }

  public CommandNode build() {
    return this.node;
  }
}
