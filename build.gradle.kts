plugins {
    java
}

allprojects {
    group = property("mod_group") as String
    version = property("mod_version") as String

    repositories {
        maven { url = rootProject.file(".gradle/mavenizer/repo").toURI() }
        mavenCentral()
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.neoforged.net/releases") }
        maven { url = uri("https://maven.minecraftforge.net/") }
        maven {
            url = uri("https://libraries.minecraft.net/")
            metadataSources { artifact() }
        }
    }
}

subprojects {
    apply(plugin = "java")

    val defaultJavaVersion = (project.property("java_version") as String).toInt()
    val targetJavaVersion = when {
        project.name.contains("26_") -> 25
        else -> defaultJavaVersion
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))
        }
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(targetJavaVersion)
    }

    if (project.path.startsWith(":versions:")) {
        configurations.configureEach {
            exclude(group = "org.lwjgl", module = "lwjgl-bom")
        }
        dependencies {
            add("compileOnly", project(":compat-stubs-121"))
        }
    }
}

val modVersionStr = property("mod_version") as String

val combinedFabricModJson = tasks.register("combinedFabricModJson") {
    val source = file("shared/fabric/src/main/resources/fabric.mod.json")
    val output = layout.buildDirectory.file("combined-fabric/fabric.mod.json")
    val nested = listOf("energy_version_1_21", "energy_version_26").map { "META-INF/jars/energy-${rootProject.property(it)}.jar" }
    val version = modVersionStr
    inputs.file(source)
    inputs.property("nested", nested)
    inputs.property("version", version)
    outputs.file(output)
    doLast {
        @Suppress("UNCHECKED_CAST")
        val json = groovy.json.JsonSlurper().parseText(source.readText().replace("\${version}", version)) as MutableMap<String, Any>
        json["jars"] = nested.map { mapOf("file" to it) }
        output.get().asFile.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(json)))
    }
}

tasks.register<Jar>("buildCombinedFabricJar") {
    group = "build"
    description = "Builds a single combined Fabric JAR for Minecraft 1.21.1 - 26.4."
    archiveBaseName.set("BarelyTethered-fabric-1.21.1-26.4")
    archiveVersion.set(modVersionStr)
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    dependsOn(
        ":core:jar",
        ":versions:fabric-1_21_1:remapJar",
        ":versions:fabric-26_1_2:jar",
        ":versions:fabric-26_2:jar",
        ":versions:fabric-26_3:jar",
        ":versions:fabric-26_4:jar"
    )

    from(combinedFabricModJson)
    from(zipTree(project(":core").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:fabric-1_21_1").tasks.named("remapJar").map { (it as org.gradle.jvm.tasks.Jar).archiveFile.get() }))
    from(zipTree(project(":versions:fabric-26_1_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:fabric-26_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:fabric-26_3").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:fabric-26_4").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
}

tasks.register<Jar>("buildCombinedNeoForgeJar") {
    group = "build"
    description = "Builds a single combined NeoForge JAR for Minecraft 1.21.1 - 26.4."
    archiveBaseName.set("BarelyTethered-neoforge-1.21.1-26.4")
    archiveVersion.set(modVersionStr)
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    dependsOn(
        ":core:jar",
        ":versions:neoforge-1_21_1:jar",
        ":versions:neoforge-26_1_2:jar",
        ":versions:neoforge-26_2:jar",
        ":versions:neoforge-26_3:jar",
        ":versions:neoforge-26_4:jar"
    )

    from(zipTree(project(":core").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:neoforge-1_21_1").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:neoforge-26_1_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:neoforge-26_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:neoforge-26_3").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:neoforge-26_4").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
}

tasks.register<Jar>("buildCombinedForgeJar") {
    group = "build"
    description = "Builds a single combined Forge JAR for Minecraft 1.21.1 - 26.4."
    archiveBaseName.set("BarelyTethered-forge-1.21.1-26.4")
    archiveVersion.set(modVersionStr)
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    dependsOn(
        ":core:jar",
        ":versions:forge-1_21_1:jar",
        ":versions:forge-26_1_2:jar",
        ":versions:forge-26_2:jar",
        ":versions:forge-26_3:jar",
        ":versions:forge-26_4:jar"
    )

    from(zipTree(project(":core").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:forge-1_21_1").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:forge-26_1_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:forge-26_2").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:forge-26_3").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
    from(zipTree(project(":versions:forge-26_4").tasks.named<Jar>("jar").flatMap { it.archiveFile }))
}

tasks.register("buildCombinedJars") {
    group = "build"
    description = "Builds all 3 combined loader JARs (Fabric, NeoForge, Forge)."
    dependsOn("buildCombinedFabricJar", "buildCombinedNeoForgeJar", "buildCombinedForgeJar")
}
