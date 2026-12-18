package dev.carrionwake.fabric;

import dev.carrionwake.Carrionwake;
import net.fabricmc.api.ModInitializer;

public final class CarrionwakeFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Carrionwake.init(new FabricPlatform());
    }
}
