rootProject.name = "gboardplus-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

include(":patches", ":extensions:extension", ":tools")
