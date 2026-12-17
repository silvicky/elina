# Elina

[中文](README_CN.md)

## Overview

A collection of some Minecraft utilities, with minimal change to vanilla gameplay, as usual.

Still, this is designed mainly for [my server, MCUCST](https://x.com/mcucst), and suggestions are welcomed.

**WARNING**: This mod is still incomplete and no future compatibility is guaranteed!

## Components

### *locate*

A modification of vanilla *locate structure* command, allowing you to specify center, and mark visited structures, which is very useful on multiplayer servers.

### *map*

A wrapper of BlueMap API, and in the future many functions would be added.

Without BlueMap it simply does nothing, but stored data is preserved.

In the future more WebMap variants might be added.

### *subway*

This is the subway system of the *map* part, and you can draw custom lines and stations.

### *farm*

A tool for quick item farming lookup, which supports not only directly generated item, but also crafted ones.

When all the source materials are available, an approximate "crafting pathway" can be calculated.

This is really my favorite part of this mod, as it makes getting started in a new server or world very simple.

### *flybreak*

A server-side replacement for FlyBreak: removes the mining speed penalty while airborne, so blocks can be broken at normal speed.

Toggle it with `/elina flybreak on` / `off` (bare `/elina flybreak` shows the current state). Enabled by default and stored with the world data.

### *tabtps*

A bundled copy of [TabTPS](https://github.com/jpenilla/TabTPS) by Jason Penilla (jmp), licensed under the MIT License (see `src/main/java/xyz/jpenilla/tabtps/LICENSE.txt`), with its Cloud command dependency replaced by a small Brigadier command layer.

Shows server TPS/MSPT, memory and player pings, and provides tab list, action bar and boss bar performance displays configured in `config/TabTPS`.

Commands are under `/elina`: `tabtps about`, `tabtps reload`, `tabtps toggle tab|actionbar|bossbar`, `ping [target] [page]`, `pingall [page]`, `tickinfo` (aliases `mspt`, `tps`) and `memory` (aliases `mem`, `ram`). Permissions use the original `tabtps.*` permission nodes (e.g. `tabtps.tps`, `tabtps.ping`, `tabtps.ping.others`, `tabtps.reload`).

## About the name

"Elina" could be a single name or concatenation of something, or nothing.

No official meaning or pronunciation would be specified here.