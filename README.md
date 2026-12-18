# Does It Tick?

![banner](banner.png)

Entity Ticking Performance Mod.

Entities far from every player stop ticking, which is most of what a busy server spends its time on. They keep
ticking:

- within 64 blocks of a player (32 up or down),
- in and around chunks players have spent time in (bases and farms, counted by
  [Chunk Activity Tracker](https://modrinth.com/mod/chunk-activity-tracker)),
- in chunks claimed with FTB Chunks or Open Parties and Claims,
- when they are on the whitelist (bosses of many mods by default), raiders in a raid, falling blocks, dying mobs.

## Config

`config/does_it_tick-common.toml`

| option | default | |
|---|---|---|
| `OptimizeEntitiesTicking` | `true` | the main switch |
| `LivingEntitiesMaxHorizontalTickDistance` | `64` | blocks from a player |
| `LivingEntitiesMaxVerticalTickDistance` | `32` | |
| `EntitiesWhitelist` | bosses | entity ids that always tick |
| `EntitiesModIDWhiteList` | `create`, `witherstormmod` | mods whose entities always tick |
| `TickRaidersInRaid` | `true` | |
| `RaidEntitiesWhiteList` | witch, vex | entity ids that always tick in a raid |
| `RaidEntitiesModIDWhiteList` | `[]` | |
| `DimensionWhitelist` | `[]` | only these dimensions; empty: all |
| `IgnoreDeadEntities` | `false` | faster, but a mob does not finish dying out of range |
| `IgnoreHostileEntities` | `false` | only passive entities are stopped |
| `IgnorePassiveEntities` | `false` | only hostile entities are stopped |
| `OptimizeItemMovement` | `false` | dropped items tick 3 times out of 4 |
| `ItemWhiteList` | cobblestone | items that tick normally |
| `DisableOnClient` | `true` | the client does not stop entities itself |
| `DisableInActiveChunks` | `true` | entities near chunks with more than 15 seconds of player time always tick |

The whitelists are read when the game starts.

## Requirements

| | |
|---|---|
| Minecraft | 26.4.1, 26.1.2, 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge) |
| Required | [TxniLib](https://modrinth.com/mod/txnilib) 2.0, [Chunk Activity Tracker](https://modrinth.com/mod/chunk-activity-tracker) 2.0, Fabric API on Fabric |
| Optional | FTB Chunks, Open Parties and Claims |

Only the server needs it (in single player: your game).

## Building

`./gradlew dist` builds every target into `dist/`. TxniLib and Chunk Activity Tracker are taken from the `dist/`
folders of their projects next to this one.

## License

[LGPL 3.0](LICENSE.md)
