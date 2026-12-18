package toni.doesittick.foundation.config;

import toni.lib.config.ConfigBase;

import java.util.ArrayList;
import java.util.List;

/** The same sections and option names as the 1.x versions, so an existing config file carries over. */
public class CCommon extends ConfigBase {

    public final ConfigGroup living = group(0, "Living Entities Tick Settings", "Does It Tick?");
    public final ConfigBool optimizeEntitiesTicking = b(true, "OptimizeEntitiesTicking", "If you disable this, entities will not stop ticking when they'are far from you, this mod may be useless for you too");
    public final ConfigInt livingHorizontalTickDist = i(64, 1, Integer.MAX_VALUE, "LivingEntitiesMaxHorizontalTickDistance", "In blocks, not chunks: 64 is 4 chunks. A mob farther than this from every player stops ticking.");
    public final ConfigInt livingVerticalTickDist = i(32, 1, Integer.MAX_VALUE, "LivingEntitiesMaxVerticalTickDistance", "In blocks. A mob more than this far above or below every player stops ticking.");
    public final ConfigStringList entitiesWhitelist = list(new ArrayList<>(List.of(
        "minecraft:ender_dragon", "minecraft:ghast", "minecraft:wither", "minecraft:player",
        "alexsmobs:void_worm", "alexsmobs:void_worm_part", "alexsmobs:spectre",
        "twilightforest:naga", "twilightforest:lich", "twilightforest:yeti", "twilightforest:snow_queen", "twilightforest:minoshroom", "twilightforest:hydra", "twilightforest:knight_phantom", "twilightforest:ur_ghast",
        "atum:pharaoh",
        "mowziesmobs:barako", "mowziesmobs:ferrous_wroughtnaut", "mowziesmobs:frostmaw", "mowziesmobs:naga",
        "aoa3:skeletron", "aoa3:smash", "aoa3:baroness", "aoa3:clunkhead", "aoa3:corallus", "aoa3:cotton_candor", "aoa3:craexxeus", "aoa3:xxeus", "aoa3:creep", "aoa3:crystocore", "aoa3:dracyon", "aoa3:graw", "aoa3:gyro", "aoa3:hive_king", "aoa3:kajaros", "aoa3:miskel", "aoa3:harkos", "aoa3:raxxan", "aoa3:okazor", "aoa3:king_bambambam", "aoa3:king_shroomus", "aoa3:kror", "aoa3:mechbot", "aoa3:nethengeic_wither", "aoa3:red_guardian", "aoa3:blue_guardian", "aoa3:green_guardian", "aoa3:yellow_guardian", "aoa3:rock_rider", "aoa3:shadowlord", "aoa3:tyrosaur", "aoa3:vinecorne", "aoa3:visualent", "aoa3:voxxulon", "aoa3:bane", "aoa3:elusive",
        "gaiadimension:malachite_drone", "gaiadimension:malachite_guard",
        "blue_skies:alchemist", "blue_skies:arachnarch", "blue_skies:starlit_crusher", "blue_skies:summoner",
        "stalwart_dungeons:awful_ghast", "stalwart_dungeons:nether_keeper", "stalwart_dungeons:shelterer_without_armor",
        "dungeonsmod:extrapart", "dungeonsmod:king", "dungeonsmod:deserted", "dungeonsmod:crawler", "dungeonsmod:ironslime", "dungeonsmod:kraken", "dungeonsmod:voidmaster", "dungeonsmod:lordskeleton", "dungeonsmod:winterhunter", "dungeonsmod:sun",
        "forestcraft:beequeen", "forestcraft:iguana_king", "forestcraft:cosmic_fiend", "forestcraft:nether_scourge",
        "cataclysm:ender_golem", "cataclysm:ender_guardian", "cataclysm:ignis", "cataclysm:ignited_revenant", "cataclysm:netherite_monstrosity",
        "iceandfire:fire_dragon", "iceandfire:ice_dragon", "iceandfire:lightning_dragon", "iceandfire:dragon_multipart"
    )), "EntitiesWhitelist", "If you don't want an entity to be affected by the optimization, you can write its registry name down here.");
    public final ConfigStringList entitiesModIdWhitelist = list(new ArrayList<>(List.of("create", "witherstormmod")), "EntitiesModIDWhiteList", "If you don't want entities of a mod to be affected by the optimization, you can write its modid down here");
    public final ConfigBool tickRaidersInRaid = b(true, "TickRaidersInRaid", "With this turned on, all the raider won't stop ticking in raid chunks even if they are far from players (well this is not perfect as the raiders may walk out of the raid range)");
    public final ConfigStringList raidEntitiesWhitelist = list(new ArrayList<>(List.of("minecraft:witch", "minecraft:vex")), "RaidEntitiesWhiteList", "Similar with entity whitelist, but only take effect in raid.");
    public final ConfigStringList raidEntitiesModIdWhitelist = list(new ArrayList<>(), "RaidEntitiesModIDWhiteList", "Similar with entity modID whitelist, but only take effect in raid");
    public final ConfigStringList dimensionWhitelist = list(new ArrayList<>(), "DimensionWhitelist", "Leave this empty for applying to all the dimensions", "Entities in these dimensions will be affected by the optimization");
    public final ConfigBool ignoreDeadEntities = b(false, "IgnoreDeadEntities", "If this is enabled, tickable check will run a lot faster, but the entity will not die out of range");
    public final ConfigBool ignoreHostileEntities = b(false, "IgnoreHostileEntities", "If this is enabled, this mod will only work on passive entities.");
    public final ConfigBool ignorePassiveEntities = b(false, "IgnorePassiveEntities", "If this is enabled, this mod will only work on hostile entities.");

    public final ConfigGroup items = group(0, "Item Entities Tick Settings");
    public final ConfigBool optimizeItemMovement = b(false, "OptimizeItemMovement", "Slow down item entities' ticking speed by 1/4");
    public final ConfigStringList itemsWhitelist = list(new ArrayList<>(List.of("minecraft:cobblestone")), "ItemWhiteList", "If you don't want to let a specific item entity in the world to be effected by the optimization, you can write its registry name down here.", "Require 'OptimizeItemMovement' to be true");

    public final ConfigGroup misc = group(0, "Misc");
    public final ConfigBool disableOnClient = b(true, "DisableOnClient");
    public final ConfigBool disableInActiveChunks = b(true, "DisableInActiveChunks", "If you disable this, entities near player bases may be affected.");

    public final ConfigBool freezeOtherEntities = b(false, "FreezeOtherEntities", "Off: only mobs stop ticking far from players.", "On: everything else does too (arrows, ender pearls, fireballs, minecarts, boats, dropped items...), as before 2.0.2. Projectiles then hang in the air out of range.");
    public final ConfigBool debugLogging = b(false, "DebugLogging", "Writes a line to the log every 10 seconds: how many entities tick and how many are frozen, and the frozen one closest to a player. For bug reports.");

    @Override
    public String getName() {
        return "common";
    }
}
