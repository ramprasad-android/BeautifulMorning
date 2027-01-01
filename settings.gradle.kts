pluginManagement {
    includeBuild("build-logic")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "BeautifulMorning"
include(":app", ":core:sensors", ":core:ads")

include(":core:model", ":core:designsystem", ":data:alarm", ":feature:home", ":feature:ring")
