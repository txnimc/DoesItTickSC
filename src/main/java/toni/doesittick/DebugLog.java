package toni.doesittick;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import toni.doesittick.foundation.config.AllConfigs;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

/**
 * The DebugLogging option: every 10 seconds, one tick of each dimension is counted and written to the log. Made for
 * bug reports ("mobs freeze next to me"): the line shows the distances in use and the frozen entity closest to a player.
 */
public final class DebugLog {
    private static final int INTERVAL_TICKS = 200;
    private static final Map<Level, Sample> SAMPLES = new WeakHashMap<>();

    private DebugLog() {
    }

    private static final class Sample {
        long tick = Long.MIN_VALUE, lastSample = Long.MIN_VALUE;
        boolean counting;
        int ticking, frozen, tickingMonsters, frozenMonsters, idleMonsters;
        double nearest;
        String nearestText;
        final Map<String, Integer> frozenTypes = new HashMap<>();

        void reset() {
            ticking = frozen = tickingMonsters = frozenMonsters = idleMonsters = 0;
            nearest = Double.MAX_VALUE;
            nearestText = null;
            frozenTypes.clear();
        }
    }

    public static void record(Entity entity, boolean tickable) {
        Level level = entity.level();
        if (level.isClientSide()) return;

        Sample sample = SAMPLES.computeIfAbsent(level, l -> new Sample());
        long tick = level.getGameTime();
        if (tick != sample.tick) {
            sample.tick = tick;
            if (sample.counting) {
                sample.counting = false;
                write(level, sample);
            }
            if (sample.lastSample == Long.MIN_VALUE || tick - sample.lastSample >= INTERVAL_TICKS) {
                sample.lastSample = tick;
                sample.counting = true;
                sample.reset();
            }
        }
        if (!sample.counting) return;

        if (tickable) {
            sample.ticking++;
            if (entity instanceof Enemy) sample.tickingMonsters++;
            return;
        }

        sample.frozen++;
        if (entity instanceof Enemy) {
            sample.frozenMonsters++;
            if (entity instanceof Mob mob && mob.getNoActionTime() > 600) sample.idleMonsters++;
        }
        String type = String.valueOf(EntityType.getKey(entity.getType()));
        sample.frozenTypes.merge(type, 1, Integer::sum);

        for (Player player : level.players()) {
            double x = player.getX() - entity.getX(), y = entity.getY() - player.getY(), z = player.getZ() - entity.getZ();
            double distance = Math.sqrt(x * x + y * y + z * z);
            if (distance < sample.nearest) {
                sample.nearest = distance;
                sample.nearestText = String.format("%s, %.0f blocks from a player (%.0f across, %.0f %s)", type, distance, Math.sqrt(x * x + z * z), Math.abs(y), y < 0 ? "below" : "above");
            }
        }
    }

    private static void write(Level level, Sample sample) {
        var config = AllConfigs.common();
        String types = sample.frozenTypes.entrySet().stream()
            .sorted((a, b) -> b.getValue() - a.getValue()).limit(6)
            .map(e -> e.getKey() + " x" + e.getValue()).collect(Collectors.joining(", "));
        DoesItTick.LOG.info("[debug] {}: {} players, {} entities ticking ({} monsters), {} frozen ({} monsters, {} of them idle long enough to despawn). Mobs tick within {} blocks across and {} up or down. Closest frozen: {}. Most frozen: {}",
            level.dimension().identifier(), level.players().size(), sample.ticking, sample.tickingMonsters, sample.frozen, sample.frozenMonsters, sample.idleMonsters,
            config.livingHorizontalTickDist.get(), config.livingVerticalTickDist.get(),
            sample.nearestText == null ? "none" : sample.nearestText, types.isEmpty() ? "none" : types);
    }
}
