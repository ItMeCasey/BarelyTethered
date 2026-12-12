plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.15.5"
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/fabric/src/main/java"),
            rootProject.file("shared/fabric_1_21_1/src/main/java"),
            rootProject.file("shared/v1_21_1/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/fabric/src/main/resources"),
            rootProject.file("shared/v1_21_1/src/main/resources")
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
    minecraft("com.mojang:minecraft:1.21.1")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("mc_1_21_1_fabric_api")}")
    include(modImplementation("teamreborn:energy:${property("energy_version_1_21")}")!!)
}
