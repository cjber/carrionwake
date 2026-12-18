package dev.carrionwake.fabric;

import dev.carrionwake.CarrionwakeClient;
import net.fabricmc.api.ClientModInitializer;

public final class CarrionwakeFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CarrionwakeClient.init(new FabricClientPlatform());
    }
}
