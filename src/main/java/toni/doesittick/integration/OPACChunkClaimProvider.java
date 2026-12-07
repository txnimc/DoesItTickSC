package toni.doesittick.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import toni.doesittick.DoesItTick;

import java.lang.reflect.Method;

/**
 * Open Parties and Claims claims, asked through its public API by name, so this mod builds and runs without it. Only
 * made when the mod is installed. If its API is not what is expected here, it logs that once and reports no claims.
 */
public final class OPACChunkClaimProvider implements IChunkClaimProvider {
    private Method serverApi, serverManager, serverGet;
    private Method clientApi, clientManager, clientGet;
    private boolean broken;

    @Override
    public boolean isInClaimedChunk(Level level, BlockPos pos) {
        if (broken)
            return false;

        try {
            var dimension = level.dimension().identifier();
            var chunk = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
            if (level.isClientSide()) {
                if (clientApi == null) {
                    clientApi = Class.forName("xaero.pac.client.api.OpenPACClientAPI").getMethod("get");
                    clientManager = clientApi.getReturnType().getMethod("getClaimsManager");
                    clientGet = claimGetter(clientManager.getReturnType());
                }
                return clientGet.invoke(clientManager.invoke(clientApi.invoke(null)), dimension, chunk) != null;
            }

            if (serverApi == null) {
                serverApi = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI").getMethod("get", MinecraftServer.class);
                serverManager = serverApi.getReturnType().getMethod("getServerClaimsManager");
                serverGet = claimGetter(serverManager.getReturnType());
            }
            return serverGet.invoke(serverManager.invoke(serverApi.invoke(null, level.getServer())), dimension, chunk) != null;
        } catch (Throwable e) {
            broken = true;
            DoesItTick.LOG.warn("Open Parties and Claims claims are not used: its API is not the one {} knows ({})", DoesItTick.NAME, e.toString());
            return false;
        }
    }

    /** {@code get(dimension id, ChunkPos)} of a claims manager. */
    private static Method claimGetter(Class<?> manager) throws NoSuchMethodException {
        for (Method method : manager.getMethods()) {
            if (method.getName().equals("get") && method.getParameterCount() == 2 && method.getParameterTypes()[1] == ChunkPos.class)
                return method;
        }
        throw new NoSuchMethodException(manager.getName() + ".get(id, ChunkPos)");
    }
}
