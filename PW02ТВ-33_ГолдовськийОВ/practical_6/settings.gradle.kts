// Налаштування репозиторіїв для плагінів та залежностей
pluginManagement {
    repositories {
        google()             // репозиторій Google (Android Gradle Plugin, AndroidX)
        mavenCentral()       // центральний репозиторій Maven
        gradlePluginPortal() // портал Gradle-плагінів
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HydroPractical6"
include(":app")
