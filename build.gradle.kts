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

architectury {
    common(listOf("fabric"))
}

sourceSets {
    main {
        // The client renderer lives with the shared code until the loader split.
        java.srcDir("src/client/java")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings("net.fabricmc:yarn:$minecraft+build.${property("yarn_build")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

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
}

tasks.jar {
    from(rootProject.file("LICENSE")) { rename { "$it-$modId" } }
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

