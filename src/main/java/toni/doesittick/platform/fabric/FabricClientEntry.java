package toni.doesittick.platform.fabric;

//? fabric {
import toni.doesittick.DoesItTickClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DoesItTickClient.init();
    }
}
//?}
