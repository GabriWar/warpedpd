# 鼠王移植：遗留问题封存单

> 归档时间：本轮工作结束时
> 项目：`warpedpd`（Sprouted 血统）
> 参照源：`C:\Users\ckd\Documents\AS Files\Rat-King-Adventure-master`（Rat King Adventure，GPL-3.0）
> 游戏内入口：返程（`AscensionChallenge`）或背包里有护符（`Amulet`）时与下水道鼠王交互 → 传送到深度 39 的竞技场

---

## 一、已经完成的部分（不要再重复做）

| 模块 | 状态 |
|---|---|
| `actors/mobs/RatKingBoss.java` | 五阶段（皇帝/角斗士/战斗法师/刺客/狙击）完整移植，1000+ 行 |
| `levels/RatKingBossLevel.java` | RKA `RatBossLevel` 的地形布局（40×40、五条阶梯列、雕像/积水/裂纹、9×9 平台、王座凹室、寻路校验） |
| 进场/离场 | `InterlevelScene.Mode.RETURN`，`RatKingArenaExit` NPC 送回原层 |
| 竞技场锁层 | `seal()`：`LockedFloor`、入口烧成 `EMPTY_SP` + 火焰、刷 Boss、锁 Boss 曲；`unseal()`：恢复入口、出口喷阴影粒子、结束音乐 |
| 战场颜色滤镜 | `GameScene.Tint`（`effects/tint.png`）+ 每帧 `phaseColor(phase)`（与 RKA 同色值） |
| 弹幕地格颜色 | `TargetedCell.reset(pos, time, color)`，十种弹幕各自颜色 |
| 文本 | Boss（EN 25 条逐字 + RKA 中文原译）、`$laststand`、`$legacywrath` 未用、Goo `enraged`、`boss_start`、竞技场 tile 文案 |
| 贴图 | `ratkingboss.png`（256×85，五形态）、`ratkinghero.png`、`ratking_special.png`、`threadripper.png` |
| 计分 | 未移植：旧存档的 `bossScores` 只有 5 格，访问索引 5 会越界崩溃，因此鼠王不计分也不扣分，`Statistics` 保持原样 |
| 战斗 buff/系统 | `FrostBurn`、`GodSlayerBurning`、`GodSlayerFire`、`FrostFire`、`ThreadRipper` 全部按原版移植并接回 Boss |
| 召唤体 | `Ratmogrify.SummonedRat/SummonedAlbino`（按深度缩放） |
| 背包商人 | 全部文案改为 `Messages` 键（EN/ZH 各 15 条） |
| 问题排查 | `NOTEXTFOUND` = `Messages.NO_TEXT_FOUND`；已补 Goo `enraged` 等缺失键 |

**待确认的回归（未修复，由用户自行检查）**：

移植时把 `rkMode()`（鼠王职业模式判定）替换掉了，留下三处可疑代码，当前保持原状：

| 位置 | 当前代码 | 结论 |
|---|---|---|
| `RatKingBoss` 初始化块 | `if (isChallenged(Challenges.STRONGER_BOSSES)){ HP = HT = 3600 + ...; }` | **已决定保持现状**：原版是 `rkMode()`（鼠王职业）专属，这里改为由“强敌/Badder Bosses”挑战触发 3600+275×挑战数，视为有意的改编 |
| 同上 | `if (isChallenged(Challenges.STRONGER_BOSSES)){ defenseSkill = 40; }` | **已决定保持现状**：只有该挑战开启时防御才 +5（同上，视为有意改编） |
| `isChallenged(int mask)` | `if (phase3()) return true; return (Dungeon.challenges & mask) != 0;` | **已无问题**：与原版 `rkMode()==false` 的语义一致，不再强制强敌 |

对照原版：`Rat King Adventure\core\src\main\java\com\zrp200\rkpd2\actors\mobs\RatKingBoss.java`
（`rkMode()` = `Dungeon.hero.heroClass == HeroClass.RAT_KING`）

另外，竞技场 `seal()` 已用 `LockedFloor` 锁层，玩家无法中途离开（这条是有效的）。

---

## 二、未解决的问题（按编号）

### B7. `ChampionEnemy.rollWarp(boss)`
- **RKA**：`RatBossLevel.seal()` 里给鼠王掷一个“战争冠军”词缀（`ChampionEnemy.rollWarp`）。
- **现状**：本作 `ChampionEnemy` 没有 `rollWarp`，Boss 不会带冠军词缀。
- **影响**：Boss 少了随机强化，难度略低。
- **建议**：若本作冠军体系（`ChampionEnemy.Blazing/AntiMagic/...`）可用，可自己写一个 `rollWarp` 等价物，随机 `Buff.affect(boss, XxxChampion.class)`。
- **涉及**：`actors/buffs/ChampionEnemy.java`、`levels/RatKingBossLevel.java#seal()`

