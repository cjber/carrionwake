package dev.carrionwake;

public final class CarrionwakeClient {
    private CarrionwakeClient() {
    }

    public static void init(CarrionClientPlatform platform) {
        platform.registerRenderer(Carrionwake.CORPSE_REF, CorpseRenderer::new);
        platform.registerRenderer(Carrionwake.FERAL_REF, FeralRenderer::new);
        for (FeralSkin skin : FeralSkin.values()) {
            platform.registerModelLayer(skin.layer(), () -> FeralModels.of(skin));
        }
    }
}
