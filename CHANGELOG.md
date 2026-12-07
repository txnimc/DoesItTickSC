# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 (Fabric, NeoForge) and 1.20.1 (Fabric, Forge), from one source tree.
- Needs TxniLib 2.0 and Chunk Activity Tracker 2.0. Forge Config API Port is no longer needed. The config file is
  still `does_it_tick-common.toml`, with the same options.
- FTB Chunks and Open Parties and Claims are found when the game runs: no version of them is built against.
- The option `SendWarningMessageWhenPlayerLogIn` is gone: it did nothing.
- A horizontal tick distance above 46340 no longer turns the mod off (the number overflowed).

## 1.1.4

- Disable on client by default

## 1.1.3

- Increase default ticking distance around chunks marked as active

## 1.1.2

- Fix an issue with falling block entities building up due to not ticking

## 1.1.1

- Fixed config whitelist not loading on Forge

## 1.1.0

- Added support & dependency for Chunk Activity Tracker, which will turn off Does It Tick automatically in frequently
  visited chunks.
