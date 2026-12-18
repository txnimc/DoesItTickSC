package toni.doesittick.playtest;

import toni.doesittick.*;
import toni.doesittick.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Does It Tick?'s playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    /** The entity with this tag in the integrated server's overworld (playtests only). */
    private static net.minecraft.world.entity.Entity tagged(String tag) {
        var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return null;
        for (var entity : server.overworld().getAllEntities()) {
            if (entity.entityTags().contains(tag)) return entity;
        }
        return null;
    }

    private static final java.util.Map<String, Integer> MARKS = new java.util.HashMap<>();

    @Override
    public void register() {
        // mark <tag>: remembers the age of the entity with that tag. ticking / frozen <tag>: it has aged since / not.
        ol1v3.comparator.api.Checks.registerWithArgument("mark", tag -> {
            var entity = tagged(tag.trim());
            if (entity != null) MARKS.put(tag.trim(), entity.tickCount);
            return ol1v3.comparator.api.Checks.result(entity != null, entity == null ? "no entity tagged " + tag : "age " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
        ol1v3.comparator.api.Checks.registerWithArgument("ticking", tag -> {
            var entity = tagged(tag.trim());
            Integer before = MARKS.get(tag.trim());
            boolean ok = entity != null && before != null && entity.tickCount > before && DoesItTick.isTickable(entity);
            return ol1v3.comparator.api.Checks.result(ok, entity == null ? "no entity tagged " + tag : "age " + before + " -> " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
        ol1v3.comparator.api.Checks.registerWithArgument("gone", tag -> {
            var entity = tagged(tag.trim());
            return ol1v3.comparator.api.Checks.result(entity == null || !entity.isAlive(), entity == null ? "despawned" : "still there at " + entity.blockPosition());
        });
        // idle <tag>: a frozen mob's idle clock runs (what lets it despawn at random, as an idle mob does in vanilla)
        ol1v3.comparator.api.Checks.registerWithArgument("idle", tag -> {
            var entity = tagged(tag.trim());
            boolean ok = entity instanceof net.minecraft.world.entity.LivingEntity living && living.getNoActionTime() >= 40 && !DoesItTick.isTickable(entity);
            return ol1v3.comparator.api.Checks.result(ok, entity == null ? "no entity tagged " + tag : "idle for " + ((net.minecraft.world.entity.LivingEntity) entity).getNoActionTime() + " ticks, tickable " + DoesItTick.isTickable(entity));
        });
        ol1v3.comparator.api.Checks.registerWithArgument("riding_ticks", tag -> {
            var entity = tagged(tag.trim());
            boolean ok = entity != null && !entity.getPassengers().isEmpty() && DoesItTick.isTickable(entity);
            return ol1v3.comparator.api.Checks.result(ok, entity == null ? "no entity tagged " + tag : "passengers " + entity.getPassengers().size() + ", tickable " + (entity != null && DoesItTick.isTickable(entity)));
        });
        ol1v3.comparator.api.Checks.registerWithArgument("frozen", tag -> {
            var entity = tagged(tag.trim());
            Integer before = MARKS.get(tag.trim());
            boolean ok = entity != null && before != null && entity.tickCount == before && !DoesItTick.isTickable(entity);
            return ol1v3.comparator.api.Checks.result(ok, entity == null ? "no entity tagged " + tag : "age " + before + " -> " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
    }
}
