# SoulRend 噬魂

Minecraft **1.8.9** · Forge 战斗成长模组

![贴图预览](docs/preview.png)

> **AI 声明**：本项目的玩法设计、代码、贴图、文档全部由 AI（DeepSeek Harness）决定并编写，人类只负责提出目标、提供运行环境和反馈测试结果。

SoulRend 是一个紧凑、自包含的 1.8.9 战斗模组：怪物会掉落灵魂碎片，用它把钻石剑锻造成**噬魂之刃**；击杀怪物会为刀刃积蓄灵魂，解锁更强的近战能力，并在潜行右键时释放范围技能**灵魂新星**。

- Mod ID：`soulrend`
- 版本：`1.0.0`
- 适用 Minecraft / Forge：`1.8.9` / `11.15.1.2318`
- 已打包文件：[`dist/SoulRend-1.0.0.jar`](dist/SoulRend-1.0.0.jar)

## 内容

### 物品与方块

| 名称 | 说明 |
| --- | --- |
| **灵魂碎片** Soul Shard | 敌对怪物死亡时基础 20% 概率掉落；每级抢夺额外 +4%（抢夺 III 为 32%）。用于合成、修复噬魂之刃和制作魂灯。 |
| **噬魂之刃** Soul Rend Blade | 钻石级基础属性（攻击伤害 8，耐久 1600）。击杀敌对怪物 +1 灵魂（默认上限 100），每点灵魂 +0.04 攻击伤害（满灵魂 +4）。 |
| **魂火弹** Soulfire Charge | 可投掷的小火球：命中造成 5 点火焰伤害并点燃目标 5 秒；最多堆叠 16，一次合成 2 个。 |
| **灵魂水晶块** Soul Crystal Block | 9 个灵魂碎片压缩成的装饰/存储方块，需要铁镐或更好的镐。 |
| **魂灯** Soul Lamp | 光照等级 15 的照明方块，镐即可采集。 |

### 噬魂之刃的成长

| 灵魂数 | 效果 |
| --- | --- |
| 0+ | 每点灵魂提供 **+0.04** 近战伤害 |
| 30+ | **噬魂**：近战命中恢复 1 点生命（半颗心） |
| 60+ | **焚魂**：近战命中点燃目标 3 秒 |
| 100 | 达到默认上限，刀刃获得附魔光效 |
| 10+ | **灵魂新星**：潜行 + 右键，消耗 10 灵魂，对 5 格内的敌对生物造成 6 点伤害、击退并产生粒子；冷却 100 tick（5 秒） |

- 普通右键仍保留原版剑的格挡动作。
- 灵魂数显示在物品提示中；客户端提示通过一个轻量网络包实时同步。
- 可在铁砧中用灵魂碎片修复。
- 所有数值都可以在 `config/soulrend.cfg` 中调整。

### 合成配方

```
灵魂碎片 x9  → 灵魂水晶块（3x3 全部放灵魂碎片）
灵魂水晶块  → 灵魂碎片 x9（无序）

噬魂之刃    ← 钻石剑（任意耐久/附魔）+ 灵魂碎片 x4（无序）
魂火弹 x2   ← 灵魂碎片 + 烈焰粉 + 火药（无序）

魂灯        ← 灵魂碎片
             灵魂碎片 萤石粉 灵魂碎片
             灵魂碎片
```

## 安装

1. 准备一个 **Minecraft 1.8.9 + Forge 11.15.1.2318** 的游戏实例（其他 1.8.9 Forge 版本通常也可用，未逐一测试）。
2. 确保启动器使用 **Java 8**。
3. 将 [`dist/SoulRend-1.0.0.jar`](dist/SoulRend-1.0.0.jar) 放入该实例的 `mods` 文件夹。
   - 使用 PCL2 / HMCL 等带版本隔离的启动器时，`mods` 可能在 `.minecraft/versions/<版本名>/mods` 或启动器指定的隔离目录中；请只放这一个 mod jar。
   - **不要**把 `SoulRend-1.0.0-sources.jar` 放进 `mods`，它只是源码包。
4. 启动游戏，在创造模式物品栏里可以找到名为 **噬魂** 的新标签页。

### 游戏内快速验证

```
/gamemode 1
/give @p soulrend:soul_blade
/give @p soulrend:soul_shard 16
```

然后：击杀几只怪物 → 查看刀刃提示里的灵魂数 → 潜行 + 右键释放灵魂新星；在合成台测试四个配方。

## 配置

首次运行后生成 `config/soulrend.cfg`。修改后需要重启游戏生效。

