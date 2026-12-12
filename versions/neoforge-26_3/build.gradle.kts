plugins {
    id("net.neoforged.moddev") version "2.0.150"
}

neoForge {
    version = property("mc_26_3_neoforge") as String

    runs {
        create("client") {
            client()
            val smoke = System.getProperty("barelytethered.smokeExit")
            if (smoke != null) {
                systemProperty("barelytethered.smokeExit", smoke)
            }
            val showcase = System.getProperty("barelytethered.buildShowcase")
            if (showcase != null) {
                systemProperty("barelytethered.buildShowcase", showcase)
            }
            programArguments.addAll("--width", "1280", "--height", "720")
        }
    }

    mods {
        create("barelytethered") {
            sourceSet(sourceSets.main.get())
        }
    }
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/neoforge/src/main/java"),
            rootProject.file("shared/neoforge_26_1_3/src/main/java"),
            rootProject.file("shared/v26_x/src/main/java"),
            rootProject.file("shared/v26_2_plus/src/main/java"),
            rootProject.file("shared/neoforge_26_2_plus/src/main/java"),
            rootProject.file("shared/v26_1_3/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/neoforge/src/main/resources"),
            rootProject.file("shared/v26_x/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}

