plugins {
    id("dev.kikugie.stonecutter")
    id("dev.architectury.loom") version "1.17.495" apply false
    id("dev.architectury.loom-no-remap") version "1.17.495" apply false
    id("architectury-plugin") version "3.5.170" apply false
    id("com.gradleup.shadow") version "9.6.1" apply false
}

stonecutter active "1.20.1" /* [SC] DO NOT EDIT */

// Gradle queries every repository for each module, so Maven Central's 429 breaks artifacts hosted
// elsewhere. Route all project Central repositories, including Loom's exclusive LWJGL repository,
// through the Google mirror, and keep Fabric, Architectury and loader lookups off it.
val mirror = "https://maven-central.storage-download.googleapis.com/maven2/"
allprojects {
    repositories.withType<MavenArtifactRepository>().configureEach {
        if (name == "MavenCentralLWJGL" || url.host == "repo.maven.apache.org") setUrl(mirror)
        if (url.host == "maven-central.storage-download.googleapis.com") content {
            excludeGroup("net.fabricmc")
            excludeGroup("dev.architectury")
            excludeGroup("net.neoforged")
            excludeGroup("net.minecraftforge")
        }
    }
}

stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
            replace("net.minecraft.world.entity.monster.Zombie", "net.minecraft.world.entity.monster.zombie.Zombie")
            replace("net.minecraft.world.entity.animal.horse.AbstractHorse",
                    "net.minecraft.world.entity.animal.equine.AbstractHorse")
            replace("net.minecraft.world.entity.animal.horse.Horse",
                    "net.minecraft.world.entity.animal.equine.Horse")
            replace("net.minecraft.world.entity.animal.Cow", "net.minecraft.world.entity.animal.cow.Cow")
            replace("net.minecraft.world.entity.animal.Sheep", "net.minecraft.world.entity.animal.sheep.Sheep")
            replace("net.minecraft.world.entity.animal.Wolf", "net.minecraft.world.entity.animal.wolf.Wolf")
            replace("net.minecraft.world.entity.animal.Chicken", "net.minecraft.world.entity.animal.chicken.Chicken")
            replace("net.minecraft.world.entity.animal.Pig", "net.minecraft.world.entity.animal.pig.Pig")
        }
        string(current.parsed >= "26.1") {
            replace("net.minecraft.client.renderer.state.CameraRenderState",
                    "net.minecraft.client.renderer.state.level.CameraRenderState")
            replace("RenderTypes::entityCutoutNoCull", "RenderTypes::entityCutout")
            replace("RenderTypes.eyes(state.skin.eyes()), 0xF00000, OverlayTexture.NO_OVERLAY, -1, null);",
                    "RenderTypes.eyes(state.skin.eyes()), 0xF00000, OverlayTexture.NO_OVERLAY, -1);")
            replace("EntityType.SHEEP", "net.minecraft.world.entity.EntityTypes.SHEEP")
            replace("EntityType.COW", "net.minecraft.world.entity.EntityTypes.COW")
            replace("EntityType.HORSE", "net.minecraft.world.entity.EntityTypes.HORSE")
            replace("EntityType.WOLF", "net.minecraft.world.entity.EntityTypes.WOLF")
            replace("EntityType.CHICKEN", "net.minecraft.world.entity.EntityTypes.CHICKEN")
            replace("EntityType.PIG", "net.minecraft.world.entity.EntityTypes.PIG")
            replace("EntityType.IRON_GOLEM", "net.minecraft.world.entity.EntityTypes.IRON_GOLEM")
            replace("EntityType.MOOSHROOM", "net.minecraft.world.entity.EntityTypes.MOOSHROOM")
            replace("EntityType.CAMEL", "net.minecraft.world.entity.EntityTypes.CAMEL")
            replace("EntityType.PARROT", "net.minecraft.world.entity.EntityTypes.PARROT")
            replace("EntityType.POLAR_BEAR", "net.minecraft.world.entity.EntityTypes.POLAR_BEAR")
            replace("EntityType.PANDA", "net.minecraft.world.entity.EntityTypes.PANDA")
            replace("EntityType.BEE", "net.minecraft.world.entity.EntityTypes.BEE")
            replace("EntityType.AXOLOTL", "net.minecraft.world.entity.EntityTypes.AXOLOTL")
            replace("EntityType.FROG", "net.minecraft.world.entity.EntityTypes.FROG")
            replace("EntityType.TURTLE", "net.minecraft.world.entity.EntityTypes.TURTLE")
            replace("EntityType.STRIDER", "net.minecraft.world.entity.EntityTypes.STRIDER")
            replace("EntityType.SNIFFER", "net.minecraft.world.entity.EntityTypes.SNIFFER")
            replace("Items.WHITE_WOOL", "Items.WOOL.white()")
        }
    }
}
