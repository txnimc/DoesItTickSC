package toni.doesittick;

import toni.doesittick.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link DoesItTick#init}. Never runs on a dedicated server. */
public final class DoesItTickClient {
    private DoesItTickClient() {
    }

    public static void init() {
        DoesItTick.LOG.info("{} client ready", DoesItTick.NAME);
    }
}
