rootProject.name = "hyzor-morphe-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

// Security floors for libraries that the Morphe and Android Gradle plugins pull in: Bouncy Castle
// (GHSA-9pwp-9qqc-pr26, GHSA-574f-3g2m-x479), Guava, jose4j, JDOM, Commons Lang and
// HttpClient. Keep in step with build.gradle.kts, and drop each one once the plugins resolve that version or later themselves.
buildscript {
    dependencies {
        constraints {
            listOf("bcprov", "bcpkix", "bcutil").forEach {
                classpath("org.bouncycastle:$it-jdk18on:1.85")
            }
            classpath("com.google.guava:guava:33.7.2-jre")
            classpath("org.bitbucket.b_c:jose4j:0.9.6")
            classpath("org.jdom:jdom2:2.0.6.1")
            classpath("org.apache.commons:commons-lang3:3.18.0")
            classpath("org.apache.httpcomponents:httpclient:4.5.13")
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
