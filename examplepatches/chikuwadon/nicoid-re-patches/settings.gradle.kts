rootProject.name = "nicoid-re-patches"

pluginManagement {
    providers.gradleProperty("nicoidUpstreamRoot").orNull?.let {
        includeBuild(file("$it/morphe-patches-gradle-plugin-2.3.1"))
    }
    repositories {
        mavenCentral()
        gradlePluginPortal()
        google()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Latest stable Android Gradle plugin compatible with the Gradle 9.9.x series.
        classpath("com.android.tools.build:gradle:9.5.3")
        // CodeQL 2.27.7 rejects Kotlin >= 2.4.30. Match the Morphe plugin.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")

        // Security updates for AGP / Morphe buildscript transitive dependencies.
        // Constrain resolved versions instead of adding unused buildscript APIs.
        // Keep Bouncy Castle provider, PKIX and utility modules aligned.
        constraints {
            classpath("org.bouncycastle:bcprov-jdk18on:1.87")
            classpath("org.bouncycastle:bcpkix-jdk18on:1.87")
            classpath("org.bouncycastle:bcutil-jdk18on:1.87")
            classpath("com.google.guava:guava:33.8.0-jre")
            classpath("org.apache.commons:commons-lang3:3.22.0")
            classpath("org.apache.httpcomponents:httpclient:4.5.14")
            // Buildscript dependency constraints; major upgrades require binary linkage and build compatibility checks.
            // Normal constraints preserve owning plugin resolution; never force a runtime version.
            classpath("com.google.auto.value:auto-value-annotations:1.11.1")
            classpath("com.google.code.gson:gson:2.15.0")
            classpath("com.google.errorprone:error_prone_annotations:2.54.0")
            classpath("com.google.jimfs:jimfs:1.3.2")
            // AGP host architecture checks only; leave Gradle distribution and Android payload untouched.
            classpath("net.java.dev.jna:jna:5.19.1")
            classpath("net.java.dev.jna:jna-platform:5.19.1")
            classpath("com.google.protobuf:protobuf-java:4.37.1")
            classpath("com.google.protobuf:protobuf-java-util:4.37.1")
            classpath("com.squareup:javawriter:2.5.1")
            classpath("commons-codec:commons-codec:1.23.0")
            classpath("commons-io:commons-io:2.22.0")
            classpath("commons-logging:commons-logging:1.4.0")
            classpath("org.apache.commons:commons-compress:1.28.0")
            classpath("org.apache.httpcomponents:httpmime:4.5.14")
            classpath("org.ow2.asm:asm:9.11.1")
            classpath("org.ow2.asm:asm-analysis:9.11.1")
            classpath("org.ow2.asm:asm-commons:9.11.1")
            classpath("org.ow2.asm:asm-tree:9.11.1")
            classpath("org.ow2.asm:asm-util:9.11.1")
            classpath("org.slf4j:slf4j-api:2.0.20")
            classpath("org.bitbucket.b_c:jose4j:0.9.7")
            classpath("org.jdom:jdom2:2.0.6.1")
            classpath("org.junit:junit-bom:6.1.3")
            classpath("org.junit.platform:junit-platform-commons:6.1.3")
            classpath("org.junit.platform:junit-platform-engine:6.1.3")
            classpath("org.junit.platform:junit-platform-launcher:6.1.3")
        }
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

// Apply dependency security upgrades to all project and plugin classpaths,
// not only the settings script and the :patches project. The Gradle graph
// submission resolves extension and tooling configurations independently.
val securityBuildDeps = mapOf(
    "org.antlr:antlr" to "3.5.3",
    "org.antlr:antlr-runtime" to "3.5.3",
    "org.bouncycastle:bcprov-jdk18on" to "1.87",
    "org.bouncycastle:bcpkix-jdk18on" to "1.87",
    "org.bouncycastle:bcutil-jdk18on" to "1.87",
    "com.google.guava:guava" to "33.8.0-jre",
    "org.apache.commons:commons-lang3" to "3.22.0",
    "org.apache.httpcomponents:httpclient" to "4.5.14",
    "org.bitbucket.b_c:jose4j" to "0.9.7",
    "org.jdom:jdom2" to "2.0.6.1",
    "org.junit:junit-bom" to "6.1.3",
    "org.junit.platform:junit-platform-commons" to "6.1.3",
    "org.junit.platform:junit-platform-engine" to "6.1.3",
    "org.junit.platform:junit-platform-launcher" to "6.1.3"
)
gradle.beforeProject {
    val targets = securityBuildDeps
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            targets["${requested.group}:${requested.name}"]?.let { useVersion(it) }
        }
    }
    buildscript.configurations.configureEach {
        resolutionStrategy.eachDependency {
            targets["${requested.group}:${requested.name}"]?.let { useVersion(it) }
        }
    }
}

providers.gradleProperty("nicoidUpstreamRoot").orNull?.let {
    includeBuild(file("$it/morphe-patcher-2.9.2")) {
        dependencySubstitution { substitute(module("io.github.morpheapp:morphe-patcher")).using(project(":")) }
    }
}
