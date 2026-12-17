# Elina

[English](README.md)

## 简介

Minecraft 工具集，仍然基本不影响原版游戏内容。

[MCUCST](https://x.com/mcucst)自用，欢迎改进。

**警告**：早期功能尚不完整，不保证后续兼容性

## 组件

### *locate*

定位结构，但允许标记去过的结构

### *map*

包装的BlueMap API，若无BlueMap则什么都不做。

### *subway*

地铁绘制，标记线路和站点，然后自动在地图上连线！

### *farm*

快速查询物品刷新地点。

如果可能，可以使用findadv自动生成一条合成路径，需要先build。

核心科技（

### *flybreak*

FlyBreak 的服务端替代实现：移除飞行时的挖掘速度惩罚，以正常速度破坏方块。

使用 `/elina flybreak on` / `off` 切换（仅输入 `/elina flybreak` 显示当前状态）。默认开启，并保存在世界数据中。

### *tabtps*

内置的 [TabTPS](https://github.com/jpenilla/TabTPS) 副本，作者 Jason Penilla (jmp)，以 MIT 许可证授权（见 `src/main/java/xyz/jpenilla/tabtps/LICENSE.txt`）；其中的 Cloud 命令依赖已替换为一个小型 Brigadier 命令层。

显示服务器 TPS/MSPT、内存和玩家延迟，并提供标签栏、动作栏和 Boss 栏性能显示，配置位于 `config/TabTPS`。

命令位于 `/elina` 下：`tabtps about`、`tabtps reload`、`tabtps toggle tab|actionbar|bossbar`、`ping [target] [page]`、`pingall [page]`、`tickinfo`（别名 `mspt`、`tps`）和 `memory`（别名 `mem`、`ram`）。权限沿用原有的 `tabtps.*` 权限节点（如 `tabtps.tps`、`tabtps.ping`、`tabtps.ping.others`、`tabtps.reload`）。

## 关于名字

Elina可能是一个单独的名字，一些名字的拼接，或者什么都不是。

我不会指定一个“官方的”意义或者发音。