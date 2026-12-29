pluginManagement { repositories { gradlePluginPortal(); mavenCentral(); google() } }
dependencyResolutionManagement { repositories { mavenCentral(); google() } }
rootProject.name = "swiftkey-reborn-patches"
include(":patches", ":extensions:swiftkey", ":catalog")
