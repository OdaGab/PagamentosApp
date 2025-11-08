pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // CERTIFIQUE-SE DE QUE ESTA LINHA ESTEJA AQUI:
        mavenCentral()
        // Se você usa outras bibliotecas de fontes diferentes, como Jitpack, elas estariam aqui
        // ex: jitpack()
    }
}
rootProject.name = "Pagamentos"
include(":app")
