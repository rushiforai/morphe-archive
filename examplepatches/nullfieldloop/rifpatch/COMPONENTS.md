# Component & Dependency Inventory

This document tracks every runtime, Gradle plugin, direct library dependency, and CI container image used by **rifpatch** so components can be rapidly audited for CVEs and supply-chain advisories.

> **CI Enforcement:** `scripts/check_components.py` runs in GitHub Actions CI and in manual GitLab pipelines (`check-components`) and fails if `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `settings.gradle.kts`, or `.gitlab-ci.yml` drift from this file.

## Build Toolchains & Plugins

| Component | Version | Source |
|---|---|---|
| `gradle` | `9.4.1` | `gradle/wrapper/gradle-wrapper.properties` |
| `app.morphe.patches` | `2.1.1` | `settings.gradle.kts` |
| `com.google.devtools.ksp` | `2.3.6` | `gradle/libs.versions.toml` |
| `morphe-patcher` | `2.4.0` | `gradle/libs.versions.toml` |
| `smali` | `5eaff5a2c9` | `gradle/libs.versions.toml` |

## Direct Library Dependencies (`gradle/libs.versions.toml`)

| Module | Version | Notes |
|---|---|---|
| `app.morphe:morphe-patches-library` | `2.2.0` | Morphe patches core library |
| `app.morphe:morphe-extensions-library` | `2.2.0` | Morphe extensions runtime library |
| `androidx.annotation:annotation` | `1.10.0` | AndroidX annotations |
| `androidx.preference:preference` | `1.2.1` | AndroidX preference UI |
| `androidx.room:room-runtime` | `2.8.4` | Room SQLite runtime |
| `androidx.room:room-compiler` | `2.8.4` | Room KSP annotation processor |
| `com.android.tools:desugar_jdk_libs` | `2.1.5` | Java 8+ API desugaring |
| `com.android.tools:r8` | `9.1.31` | R8 vendoring |
| `com.fasterxml.jackson.core:jackson-databind` | `2.6.0` | Pinned for RIF 5.6.22 JVM/Android compatibility |
| `com.google.android.material:material` | `1.13.0` | Material Components for Android |
| `com.google.guava:guava` | `33.6.0-jre` | Guava (JRE) |
| `com.google.guava:guava` | `33.6.0-android` | Guava (Android) |
| `com.google.re2j:re2j` | `1.8` | Linear-time regex engine |
| `com.pierfrancescosoffritti.androidyoutubeplayer:core` | `13.1.0` | Embedded YouTube player |
| `com.squareup.okhttp3:okhttp` | `5.3.2` | OkHttp client |
| `com.squareup.okhttp3:okhttp-jvm` | `5.0.0-alpha.11` | OkHttp JVM transport |

## CI Container Images (`.gitlab-ci.yml`)

| Image | Usage |
|---|---|
| `python:3.12-alpine` | `check-components` inventory drift check |
| `aquasec/trivy:latest` | `vulnerability-scan` CVE & dependency scanner |
| `eclipse-temurin:17-jdk` | `build-and-verify` Gradle & Android SDK build |
| `registry.gitlab.com/gitlab-org/release-cli:latest` | `gitlab-release` creates the GitLab Release (triggered by `release.yml`) |

## Local Vulnerability Audit

```bash
python3 scripts/check_components.py
trivy fs --scanners vuln --severity MEDIUM,HIGH,CRITICAL .
```
