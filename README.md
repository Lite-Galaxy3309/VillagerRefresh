# VillagerRefresh（村民刷新器）

适用于 **Paper 1.20.1** 的小插件：添加一个可合成的“村民刷新器”，手持右键一个
**有职业、但从未交易过**的村民，就会重新生成他的交易——效果与挖掉并重新放置
他的职业方块完全一致，但不会让村民失业，也不会移动他的工作站点。

## 合成

在工作台中：

```
职业方块  职业方块  职业方块
职业方块    木棍    职业方块
职业方块  职业方块  职业方块
```

八格外圈全部放**职业方块**即可，任意组合、允许重复。可用的职业方块：

| 职业 | 方块 |
| --- | --- |
| 盔甲匠 | 高炉 |
| 屠夫 | 烟熏炉 |
| 制图师 | 制图台 |
| 牧师 | 酿造台 |
| 农民 | 堆肥桶 |
| 渔夫 | 木桶 |
| 制箭师 | 制箭台 |
| 皮匠 | 炼药锅 |
| 图书管理员 | 讲台 |
| 石匠 | 切石机 |
| 牧羊人 | 织布机 |
| 工具匠 | 锻造台 |
| 武器匠 | 砂轮 |

合成结果：1 个村民刷新器（木棍，带附魔光效），配方会自动解锁进玩家配方书。

## 使用

手持刷新器，右键村民：

- 村民**有职业**且**没被交易过** → 交易被重新随机生成；默认会直接打开交易界面，
  可以立刻看到新交易。
- 村民**已经交易过** → 提示无法刷新，交易保持不变（与原版一致：交易过的村民
  挖掉职业方块也不会重置交易）。
- 村民**没有职业**（或傻子） → 提示无法刷新。

刷新成功会有音效与绿色粒子。物品默认不消耗，可在 `config.yml` 里改成消耗。

## 命令与权限

| 命令 | 说明 | 权限（默认） |
| --- | --- | --- |
| `/villagerrefresh give [玩家] [数量]` | 获得刷新器，数量 1-64 | `villagerrefresh.command.give`（OP） |
| `/villagerrefresh reload` | 重载 `config.yml` | `villagerrefresh.command.reload`（OP） |

别名：`/vr`、`/vrefresh`、`/villagerrefresher`。

| 权限 | 说明 | 默认 |
| --- | --- | --- |
| `villagerrefresh.use` | 使用刷新器 | 所有人 |
| `villagerrefresh.command` | 使用命令 | OP |
| `villagerrefresh.command.give` | `/vr give` | OP |
| `villagerrefresh.command.reload` | `/vr reload` | OP |

## 配置

```yaml
item:
  name: "&6村民刷新器"
  lore: [...]
  glow: true
  custom-model-data: 0
  consume-on-use: false   # 是否消耗物品
recipe:
  enabled: true
  result-amount: 1
effects:
  enabled: true
  sound: BLOCK_ENCHANTMENT_TABLE_USE
  particle: VILLAGER_HAPPY
cooldown-ticks: 0         # 同一玩家两次刷新间隔
open-trade-gui: true      # 刷新后自动打开交易界面
messages: {...}
```

## 实现说明

1.20.1 服务端在村民**职业发生变化**时会把交易表置空（`EntityVillager#setVillagerData`），
之后第一次读取交易（打开交易界面或调用 `Villager#getRecipes`）时按当前职业与等级
重新生成。插件在同一个 tick 内把村民职业切到 `NONE` 再切回原职业，并立即触发一次
交易生成，因此：

- 不需要 NMS / ProtocolLib，纯 Paper API 实现；
- 交易由原版逻辑生成，模组/数据包追加的职业交易同样生效；
- 与原版“拆掉再放回职业方块”的随机结果一致，且不会丢失职业或工作站点记忆。

## 构建

```cmd
build-villagerrefresh.cmd
```

或：

```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-17
apache-maven-3.10.0\bin\mvn.cmd -B -ntp "-Dmaven.repo.local=.m2repo" clean package
```

产物：`target/VillagerRefresh-1.0.0.jar`，放入 `plugins/` 即可。
