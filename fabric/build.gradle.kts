import org.gradle.jvm.tasks.Jar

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
val fabricApiVersion = common.property("fabric_api_version")

version = property("version") as String
group = property("group") as String
base {
    archivesName.set("$modId-fabric")
}

architectury {
    platformSetupLoomIde()
    fabric()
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
    get("developmentFabric").extendsFrom(commonBundle)
}

val commonJar = common.tasks.named<Jar>("jar").flatMap { it.archiveFile }
val commonTransform = common.tasks.named("transformProductionFabric").map { it.outputs.files }

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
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

loom {
    mods {
        create("carrionwake") {
            sourceSet("main")
        }
        create("carrionwake_gametest") {
            sourceSet("gametest")
        }
    }
    runs {
        create("gameTest") {
            server()
            getSourceSet().set("gametest")
            getRunDirectory().set(layout.buildDirectory.dir("run/gametest"))
            getSystemProperties().put("fabric-api.gametest", "")
            getSystemProperties().put("fabric-api.gametest.report-file",
                    layout.buildDirectory.file("reports/gametest.xml").get().asFile.absolutePath)
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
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


if (minecraft == "1.21.1") {
    val capture = sourceSets.create("capture") {
        compileClasspath += sourceSets["main"].output + configurations.compileClasspath.get()
        runtimeClasspath += output + sourceSets["main"].output + compileClasspath + configurations.runtimeClasspath.get()
    }
    loom {
        mods {
            create("carrionwake_capture") {
                sourceSet(capture)
            }
        }
        runs {
            create("captureClient") {
                client()
                getSourceSet().set("capture")
                getRunDirectory().set(rootProject.file("run"))
            }
        }
    }
}

tasks.processResources {
    val version = project.version.toString()
    val modName = "Carrionwake"
    inputs.property("version", version)
    filesMatching("fabric.mod.json") {
        expand(
            "version" to version,
            "name" to modName,
            "minecraft" to minecraft,
        )
    }
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier.set("dev-shadow")
    exclude("architectury.common.json")
}

tasks.jar {
    archiveClassifier.set("dev")
}

tasks.remapJar {
    injectAccessWidener.set(false)
    input.set(tasks.shadowJar.flatMap { it.archiveFile })
    archiveClassifier.set(null as String?)
    dependsOn(tasks.shadowJar)
}


tasks.withType<JavaExec>().configureEach {
    if (name == "runGameTest") {
        doFirst {
            val eula = layout.buildDirectory.file("run/gametest/eula.txt").get().asFile
            eula.parentFile.mkdirs()
            eula.writeText("eula=true\n")
        }
    }
}
tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

tasks.register<Copy>("buildAndCollect") {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
    from(tasks.remapJar.flatMap { it.archiveFile }, tasks.remapSourcesJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs/${project.version}/fabric"))
    dependsOn("build")
}
