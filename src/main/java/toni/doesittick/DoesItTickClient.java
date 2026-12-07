package toni.doesittick;

import toni.doesittick.platform.Platform;
import toni.doesittick.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link DoesItTick#init}. Never runs on a dedicated server. */
public final class DoesItTickClient {
    private DoesItTickClient() {
    }

    private static final java.util.Map<String, Integer> MARKS = new java.util.HashMap<>();

    /** The entity with this tag in the integrated server's overworld (playtests only). */
    private static net.minecraft.world.entity.Entity tagged(String tag) {
        var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return null;
        for (var entity : server.overworld().getAllEntities()) {
            if (entity.entityTags().contains(tag)) return entity;
        }
        return null;
    }

    public static void init() {
        // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). Registering is free; they only
        // run during a playtest. Add one for each feature you want checked from inside the game.
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        // mark <tag>: remembers the age of the entity with that tag. ticking / frozen <tag>: it has aged since / not.
        PlaytestChecks.registerWithArgument("mark", tag -> {
            var entity = tagged(tag.trim());
            if (entity != null) MARKS.put(tag.trim(), entity.tickCount);
            return PlaytestChecks.result(entity != null, entity == null ? "no entity tagged " + tag : "age " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
        PlaytestChecks.registerWithArgument("ticking", tag -> {
            var entity = tagged(tag.trim());
            Integer before = MARKS.get(tag.trim());
            boolean ok = entity != null && before != null && entity.tickCount > before && DoesItTick.isTickable(entity);
            return PlaytestChecks.result(ok, entity == null ? "no entity tagged " + tag : "age " + before + " -> " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
        PlaytestChecks.registerWithArgument("frozen", tag -> {
            var entity = tagged(tag.trim());
            Integer before = MARKS.get(tag.trim());
            boolean ok = entity != null && before != null && entity.tickCount == before && !DoesItTick.isTickable(entity);
            return PlaytestChecks.result(ok, entity == null ? "no entity tagged " + tag : "age " + before + " -> " + entity.tickCount + ", tickable " + DoesItTick.isTickable(entity));
        });
        DoesItTick.LOG.info("{} client ready", DoesItTick.NAME);
    }
}
