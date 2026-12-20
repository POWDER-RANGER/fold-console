pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}
rootProject.name = "fold-console"
include(":core")
// The Android app needs an Android SDK. On machines without one (cloud agents,
// plain JVM boxes) run `FC_CORE_ONLY=1 ./gradlew :core:test` to build and test
// the pure-Kotlin logic alone.
if (System.getenv("FC_CORE_ONLY") == null) {
    include(":app")
} else {
    // Core-only mode skips the Android Gradle plugin entirely (it cannot be
    // resolved on machines that cannot reach Google's Maven repository).
    rootProject.buildFileName = "build-core.gradle.kts"
}
