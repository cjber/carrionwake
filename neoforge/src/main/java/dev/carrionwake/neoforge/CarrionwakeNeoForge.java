package dev.carrionwake.neoforge;

import dev.carrionwake.Carrionwake;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Carrionwake.MOD_ID)
public final class CarrionwakeNeoForge {
    public CarrionwakeNeoForge(IEventBus modBus) {
        Carrionwake.init(new NeoForgePlatform(modBus));
        //? if >=26.1 {
        /*if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) {
            NeoForgeClientEvents.initRenderers(modBus);
        }
        *///?}
    }
}
