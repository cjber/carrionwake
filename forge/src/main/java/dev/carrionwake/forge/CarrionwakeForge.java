package dev.carrionwake.forge;

import dev.carrionwake.Carrionwake;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Carrionwake.MOD_ID)
@SuppressWarnings("removal")
public final class CarrionwakeForge {
    public CarrionwakeForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Carrionwake.init(new ForgePlatform(modBus));
    }
}
