plugins {
    id("dev.kikugie.stonecutter")
    id("dev.architectury.loom") version "1.17.495" apply false
    id("dev.architectury.loom-no-remap") version "1.17.495" apply false
    id("architectury-plugin") version "3.5.170" apply false
    id("com.gradleup.shadow") version "9.6.1" apply false
}

stonecutter active "1.20.1" /* [SC] DO NOT EDIT */

stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
            replace("net.minecraft.world.entity.monster.Zombie", "net.minecraft.world.entity.monster.zombie.Zombie")
            replace("net.minecraft.world.entity.animal.horse.AbstractHorse",
                    "net.minecraft.world.entity.animal.equine.AbstractHorse")
        }
        string(current.parsed >= "26.1") {
            replace("net.minecraft.client.renderer.state.CameraRenderState",
                    "net.minecraft.client.renderer.state.level.CameraRenderState")
            replace("RenderTypes::entityCutoutNoCull", "RenderTypes::entityCutout")
            replace("RenderTypes.eyes(state.skin.eyes()), 0xF00000, OverlayTexture.NO_OVERLAY, -1, null);",
                    "RenderTypes.eyes(state.skin.eyes()), 0xF00000, OverlayTexture.NO_OVERLAY, -1);")
        }
    }
}
