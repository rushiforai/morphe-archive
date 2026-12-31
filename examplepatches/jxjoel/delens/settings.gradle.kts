rootProject.name = "lens-enhanced"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        google()
    }
}

buildscript {
    // Keep the Android plugin's transitive dependencies on patched versions.
    dependencies {
        constraints {
            for (module in listOf("bcprov", "bcutil", "bcpkix")) {
                classpath("org.bouncycastle:$module-jdk18on:1.86")
            }
            classpath("org.apache.commons:commons-lang3:3.18.0")
            classpath("org.bitbucket.b_c:jose4j:0.9.6")
            classpath("org.jdom:jdom2:2.0.6.1")
        }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
