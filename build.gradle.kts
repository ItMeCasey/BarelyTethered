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

extra["releaseName"] = "BarelyTethered"
apply(from = "gradle/release-jars.gradle")
