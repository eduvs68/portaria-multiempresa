pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "portaria-multiempresa"

include(
    "domain",
    "input",
    "output",
    "service",
    "usecases",
    "repository",
    "web",
    "authentication",
    "configuration",
    "application",
)
