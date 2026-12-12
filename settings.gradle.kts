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

include("core")
include("compat-stubs-121")
include("compat-stubs-26")
include("versions:fabric-1_21_1")
include("versions:fabric-26_1_2")
include("versions:fabric-26_2")
include("versions:fabric-26_3")
include("versions:fabric-26_4")
include("versions:neoforge-1_21_1")
include("versions:neoforge-26_1_2")
include("versions:neoforge-26_2")
include("versions:neoforge-26_3")
include("versions:neoforge-26_4")
include("versions:forge-1_21_1")
include("versions:forge-26_1_2")
include("versions:forge-26_2")
include("versions:forge-26_3")
include("versions:forge-26_4")
