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

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.tabtps.common.TabTPS;

@NullMarked
public final class Commands {
  private final TabTPS tabTPS;
  private final List<CommandNode> roots = new ArrayList<>();

  public Commands(final TabTPS tabTPS) {
    this.tabTPS = tabTPS;
  }

  public TabTPS tabTPS() {
    return this.tabTPS;
  }

  public void register(final CommandNode root) {
    for (final CommandNode existing : this.roots) {
      if (existing.name.equals(root.name)) {
        existing.children.addAll(root.children);
        if (existing.handler == null) {
          existing.handler = root.handler;
          existing.permission = root.permission;
          existing.permissionTest = root.permissionTest;
          existing.senderType = root.senderType;
        }
        return;
      }
    }
    this.roots.add(root);
  }

  public List<CommandNode> roots() {
    return List.copyOf(this.roots);
  }
}
