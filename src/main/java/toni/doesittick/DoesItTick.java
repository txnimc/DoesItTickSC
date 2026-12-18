package toni.doesittick;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
//? if >=26.3 {
import net.minecraft.world.entity.monster.cubemob.Slime;
//?} else {
/*import net.minecraft.world.entity.monster.Slime;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import toni.chunkactivitytracker.ChunkActivityTracker;
import toni.doesittick.api.Tickable;
import toni.doesittick.foundation.config.AllConfigs;
import toni.doesittick.foundation.config.CCommon;
import toni.doesittick.integration.FTBChunkClaimProvider;
import toni.doesittick.integration.IChunkClaimProvider;
import toni.doesittick.integration.OPACChunkClaimProvider;
import toni.doesittick.platform.Platform;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Common entry point, and the question the mod asks for every entity tick: {@link #isTickable}. Every loader's entry
 * class (platform/<loader>) calls {@link #init} first, on the client and on a dedicated server.
 */
public final class DoesItTick {
    public static final String MOD_ID = "does_it_tick";
    public static final String NAME = "Does It Tick?";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    /** Seconds players have spent in a chunk before it counts as active (a base, a farm). */
    private static final int ACTIVE_CHUNK_SECONDS = 15;

    private static IChunkClaimProvider ftbClaims, opacClaims;

