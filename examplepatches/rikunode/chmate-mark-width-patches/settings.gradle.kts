pluginManagement {
    includeBuild("build-logic/morphe-patches-gradle-plugin")
    repositories { gradlePluginPortal(); google(); maven("https://jitpack.io") }
}
plugins { id("app.morphe.patches") version "1.3.3" }
rootProject.name = "haiagaru-additional-patches"
includeBuild("build-logic/morphe-patcher")
settings { extensions { defaultNamespace = "app.markerwidth.extension"; proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString()) } }