### B8. `ChampionEnemy.AntiMagic.effect(...)`
- **RKA**：每次弹幕命中后调用 `ChampionEnemy.AntiMagic.effect(enemy, boss)`（反魔冠军标记）。
- **现状**：删除（本作 `AntiMagic` 无该静态方法）。
- **影响**：几乎没有；只在与冠军体系联动时有意义。
- **涉及**：`RatKingBoss.java` 的 `MagicAttack` 回调

### B9. 三处表现近似
| 项 | RKA | 我们 |
|---|---|---|
| 幻影矛飞行物 | `PhantomSpear` | `Javelin` |
| 闪电弹幕外观 | `MagicMissile.FROGGIT` | `MagicMissile.WARD` |
| 矛落地时序 | `sprite.doAfterAnim` | `Game.runOnRenderThread`（提前一帧） |

- **影响**：纯视觉/时序，不影响伤害。
- **建议**：要补 `PhantomSpear` 需新增 missile 类；`FROGGIT` 需新增 bolt 类型。

### B10. 两处“本作没有的系统”
- `WarpedEnemy.BossEffect`：RKA 的“Warped 敌人”挑战会随机化 Boss 阶段时长 → 删除。
- `Tengu.BombAbility.BombBlob` 清理：本作 `BombAbility` 是 Buff 不是 blob → 只保留 `ShockerBlob` 清理。
- **影响**：无（触发不了）。

### B11. 粒子近似
- `GodfireParticle` → `FlameParticle`；`FrostfireParticle` → `SnowParticle`。
- **影响**：红火/冰焰的粒子外观不同。
- **建议**：想 1:1 就搬 RKA 的两个粒子类（各 ~60 行）。

### B12. 图标与状态复用
- `BuffIndicator.LASTSTAND` 复用 `ZEAL`（121）的帧；`BuffIndicator.FROSTBURN` 复用 `FROST`（15）。
- `CharSprite.State.GODBURNING` → `BURNING`；`FROSTBURNING` → 只有 `CHILLED`。
- **原因**：本作 `interfaces/buffs.png` 只有 128 格（`NONE=127` 占满）。
- **建议**：加美术帧并扩 id 表。

### B17. 其它语言包
- 只补了 `actors.properties`（英）与 `actors_zh.properties`（中）；其余语言回退英文。
- **建议**：需要时按语言补同键。

### C19. 狙击弹图标
- `ItemSpriteSheet.SR_RANGED` 不存在，暂用 `SHURIKEN`。
- **建议**：新增图集区或换美术。

### C20. 层数与最深层记录
- 竞技场是深度 39，HUD 会显示“第 39 层”，`Statistics.deepestFloor` 可能被拉到 39。
- **建议**：加区域名（`Dungeon.levelName` 一类）或在进入前保存/恢复 `deepestFloor`。

### C21. 未实测项
- `FrostBurn.speedFactor()` 对鼠王的 0.05 修正；
- `ThreadRipper` 的 `8 * getModifier()` 血量在深度缩放下的手感；
- `GodSlayerBurning` 对 Boss 的伤害/驱散行为。

### P1. 王座 custom tiles（视觉，未接）
- `environment/custom_tiles/ratking_special.png` 已放进 assets，但 `RatKingBossLevel` 没接 `CustomTilemap`，王座区域仍是普通 `EMPTY_SP`。
- **RKA 做法**：`CenterPieceVisuals`（地面）与 `CenterPieceWalls`（墙），`vis.pos(ROOM_LEFT, ROOM_TOP+1)` / `(ROOM_LEFT, ROOM_TOP)`，并在 `unseal()` 里刷新状态。
- **建议工作量**：~150 行（需要按本作 `tiles/CustomTilemap` API 重写）。
- **涉及**：`RatKingBossLevel.build()`、`customTiles/customWalls`、`unseal()`

### P2. 鼠王可玩职业（大工程，未做）
- 现在 `rkMode` 已删，鼠王只会以 Boss 出场。
- 若要移植成英雄职业，需要：
  1. `HeroClass.RAT_KING` + `HeroSubClass.KING/RK_CHAMPION`；
  2. `Hero.matchClass()` 的“共享四职业”逻辑；
  3. `initRatKing()` 初始装备（破封、法杖、暗影斗篷、精灵弓）；
  4. 天赋规则（每档 −1）与鼠王天赋树；
  5. 4 个技能：`Wrath`、`MusRexIra`、`OmniAbility`、`LegacyWrath`（207 行）；
  6. 徽章：`UNLOCK_RAT_KING`、`MASTERY_RAT_KING`、`BOSS_SLAIN_1_RAT_KING`、`VICTORY_RAT_KING`；
  7. 外部联动：`DwarfKing`、`Kromer`、`ChampionEnemy`、`SpiritHawk`；
  8. 贴图：`ratkinghero.png`（已放入 assets，帧表未接）。
