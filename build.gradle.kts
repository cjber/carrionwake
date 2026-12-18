plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
}

val minecraft: String = stonecutter.current.version
val modId = property("mod_id") as String
val javaVersion = property("java_version").toString().toInt()

version = property("version") as String
group = property("group") as String
base {
    archivesName.set("$modId-common")
}

val loaders = if (minecraft == "1.20.1") listOf("fabric", "forge") else listOf("fabric", "neoforge")
architectury {
    common(loaders)
}

sourceSets {
    main {
        val variant = rootProject.file("src/main/resources-$minecraft")
        if (variant.isDirectory) {
            resources.srcDir(variant)
        }
    }
    create("gametest") {
        compileClasspath += sourceSets["main"].output + configurations.compileClasspath.get()
        runtimeClasspath += output + compileClasspath + configurations.runtimeClasspath.get()
    }
}

// 1.20.1 reads plural data directories and later versions the singular ones; ship only the set the cell reads.
tasks.processResources {
    val legacy = listOf("advancements", "loot_tables", "recipes", "tags/entity_types")
    val current = listOf("advancement", "loot_table", "recipe", "tags/entity_type")
    exclude((if (minecraft == "1.20.1") current else legacy).map { "data/carrionwake/$it/**" })
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")

    testImplementation("com.google.code.gson:gson:2.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")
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

tasks.test {
    useJUnitPlatform()
    workingDir = rootProject.projectDir
}

tasks.jar {
    from(rootProject.file("LICENSE")) { rename { "$it-$modId" } }
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

