package toni.doesittick.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import toni.doesittick.DoesItTick;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * FTB Chunks claims, asked through its public API by name, so this mod builds and runs without FTB Chunks. Only made
 * when FTB Chunks is installed. If its API is not what is expected here, it logs that once and reports no claims.
 */
public final class FTBChunkClaimProvider implements IChunkClaimProvider {
    private Method api, isManagerLoaded, getManager, getChunk;
    private Constructor<?> chunkDimPos;
    private boolean broken;

    public FTBChunkClaimProvider() {
        try {
            Class<?> apiClass = Class.forName("dev.ftb.mods.ftbchunks.api.FTBChunksAPI");
            api = apiClass.getMethod("api");
            Class<?> instance = api.getReturnType();
            isManagerLoaded = instance.getMethod("isManagerLoaded");
            getManager = instance.getMethod("getManager");
            Class<?> pos = Class.forName("dev.ftb.mods.ftblibrary.math.ChunkDimPos");
            chunkDimPos = pos.getConstructor(Level.class, BlockPos.class);
            getChunk = getManager.getReturnType().getMethod("getChunk", pos);
        } catch (Throwable e) {
            fail(e);
        }
    }

    @Override
    public boolean isInClaimedChunk(Level level, BlockPos pos) {
        if (broken)
            return false;

        try {
            Object instance = api.invoke(null);
            if (!(Boolean) isManagerLoaded.invoke(instance))
                return true;

            return getChunk.invoke(getManager.invoke(instance), chunkDimPos.newInstance(level, pos)) != null;
        } catch (Throwable e) {
            fail(e);
            return false;
        }
    }

    private void fail(Throwable e) {
        broken = true;
        DoesItTick.LOG.warn("FTB Chunks claims are not used: its API is not the one {} knows ({})", DoesItTick.NAME, e.toString());
    }
}
