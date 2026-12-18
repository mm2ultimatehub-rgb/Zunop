pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
        mavenCentral()
        google()
        maven("https://jitpack.io")
        maven {
            name = "githubPackages"
            // A repository must be specified for some reason. "registry" is a dummy.
            url = uri("https://maven.pkg.github.com/revanced/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR").orEmpty()
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN").orEmpty()
            }
        }
    }
}

rootProject.name = "zunop"
include(":app", ":api", ":downloaders")
project(":downloaders").projectDir = file("downloaders")