- **工作量**：2000+ 行，且与天赋 UI（`WndHeroInfo`/`Talent`）耦合，建议单独立项。

### D22. 背包商人夜间行为（按需求跳过）
- 夜里商店关门后 `BagMan` 仍营业；没有 `sleepsAtInn()`/`closedForNight()` 判断。
- **建议**：若需要，照 `Shopkeeper.interact()` 加检查。

### D23. 背包容量与 HUD
- 背包等级会让 `capacity()` 涨到 49+5×level，但 `InventoryPane` 按需求保持原样（固定 49 格）。
- **结果**：多出的格子只能在背包弹窗（`WndBag`，可滚动）里看到。
- **建议**：要么改 HUD（动态行数/滚动），要么把 `Bag.MAX_LEVEL` 设 0。

### D24. `BagMan` 贴图
- 仍是 `NecromancerSprite` 占位。
- **建议**：换商人/店主贴图改色或新美术。

---

## 三、续接方式（给下次的自己）

1. **编译验证**（不跑 Gradle，单文件检查）：
   ```powershell
   cd C:\Users\ckd\Documents\AS Files\warpedpd
   # javac 参数放 argfile，classpath 用 core/build/classes + SPD-classes/build/classes + gdx 的 jar
   # 例：编译 RatKingBoss.java / RatKingBossLevel.java / Ratmogrify.java
   ```
   注意：`JAVA_HOME` 指向 `C:\Program Files\Android\Android Studio\jbr`；`javac -J-Duser.language=en` 可看英文报错。

2. **换行/编码坑**：脚本改文件时统一用 `[System.IO.File]::ReadAllText($p, [System.Text.Encoding]::UTF8)`，写回用 `UTF8Encoding($false)`；字符串替换前先注意 CRLF/LF、Tab/空格混用（本仓库两种都有）。

3. **文案键规则**：`Messages.get(Class, k)` → `类全名去包前缀 + "." + k`，全部小写；内部类用 `$`（如 `actors.mobs.ratkingboss$laststand.name`）。缺键时 `Messages` 会沿父类回退，最终返回 `"!!!NO TEXT FOUND!!!"`（`Messages.NO_TEXT_FOUND`）——游戏里看到它就是这个原因。

4. **RKA 源码都在本地**：`Rat-King-Adventure-master\core\src\main\java\com\zrp200\rkpd2\`，文案在 `...\assets\messages\actors\actors.properties`（及其 `_zh`）。

5. **测试入口**：拿到护符后回一层找下水道鼠王交互（或临时在 DebugScenes 里给自己发一个 `Amulet`）。

---

## 四、本轮涉及的改动文件（备查）

```
core/src/main/java/xyz/gabriwar/warpedpixeldungeon/
  actors/mobs/RatKingBoss.java          （新）
  actors/mobs/ThreadRipper.java         （新，端口）
  actors/mobs/npcs/RatKing.java         （改：返程/护符触发）
  actors/mobs/npcs/RatKingArenaExit.java（新）
  actors/mobs/npcs/BagMan.java          （改：文案）
  actors/buffs/FrostBurn.java           （新）
  actors/buffs/GodSlayerBurning.java    （新）
  actors/buffs/PowerfulDegrade.java     （新）
  actors/blobs/FrostFire.java           （新）
  actors/blobs/GodSlayerFire.java       （新）
  actors/blobs/Fire.java                （改：fireClass）
  actors/buffs/Burning.java             （改：left 改 protected）
  levels/RatKingBossLevel.java          （新）
  sprites/RatKingBossSprite.java        （新）
  sprites/ThreadripperSprite.java       （新）
  scenes/GameScene.java                 （改：Tint）
  effects/TargetedCell.java             （改：颜色重载）
  effects/Beam.java                     （改：RatRay）
  ui/BuffIndicator.java                 （改：LASTSTAND）
  Assets.java                           （改：RATKINGBOSS/RATKINGHERO/THREADRIPPER/TINT）
  journal/MobRegistry.java              （改：ThreadRipper）
  Badges.java                           （改：validateRatKing）
core/src/main/assets/
  effects/tint.png、sprites/ratkingboss.png、sprites/ratkinghero.png、
  sprites/threadripper.png、environment/custom_tiles/ratking_special.png
  messages/actors/actors.properties、actors_zh.properties（文案）
```
