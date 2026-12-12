plugins {
    id("net.minecraftforge.gradle") version "7.0.42"
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/forge/src/main/java"),
            rootProject.file("shared/forge_26_1_3/src/main/java"),
            rootProject.file("shared/v26_x/src/main/java"),
            rootProject.file("shared/v26_2_plus/src/main/java"),
            rootProject.file("shared/v26_1_3/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/forge/src/main/resources"),
            rootProject.file("shared/v26_x/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${property("mc_26_3_forge")}"))
}

