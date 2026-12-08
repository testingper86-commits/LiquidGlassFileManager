pluginManagement {
    repositories {
        google()
        // Regional Maven Central mirror reduces dependency on one rate-limited endpoint.
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "ToxiFiles"
include(":app", ":core", ":foundation")
