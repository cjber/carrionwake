plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
    id("com.gradleup.shadow")
}

val minecraft: String = stonecutter.current.version
val modId = property("mod_id") as String
val common: Project = requireNotNull(stonecutter.node.sibling("")?.project) {
    "No common project for $project"
}
val javaVersion = common.property("java_version").toString().toInt()
val forgeVersion = common.property("forge_loader")

version = property("version") as String
group = property("group") as String
base {
    archivesName.set("$modId-forge")
}

architectury {
    platformSetupLoomIde()
    forge()
}

// mixin-patched is only hosted by Architectury's repo; keep Maven Central from being queried for it.
repositories.withType<MavenArtifactRepository>().configureEach {
    if (url.host == "repo.maven.apache.org") content { excludeModule("dev.architectury", "mixin-patched") }
}

val commonBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}
val shadowBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

configurations {
    compileClasspath.get().extendsFrom(commonBundle)
    runtimeClasspath.get().extendsFrom(commonBundle)
    get("developmentForge").extendsFrom(commonBundle)
}

val commonJar = common.tasks.named<Jar>("jar").flatMap { it.archiveFile }
val commonTransform = common.tasks.named("transformProductionForge").map { it.outputs.files }

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    "forge"("net.minecraftforge:forge:$minecraft-$forgeVersion")
}

// Forge's POMs declare floating versions, so Gradle fetches maven-metadata.xml even from a restored cache.
dependencies.components {
    for (module in listOf("net.minecraftforge:accesstransformers", "net.minecraftforge:unsafe")) {
        withModule(module) {
            allVariants {
                withDependencies {
                    filter { it.group == "org.apache.logging.log4j" && it.name in listOf("log4j-api", "log4j-core") }
                        .forEach { it.version { require("2.11.2") } }
                }
            }
        }
    }
    withModule("net.minecraftforge:eventbus") {
        allVariants {
            withDependencies {
                filter { it.group == "net.jodah" && it.name == "typetools" }.forEach { it.version { require("0.6.3") } }
                filter { it.group == "cpw.mods" && it.name == "modlauncher" }.forEach { it.version { require("10.0.9") } }
            }
        }
    }
}

dependencies.add("commonBundle", files(commonJar))
dependencies.add("shadowBundle", files(commonTransform))

val commonGametest = if (stonecutter.current.isActive) {
    rootProject.file("src/gametest")
} else {
    common.layout.buildDirectory.dir("generated/stonecutter/gametest").get().asFile
}
val gametestSourceSet = sourceSets.create("gametest") {
    java.srcDir(commonGametest.resolve("java"))
    resources.srcDir(commonGametest.resolve("resources"))
    compileClasspath += sourceSets["main"].output + configurations.compileClasspath.get()
    runtimeClasspath += output + sourceSets["main"].output + compileClasspath + configurations.runtimeClasspath.get()
}
if (!stonecutter.current.isActive) {
    tasks.named("compileGametestJava") { dependsOn(common.tasks.named("stonecutterGenerateGametest")) }
    tasks.named("processGametestResources") { dependsOn(common.tasks.named("stonecutterGenerateGametest")) }
}


java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-classfile,-processing", "-Werror"))
}

loom {
    forge {
        mixinConfigs("carrionwake.mixins.json")
    }
    runs {
        create("gameTest") {
            forgeTemplate("gameTestServer")
            getRuntimeEnvironment().set("gametestserver")
            getSourceSet().set("gametest")
            getRunDirectory().set(layout.buildDirectory.dir("run/gametest"))
            mods {
                create("main") {
                    sourceSet("main")
                }
                create("carrionwake_gametest") {
                    sourceSet(gametestSourceSet)
                }
            }
        }
    }
}


tasks.withType<JavaExec>().configureEach {
    if (name == "runGameTest") {
        javaLauncher.set(javaToolchains.launcherFor {
            languageVersion.set(org.gradle.jvm.toolchain.JavaLanguageVersion.of(17))
        })
        doFirst {
            val eula = layout.buildDirectory.file("run/gametest/eula.txt").get().asFile
            eula.parentFile.mkdirs()
            eula.writeText("eula=true\n")
        }
    }
}
tasks.processResources {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("META-INF/mods.toml") {
        expand(
            "version" to version,
            "id" to modId,
            "name" to "Carrionwake",
        )
    }
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier.set("dev-shadow")
    exclude("architectury.common.json", "fabric.mod.json")
}

tasks.jar {
    archiveClassifier.set("dev")
}

tasks.remapJar {
    input.set(tasks.shadowJar.flatMap { it.archiveFile })
    archiveClassifier.set(null as String?)
    dependsOn(tasks.shadowJar)
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

tasks.register<Copy>("buildAndCollect") {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
    from(tasks.remapJar.flatMap { it.archiveFile }, tasks.remapSourcesJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs/${project.version}/forge"))
    dependsOn("build")
}
