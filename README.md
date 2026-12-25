# Random Events · 我的世界随机事件 Mod

一个为 **Minecraft Java 版 1.20.1（Fabric）** 制作的轻量级随机事件 Mod。

每隔一段时间（默认 5 分钟），Mod 会在一名随机在线玩家附近触发一个随机事件，并在聊天栏全服广播事件名称与描述。内置 **12 种** 趣味与战斗事件，支持 JSON 配置、单事件开关与权重调整，并提供完整的 `/randomevents` 管理指令。

## 环境要求

| 项目 | 要求 |
|---|---|
| 游戏版本 | Minecraft Java 版 `1.20.1` |
| 模组加载器 | Fabric Loader `>= 0.15.0`（构建使用 `0.15.11`） |
| 前置模组 | Fabric API（`0.92.2+1.20.1` 或兼容版本） |
| Java 版本 | 运行需 Java 17+；源码构建需 JDK 17+ |

> 所有事件均基于原版方块、实体、物品、粒子与药水效果实现。**多人服务器只需服务端安装即可生效**，客户端无需强制安装；单人游玩直接装入客户端 `mods` 文件夹即可。

## 下载与安装

1. 前往 [Releases](https://github.com/clovergeic/random-events-mod/releases/tag/v1.0.0) 下载编译好的文件 `random-events-1.0.0-fabric-1.20.1.jar`。
2. 确保已安装 **1.20.1 Fabric Loader** 与 **Fabric API**。
3. 将 jar 放入 `.minecraft/mods/`（单人游戏）或服务器的 `mods/` 目录。
4. 启动游戏即可，无需额外配置。首次运行后会自动生成配置文件 `config/randomevents.json`。

## 内置事件一览

| 事件 ID | 名称 | 效果说明 | 默认权重 |
|---|---|---|---|
| `treasure_drop` | 宝藏空投 | 附近生成 1～2 个宝箱，含钻石、绿宝石、末影珍珠、金苹果等物资 | 10 |
| `diamond_rain` | 天降横财 | 32 个铁锭、金锭、钻石、绿宝石、青金石等从空中掉落 | 8 |
| `slime_rain` | 史莱姆雨 | 周围刷出 12 只 1～2 号尺寸的史莱姆 | 10 |
| `chicken_storm` | 鸡群风暴 | 24 只鸡从空中落下 | 10 |
| `gravity_party` | 失重派对 | 附近玩家获得跳跃提升 IV、缓降、速度 II 并被向上弹起 | 8 |
| `zombie_siege` | 尸潮来袭 | 8 只僵尸（含小僵尸与持武器个体）+ 3 只持弓骷髅围攻 | 9 |
| `lucky_blessing` | 幸运祝福 | 附近玩家获得生命恢复 II、伤害吸收 II、幸运 II、饱和并获赠金苹果 | 9 |
| `animal_carnival` | 动物狂欢 | 生成羊、牛、猪、兔、猫、马、狐狸、熊猫等共 18 只友好动物 | 8 |
| `speed_festival` | 疾风狂奔 | 附近玩家获得 45 秒速度 III 与急迫 II | 8 |
| `thunder_spectacle` | 雷霆万钧 | 开启雷雨天气，四周落下 14 道**无火焰破坏的视觉闪电**，附赠夜视；4 分钟后自动恢复晴天 | 7 |
| `xp_fountain` | 经验喷泉 | 附近玩家直接获得 80～160 点经验，并喷出 36 个经验球 | 9 |
| `pillager_raid` | 掠夺者来袭 | 生成 5 名装备弩箭的掠夺者小队 | 6 |

## 指令说明

以下指令需要 **OP 权限等级 2**（单人游戏开启作弊即可使用）：

| 指令 | 功能 |
|---|---|
| `/randomevents list` | 列出所有已注册事件的 ID、中文名、开关状态与权重 |
| `/randomevents trigger` | 立即按权重随机抽取并触发一次事件 |
| `/randomevents trigger <事件ID>` | 立即触发指定 ID 的事件（支持 Tab 补全，如 `/randomevents trigger diamond_rain`） |
| `/randomevents random` | 立即随机触发一次已开启的事件 |
| `/randomevents toggle` | 开启/关闭定时随机事件，并立即写入配置文件 |
| `/randomevents interval <秒数>` | 修改定时触发间隔（范围 10～86400 秒），并立即保存 |
| `/randomevents reload` | 不重启游戏，重新加载 `config/randomevents.json` |

## 配置文件

路径：游戏目录或服务器根目录下的 `config/randomevents.json`（首次启动自动生成，修改后可执行 `/randomevents reload` 生效）。

```json
{
  "enabled": true,
  "intervalSeconds": 300,
  "radius": 16,
  "broadcastToAllPlayers": true,
  "events": {
    "treasure_drop": { "enabled": true, "weight": 10 },
    "diamond_rain": { "enabled": true, "weight": 8 },
    "pillager_raid": { "enabled": true, "weight": 6 }
  }
}
```

字段说明：

- `enabled`：是否启用定时自动触发（不影响 `/randomevents` 手动触发）。
- `intervalSeconds`：两次自动事件之间的间隔秒数，最小为 10。仅在有玩家在线时计时。
- `radius`：事件生成位置与效果的目标半径（格），范围 3～128。
- `broadcastToAllPlayers`：为 `true` 时事件提示广播给全服玩家；为 `false` 时只发给目标玩家。
- `events`：各事件的独立配置（配置中未列出的内置事件会在下次读取时自动补齐）：
  - `enabled`：是否允许被随机池抽取。
  - `weight`：相对抽取权重，数值越大越容易抽中；设为 `0` 也会停用该事件。

## 从源码构建

1. 安装 **JDK 17 或更高版本**。
2. 克隆本仓库或下载源码压缩包并解压。
3. 在项目根目录执行：

   ```bash
   # Linux / macOS
   ./gradlew build

   # Windows
   gradlew.bat build
   ```

4. 编译产物位于 `build/libs/random-events-1.0.0.jar`。

## 工程目录与二次开发

```text
src/main/java/com/example/randomevents/
├── RandomEventsMod.java         # Mod 入口：加载配置、注册 Tick 事件与指令
├── RandomEvent.java             # 单个随机事件的数据结构（ID、名称、描述、权重、效果）
├── EventManager.java            # 事件注册、按权重随机抽取与执行广播
├── RandomEventScheduler.java    # 服务端 Tick 计时、随机选玩家触发、天气定时恢复
├── BuiltinEvents.java           # 内置 12 种事件的具体效果实现
├── RandomEventCommand.java      # /randomevents 指令树（Brigadier）
└── ModConfig.java               # JSON 配置的读写与默认值合并
```

想添加自己的随机事件，只需在 `BuiltinEvents.java` 的 `registerAll()` 中新增一个 `RandomEvent` 并编写效果方法即可，配置项会自动写入 `randomevents.json`，无需手动修改管理代码。

## 许可证

MIT License
