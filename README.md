## 简体中文

**简体中文** · [English](#english)

# Advanced Solar Panels — 1.20.1 移植版

本项目将 IndustrialCraft 2（工业时代 2，简称 IC2）的经典附属模组 **Advanced Solar Panels（高级太阳能板）** 移植到 **Minecraft 1.20.1 / Forge**，基于 **IC2: Refactored** 分支运行。

- [原版模组（截至 1.12.2）](https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels)，作者及维护者为 Icedfire、SeNtiMeL 和 Chocohead。
- [IC2: Refactored](https://github.com/craftorio/ic2) 是面向 Minecraft 1.20.1 及更高版本的 IC2 分支，也是本移植版的前置模组。

模组新增了多个等级的太阳能发电设备，以及配套的机器和材料。

## 模组内容

### 太阳能板

太阳能板上方必须无遮挡，能直接看到天空才能发电。夜间、下雨或雷暴时，发电量降至表中的夜间数值。在 JEI 中将鼠标悬停在物品上，即可查看最大输出和储电容量。

| 太阳能板 | 白天发电量 | 夜间或雨天发电量 | 储电容量 | 最大输出 | 电压等级 |
|---|---:|---:|---:|---:|---:|
| 高级太阳能板（Advanced Solar Panel） | 8 EU/t | 1 EU/t | 32,000 EU | 32 EU/t | 1 |
| 混合太阳能板（Hybrid Solar Panel） | 64 EU/t | 8 EU/t | 100,000 EU | 128 EU/t | 2 |
| 终极混合太阳能板（Ultimate Hybrid Solar Panel） | 512 EU/t | 64 EU/t | 1,000,000 EU | 512 EU/t | 3 |
| 量子太阳能板（Quantum Solar Panel） | 4096 EU/t | 2048 EU/t | 10,000,000 EU | 8192 EU/t | 5 |

### 太阳能头盔

戴上头盔并站在露天处，头盔就会发电，为物品栏里的电力物品充电。每种头盔的发电量与同等级的太阳能板相同。

| 头盔 | 白天发电量 | 夜间或雨天发电量 | 电压等级 |
|---|---:|---:|---:|
| 高级太阳能头盔（Advanced Solar Helmet） | 8 EU/t | 1 EU/t | 1 |
| 混合太阳能头盔（Hybrid Solar Helmet） | 64 EU/t | 8 EU/t | 2 |
| 终极混合太阳能头盔（Ultimate Hybrid Solar Helmet） | 512 EU/t | 64 EU/t | 3 |

### 其他方块与物品

| 方块或物品 | 用途 |
|---|---|
| 分子重组仪（Molecular Transformer） | 消耗 EU，将一种物品转化为另一种物品。 |
| 量子发电机（Quantum Generator） | 由红石信号控制，无需燃料即可发电，输出为 512 EU/t，电压等级为 3。 |
| 合成材料与部件（Crafting components） | 包括阳光化合物（Sunnarium）、铱、辐照部件和核心等。 |

## 代码分支

| 分支 | 内容 |
|---|---|
| `forge/1.20.1` | **默认分支**，即当前正在维护的 1.20.1 移植版。 |
| `forge/1.12.2` | 原版模组经反编译和反混淆后的代码，保留供学习参考。 |

## 运行环境

| 依赖项 | 版本要求 |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.20 |
| IC2 | [IC2: Refactored](https://github.com/craftorio/ic2) `2.10.34-ex120` 或更高版本 |

## 构建模组

本模组在编译时会直接引用 IC2 的内部类，因此需要 IC2 的**开发版 JAR（dev jar）**。这个文件包含按官方名称映射（开发环境映射）编译的 IC2 类及相关资源。

本仓库未包含该文件。请先将 IC2: Refactored 的源码检出到与本仓库同级的 `ic2` 目录，然后从本仓库根目录开始执行以下命令。

```sh
# 1. 使用官方名称映射构建 IC2，生成 build/classes 和 build/resources
cd ../ic2
./gradlew build

# 2. 将编译好的类和资源打包为开发版 JAR，放入本项目的 libs/ 目录
jar cf ../advanced-solar-panels/libs/ic2-forge-2.10.34-ex120-dev.jar \
    -C build/classes/java/main . \
    -C build/resources/main .

# 3. 构建附属模组
cd ../advanced-solar-panels
./gradlew build
```

构建完成后，模组文件位于 `build/libs/advanced_solar_panels-4.3.0-1.20.1.jar`。

测试时，可以将该文件与 IC2 一起安装到 Minecraft 1.20.1 的 Forge 实例中，也可以将 IC2 加入模组类路径（classpath），然后运行 `./gradlew runClient`。

> **为什么需要开发版 JAR？直接对发行版 JAR 使用 `fg.deobf` 可行吗？**
>
> IC2 的发行版 JAR 经过重新混淆，其中重写的 Minecraft 方法使用 SRG 名称。`fg.deobf` 无法可靠地将这些重写方法的名称映射回开发环境所用的名称，可能导致编译失败。开发版中的类已经使用官方名称，可以直接通过 `files(...)` 引入。每次更新 IC2 后，都要重新打包并替换项目中的开发版 JAR。

## 移植实现

IC2: Refactored 移除了原版模组依赖的附属模组支持机制，包括 `TeBlock` 注册表、配置档案与纹理系统、`TeBlockFinalCallEvent` 事件，以及由配置文件驱动的配方加载器。

IC2 仍保留了核心处理逻辑，因此本移植版沿用了 IC2 的发电机和机器基类、动态界面系统（`DynamicContainer` 和 `guidef/*.xml`）及能量 API，并使用 Forge 的 `DeferredRegister` 重新实现注册流程。完整的移植决策以及简化或移除的功能详见 **PORTING.md**。

## 致谢与许可

Advanced Solar Panels 由 **Icedfire** 创建，后由 **SeNtiMeL** 和 **Chocohead** 维护。原版模组详见 [CurseForge 页面](https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels)。本移植版适配 [IC2: Refactored](https://github.com/craftorio/ic2)。

IndustrialCraft 2 和 Advanced Solar Panels 的相关权利归各自作者所有。本仓库为兼容性移植项目，受原作者各自的许可条款约束。

---

## English

[简体中文](#简体中文) · **English**

# Advanced Solar Panels — 1.20.1 port

A Minecraft **1.20.1 / Forge** port of the classic **Advanced Solar Panels** IndustrialCraft 2
addon, running against the modern **IC2: Refactored** fork.

- Original mod (… 1.12.2), by Icedfire / SeNtiMeL / Chocohead:
  <https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels>
- Target IC2 for 1.20.1+ (the fork this port depends on):
  <https://github.com/craftorio/ic2>

Advanced Solar Panels adds a tier ladder of solar generators plus the machinery and materials that
go with them.

## Content

### Solar panels

Generation requires a clear view of the sky. At night, or during rain/thunder, output drops to the
night value. Max output and storage are shown in JEI item tooltips.

| Panel | Day | Night/rain | Storage | Max output | Tier |
|---|---:|---:|---:|---:|---:|
| Advanced Solar Panel | 8 EU/t | 1 EU/t | 32,000 EU | 32 EU/t | 1 |
| Hybrid Solar Panel | 64 EU/t | 8 EU/t | 100,000 EU | 128 EU/t | 2 |
| Ultimate Hybrid Solar Panel | 512 EU/t | 64 EU/t | 1,000,000 EU | 512 EU/t | 3 |
| Quantum Solar Panel | 4096 EU/t | 2048 EU/t | 10,000,000 EU | 8192 EU/t | 5 |

### Solar helmets

While worn under the open sky, helmets generate the same EU/t as their matching panel tier and
charge electric items in your inventory.

| Helmet | Day | Night/rain | Tier |
|---|---:|---:|---:|
| Advanced Solar Helmet | 8 EU/t | 1 EU/t | 1 |
| Hybrid Solar Helmet | 64 EU/t | 8 EU/t | 2 |
| Ultimate Hybrid Solar Helmet | 512 EU/t | 64 EU/t | 3 |

### Other blocks

| Block / item | Notes |
|---|---|
| Molecular Transformer | pours EU into an item to transmute it into another |
| Quantum Generator | redstone-gated high-tier free generator (512 EU/t, tier 3) |
| Crafting components | sunnarium, iridium, irradiant parts, cores, … |

## Branches

| Branch | Contents |
|---|---|
| `forge/1.20.1` | **default** — the live 1.20.1 port (this) |
| `forge/1.12.2` | the original mod, decompiled & deobfuscated, kept as a study reference |

## Requirements

| | |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.20 |
| IC2 | [IC2: Refactored](https://github.com/craftorio/ic2) `2.10.34-ex120` or newer |

## Building

This mod compiles against IC2's internal classes, so it needs a **dev jar** of IC2 — a jar of
IC2's compiled, official-named (dev-mappings) classes and resources. It is **not** committed
here; build it from a checkout of the IC2 fork next to this repo:

```sh
# 1. Build IC2 (produces build/classes + build/resources under official mappings)
cd ../ic2
./gradlew build

# 2. Assemble the dev jar and drop it into this project's libs/
jar cf ../advanced-solar-panels/libs/ic2-forge-2.10.34-ex120-dev.jar \
    -C build/classes/java/main . \
    -C build/resources/main .

# 3. Build the addon
cd ../advanced-solar-panels
./gradlew build
```

Output: `build/libs/advanced_solar_panels-4.3.0-1.20.1.jar`. To test, install it into a 1.20.1 Forge
profile alongside IC2, or run `./gradlew runClient` with IC2 on the mod classpath.

> **Why a dev jar and not `fg.deobf` on the release jar?** IC2's release jar is reobfuscated,
> so its overrides of Minecraft methods are stored under SRG names, and `fg.deobf` does not
> reliably remap those inherited-override names — compilation breaks. The dev classes are already
> official-named, so they are consumed with a plain `files(...)` dependency. Re-vendor the jar
> whenever IC2 changes.

## How the port works

IC2: Refactored removed the addon platform the original hooked into (the `TeBlock` registry, the
profile/texture system, `TeBlockFinalCallEvent` and the config-driven recipe loader). The processing
core survives, so this port reuses IC2's generator/machine bases, the dynamic GUI system
(`DynamicContainer` + `guidef/*.xml`) and the energy API, and reimplements registration with a Forge
`DeferredRegister`. See **PORTING.md** for the full list of decisions and the features that were
simplified or dropped.

## Credits & licensing

Advanced Solar Panels was created by **Icedfire** and maintained by **SeNtiMeL** and **Chocohead**;
see the [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/advanced-solar-panels) for the
original. This port targets [IC2: Refactored](https://github.com/craftorio/ic2).
IndustrialCraft 2 and Advanced Solar Panels are the property of their respective authors; this
repository is a compatibility port and is bound by their licensing terms.
