# Changelog

## 2.0.2

- Fixed hostile mobs no longer spawning: frozen monsters now count idle time and despawn like any idle mob, instead of holding the mob cap
- Only mobs freeze now. Arrows, ender pearls, fireballs, lightning, minecarts and other non-living entities always tick (`FreezeOtherEntities` brings the old behaviour back)
- A frozen mob that gets hit, or is chasing a player, ticks again
- The config says the tick distances are in blocks, and the log warns when they are set very low
- Added `DebugLogging`: writes ticking and frozen entity counts to the log, for bug reports

## 2.0.1

- Updated to 26.4.1
- Far-away monsters despawn again, so they no longer fill the mob cap and stop night spawns
- Seats, helms and mounts with a player on them keep ticking
- Valkyrien Skies, Create Aeronautics, Sable, TacZ and Create Big Cannons entities always tick

## 2.0.0

- Modernize on new template
- Update to 26.4
- Needs TxniLib 2.0 and Chunk Activity Tracker 2.0
- Fix large tick distances disabling the mod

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
