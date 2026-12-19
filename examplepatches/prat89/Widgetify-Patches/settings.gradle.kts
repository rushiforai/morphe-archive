pluginManagement {
    repositories { gradlePluginPortal(); google(); mavenCentral() }
}
// APK Builder <= 0.0.25 MPP detection marker (comment only): id("app.morphe.patches")
plugins { id("software.morphe.patches") version "2.3.1" }
rootProject.name = "WidgetifyPatches"
configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions { proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString()) }
}