    private static final Supplier<Set<Item>> ITEMS = Suppliers.memoize(() -> {
        var ids = AllConfigs.common().itemsWhitelist.get();
        Set<Item> items = new HashSet<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (ids.contains(BuiltInRegistries.ITEM.getKey(item).toString()))
                items.add(item);
        }
        return items;
    });

    private DoesItTick() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        AllConfigs.register();
        if (platform.isModLoaded("ftbchunks"))
            ftbClaims = new FTBChunkClaimProvider();
        if (platform.isModLoaded("openpartiesandclaims"))
            opacClaims = new OPACChunkClaimProvider();
        LOG.info("{} loaded on {}", NAME, platform.loader());

        CCommon config = AllConfigs.common();
        int horizontal = config.livingHorizontalTickDist.get(), vertical = config.livingVerticalTickDist.get();
        if (config.optimizeEntitiesTicking.get() && (horizontal < 24 || vertical < 12))
            LOG.warn("Entities stop ticking {} blocks (not chunks) away from players, {} blocks above or below them: they will freeze in plain sight. The defaults are 64 and 32 (LivingEntitiesMaxHorizontalTickDistance / LivingEntitiesMaxVerticalTickDistance in config/does_it_tick-common.toml).", horizontal, vertical);
    }

    /**
     * Mods whose entities always tick, whatever the config says: their entities live at far-away "shipyard" or
     * simulation coordinates (Valkyrien Skies, Create Aeronautics, Sable), or are bullets that must keep flying (TacZ).
     */
    private static final Set<String> ALWAYS_TICK_MODS = Set.of("valkyrienskies", "aeronautics", "sable", "tacz");
    /** Single entities that always tick (Create Big Cannons' cannon mounts, which carry the player). */
    private static final Set<String> ALWAYS_TICK_ENTITIES = Set.of("createbigcannons:pitch_contraption", "createbigcannons:cannon_carriage");

    public static boolean alwaysTicks(String namespace, String id) {
        return ALWAYS_TICK_MODS.contains(namespace) || ALWAYS_TICK_ENTITIES.contains(id);
    }

    /**
     * A frozen mob keeps counting its idle time. The game itself still asks every entity whether it should despawn,
     * frozen or not, but a mob only despawns at random once it has been idle for 30 seconds, and that clock lives in
     * its tick. Without this, monsters that spawn out of range stay until the player is 128 blocks away, fill the mob
     * cap and no new ones spawn (big packs: no hostile mobs at night).
     */
    public static void whileFrozen(Entity entity) {
        if (entity instanceof LivingEntity living && !entity.level().isClientSide())
            living.setNoActionTime(living.getNoActionTime() + 1);
    }

    public static boolean isTickable(@NotNull Entity entity) {
        if (entity instanceof Player)
            return true;

        CCommon config = AllConfigs.common();
        if (!config.optimizeEntitiesTicking.get())
            return true;

        Level level = entity.level();
        if (config.disableOnClient.get() && level.isClientSide())
            return true;

        if (!isOptimizableDim(config, level))
            return true;

        if (entity instanceof LivingEntity living) {
            if (!config.ignoreDeadEntities.get() && living.isDeadOrDying())
                return true;

            var isMonster = entity instanceof Monster || entity instanceof Slime;
            if (config.ignoreHostileEntities.get() && isMonster)
                return true;

            if (config.ignorePassiveEntities.get() && !isMonster)
                return true;

            // in a fight: hit in the last 5 seconds (an arrow from far away), or after a player
            if (living.getLastHurtByMob() != null || living instanceof Mob mob && mob.getTarget() instanceof Player)
                return true;
        } else {
            if (isOptimizableItemEntity(config, entity))
                return ThreadLocalRandom.current().nextBoolean() || ThreadLocalRandom.current().nextBoolean();

            // arrows, pearls, fireballs, lightning, minecarts, dropped items... only freeze when asked to: a frozen
            // projectile hangs in the air and never expires
            if (!config.freezeOtherEntities.get() || entity instanceof FallingBlockEntity)
                return true;
        }

        // seats, helms, mounts and carts: a player rides it (on a ship the seat can be far from the player)
        if (entity.hasPassenger(e -> e instanceof Player) || entity.getVehicle() != null && isTickable(entity.getVehicle()))
            return true;

        EntityType<?> entityType = entity.getType();
        if (((Tickable.EntityType) entityType).doespotatotick$shouldAlwaysTick())
            return true;

        BlockPos entityPos = entity.blockPosition();
        if (isNearPlayer(config, level, entityPos))
            return true;

        if (config.disableInActiveChunks.get()) {
            int chunkX = entityPos.getX() >> 4;
            int chunkZ = entityPos.getZ() >> 4;
            for (int x = -2; x < 2; x++) {
                for (int z = -2; z < 2; z++) {
                    if (ChunkActivityTracker.getTotalTimeInChunk(level, chunkX + x, chunkZ + z) > ACTIVE_CHUNK_SECONDS)
                        return true;
                }
            }
        }

        if (isInClaimedChunk(level, entityPos))
            return true;

        return shouldTickInRaid(config, level, entityPos, entityType, entity);
    }

    private static boolean shouldTickInRaid(CCommon config, Level level, BlockPos blockPos, EntityType<?> entityType, Entity entity) {
        if (level instanceof ServerLevel serverLevel && serverLevel.isRaided(blockPos)) {
            if (entity instanceof Raider) return config.tickRaidersInRaid.get();
            return ((Tickable.EntityType) entityType).doespotatotick$shouldAlwaysTickInRaid();
        }
        return false;
    }

    private static boolean isOptimizableItemEntity(CCommon config, Entity entity) {
        if (!config.optimizeItemMovement.get()) return false;
        if (entity instanceof ItemEntity itemEntity) {
            return !ITEMS.get().contains(itemEntity.getItem().getItem());
        }
        return false;
    }

    private static boolean isInClaimedChunk(Level level, BlockPos pos) {
        var flag = false;
        if (ftbClaims != null)
            flag = ftbClaims.isInClaimedChunk(level, pos);

        if (opacClaims != null)
            flag = flag || opacClaims.isInClaimedChunk(level, pos);

        return flag;
    }

    private static boolean isOptimizableDim(CCommon config, Level level) {
        if (config.dimensionWhitelist.get().isEmpty()) return true;
        return ((Tickable.Level) level).doespotatotick$isInOptimizableDimension();
    }

    private static boolean isNearPlayer(CCommon config, @NotNull Level level, @NotNull BlockPos pos) {
        int posX = pos.getX();
        int posY = pos.getY();
        int posZ = pos.getZ();
        int maxHeight = config.livingVerticalTickDist.get();
        long maxDist = config.livingHorizontalTickDist.get();
        long maxDistSquared = maxDist * maxDist;
        for (Player player : level.players()) {
            if (Math.abs(player.getY() - posY) < maxHeight) {
                double x = player.getX() - posX;
                double z = player.getZ() - posZ;
                if ((x * x + z * z) < maxDistSquared) return true;
            }
        }
        return false;
    }
}
