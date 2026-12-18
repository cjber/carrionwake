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
val neoforgeVersion = common.property("neoforge_loader")

version = property("version") as String
group = property("group") as String
base {
    archivesName.set("$modId-neoforge")
}

architectury {
    platformSetupLoomIde()
    neoForge()
}

repositories {
    maven("https://maven.neoforged.net/releases/")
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
    get("developmentNeoForge").extendsFrom(commonBundle)
}

val commonJar = common.tasks.named<Jar>("jar").flatMap { it.archiveFile }
val commonTransform = common.tasks.named("transformProductionNeoForge").map { it.outputs.files }

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    "neoForge"("net.neoforged:neoforge:$neoforgeVersion")
}

dependencies.add("commonBundle", files(commonJar))
dependencies.add("shadowBundle", files(commonTransform))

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

tasks.processResources {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("META-INF/neoforge.mods.toml") {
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
    into(rootProject.layout.buildDirectory.dir("libs/${project.version}/neoforge"))
    dependsOn("build")
}