| 分类 | 键 | 默认值 | 说明 |
| --- | --- | --- | --- |
| blade | `soulCap` | 100 | 灵魂上限 |
| blade | `bonusDamagePerSoul` | 0.04 | 每点灵魂增加的近战伤害 |
| blade | `lifestealSoulThreshold` | 30 | 解锁噬魂（命中回血）所需灵魂 |
| blade | `lifestealHeal` | 1.0 | 每次触发噬魂恢复的生命值（2.0 = 一颗心） |
| blade | `igniteSoulThreshold` | 60 | 解锁焚魂（点燃）所需灵魂 |
| blade | `igniteSeconds` | 3 | 焚魂点燃目标的秒数 |
| blade | `soulsPerKill` | 1 | 每次击杀获得的灵魂数 |
| nova | `soulCost` | 10 | 灵魂新星消耗的灵魂数 |
| nova | `damage` | 6.0 | 灵魂新星对每个目标的伤害 |
| nova | `radius` | 5.0 | 灵魂新星半径（格） |
| nova | `cooldownTicks` | 100 | 灵魂新星冷却（tick，20 tick = 1 秒） |
| drops | `shardDropChance` | 0.2 | 灵魂碎片基础掉落概率 |
| drops | `shardLootingBonus` | 0.04 | 每级抢夺增加的掉落概率 |

## 构建与开发

项目使用与 Minecraft 1.8.9 匹配的旧版工具链：

- Gradle Wrapper 4.9
- ForgeGradle 2.1-SNAPSHOT
- MCP mappings `stable_20`
- JDK 8（Gradle 4.9 不支持 JDK 21）

常规构建（联网）：

```powershell
.\gradlew.bat build
.\gradlew.bat soulMathTest
```

依赖已缓存时可以离线构建（路径换成你自己的）：

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk8'
$env:GRADLE_USER_HOME = 'C:\path\to\gradle-home'
.\gradlew.bat clean build soulMathTest --offline --no-daemon
```

- 构建产物：`build/libs/SoulRend-1.0.0.jar`（已重混淆，可直接安装）。
- `dist/` 中保留了本次构建的成品 jar 和源码包。
- `soulMathTest` 是零外部依赖的纯逻辑测试（战利品概率、灵魂上限、伤害加成等 18 项检查）。
- 开发启动客户端：`.\gradlew.bat runClient`；开发启动专用服务器：`.\gradlew.bat runServer`（服务器需要 `run/eula.txt` 写 `eula=true`）。
- 贴图由 `tools/generate_textures.py` 生成（需要 Pillow）；生成结果已提交在资源目录中，正常构建不需要运行它。

### 目录结构

```
SoulRend/
├─ build.gradle                 Gradle / ForgeGradle 配置
├─ gradle/ Gradle wrapper 4.9
├─ dist/                        可直接安装的 jar
├─ docs/preview.png             贴图预览
├─ src/main/java/com/mcmod/soulrend/
│  ├─ SoulRendMod.java          模组入口、配置/网络/注册
│  ├─ ModItems / ModBlocks / SoulRecipes / SoulTabs
│  ├─ ModConfig / SoulData / SoulMath
│  ├─ item/                     噬魂之刃、灵魂碎片、魂火弹
│  ├─ block/                    灵魂水晶块、魂灯
│  ├─ event/                    击杀、掉落、伤害事件
│  ├─ network/                  灵魂数同步包
│  └─ proxy/                    客户端/服务端代理
├─ src/main/resources/mcmod.info
├─ src/main/resources/assets/soulrend/  模型、方块状态、贴图、中英文语言文件
├─ src/test/java/com/mcmod/soulrend/SoulMathTest.java
├─ tools/generate_textures.py
└─ README.md
```

## 已验证

- `gradlew clean build soulMathTest --offline` 构建成功，`SoulMathTest: 18 checks passed.`
- **开发客户端**：Forge 成功加载 SoulRend（4 个 mod）；物品/方块模型烘焙期间无 SoulRend 相关的缺失模型、缺失贴图或加载异常，资源重载完成。
- **开发专用服务器**：成功加载 SoulRend 并启动世界，日志出现 `Done (1.035s)! For help, type "help" or "?"`。
- 未做自动化的玩家操作/战斗测试；上面的“游戏内快速验证”给出了手动检查步骤。

## 已知限制

- 只面向 **1.8.9 Forge**，没有 Fabric/NeoForge 版本。
- 这是 1.8.9 旧环境：没有副手、攻击冷却等新版本机制。
- 魂火弹使用原版小火球实体，`mobGriefing=true` 时可以点燃地形；这是原版火球行为，不由本 mod 单独配置。
- 配置文件在启动时读取；修改后需重启游戏。

## 版权

本项目保留所有权利，详见 [LICENSE](LICENSE)。未经许可不得复制、修改或再分发；下载后在自己游戏里游玩不受限制。
