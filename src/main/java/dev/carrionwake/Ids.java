package dev.carrionwake;

import net.minecraft.resources.ResourceLocation;

/** Namespaced ids, with the constructor difference between game versions in one place. */
public final class Ids {
    private Ids() {
    }

    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation of(String path) {
        return of(Carrionwake.MOD_ID, path);
    }
}
