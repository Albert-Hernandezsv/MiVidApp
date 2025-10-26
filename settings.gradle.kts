pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // <- importante para resolver el plugin
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MIVIDAPP"
include(":app")
