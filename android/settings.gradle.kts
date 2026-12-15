pluginManagement {
    repositories {
        google()
        // Réplica oficial de Google de Maven Central: evita los límites de descarga (HTTP 429) de repo.maven.apache.org.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Réplica oficial de Google de Maven Central: evita los límites de descarga (HTTP 429) de repo.maven.apache.org.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "BluePixelStudio"
include(":engine", ":app")
