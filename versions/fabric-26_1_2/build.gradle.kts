plugins {
    id("net.fabricmc.fabric-loom") version "1.20.1"
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/fabric/src/main/java"),
            rootProject.file("shared/fabric_26_1_3/src/main/java"),
            rootProject.file("shared/v26_x/src/main/java"),
            rootProject.file("shared/v26_1_2/src/main/java"),
            rootProject.file("shared/v26_1_3/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/fabric/src/main/resources"),
            rootProject.file("shared/v26_x/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

dependencies {
    minecraft("com.mojang:minecraft:26.1.2")
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("mc_26_1_2_fabric_api")}")
    include(implementation("teamreborn:energy:${property("energy_version_26")}")!!)
}

