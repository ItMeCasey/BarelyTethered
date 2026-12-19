pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
        }
        maven {
            name = "NeoForged"
            url = uri("https://maven.neoforged.net/releases")
        }
        maven {
            name = "MinecraftForge"
            url = uri("https://maven.minecraftforge.net/")
        }
    }
}

rootProject.name = "BarelyTethered"

val onlyTarget = providers.gradleProperty("target").orNull
fun includeVersion(name: String) {
    if (onlyTarget == null || onlyTarget == name) include("versions:$name")
}

include("core")
include("compat-stubs-121")
include("compat-stubs-26")
includeVersion("fabric-1_21_1")
includeVersion("fabric-26_1_2")
includeVersion("fabric-26_2")
includeVersion("fabric-26_3")
includeVersion("fabric-26_4")
includeVersion("neoforge-1_21_1")
includeVersion("neoforge-26_1_2")
includeVersion("neoforge-26_2")
includeVersion("neoforge-26_3")
includeVersion("neoforge-26_4")
includeVersion("forge-1_21_1")
includeVersion("forge-26_1_2")
includeVersion("forge-26_2")
includeVersion("forge-26_3")
includeVersion("forge-26_4")
