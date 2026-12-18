package dev.carrionwake.gametest.forge;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("carrionwake_gametest")
@SuppressWarnings("removal")
public final class CarrionwakeForgeGameTests {
    public CarrionwakeForgeGameTests() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onRegisterGameTests);
    }

    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        event.register(ForgeGameTests.class);
    }
}
