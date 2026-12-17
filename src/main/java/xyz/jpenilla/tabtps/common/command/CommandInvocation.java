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

import java.util.Collections;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class CommandInvocation {
  public final Commander sender;
  public final Map<String, Object> args;
  public final String rawInput;
  private final Map<String, String> rawArguments;

  public CommandInvocation(
    final Commander sender,
    final Map<String, Object> args,
    final String rawInput,
    final Map<String, String> rawArguments
  ) {
    this.sender = sender;
    this.args = Collections.unmodifiableMap(args);
    this.rawInput = rawInput;
    this.rawArguments = Collections.unmodifiableMap(rawArguments);
  }

  public @Nullable String rawArgument(final String name) {
    return this.rawArguments.get(name);
  }

  @SuppressWarnings("unchecked")
  public <T> T arg(final String name) {
    final Object value = this.args.get(name);
    if (value == null) {
      throw new IllegalArgumentException("Missing command argument: " + name);
    }
    return (T) value;
  }

  @SuppressWarnings("unchecked")
  public <T> T argOrDefault(final String name, final T fallback) {
    final Object value = this.args.get(name);
    return value == null ? fallback : (T) value;
  }
}
