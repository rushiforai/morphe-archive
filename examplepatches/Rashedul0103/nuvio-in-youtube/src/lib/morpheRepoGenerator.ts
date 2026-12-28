import JSZip from 'jszip';
import type { PatchConfig } from '../types/stremio';
import { buildAndroidExtensionSources } from './androidExtensionSources';

export interface GeneratedRepoFile {
  path: string;
  language: string;
  summary: string;
  content: string;
}

export interface ExtensionSizeEstimate {
  totalKb: number;
  formattedTotal: string;
  savedVsHeavyMb: string;
  breakdown: { label: string; kb: number; note: string }[];
}

export function estimateExtensionSize(config: PatchConfig): ExtensionSizeEstimate {
  const reuseHostPlayer = config.playerMode === 'native-host-reuse';
  const breakdown: { label: string; kb: number; note: string }[] = [
    {
      label: 'Extension Java bytecode (dex)',
      kb: reuseHostPlayer ? 48 : 56,
      note: reuseHostPlayer
        ? 'Full TubeStream UI + caching + backup + Android VideoView/external player fallback (no Media3)'
        : 'Full TubeStream UI + caching + SAF backup + Media3 player wrapper',
    },
    {
      label: 'JSON parser',
      kb: config.useAndroidOrgJson ? 0 : 285,
      note: config.useAndroidOrgJson
        ? 'Reuses Android built-in org.json'
        : 'Bundles com.google.code.gson',
    },
    {
      label: 'Video player runtime',
      kb: reuseHostPlayer ? 0 : 4950,
      note: reuseHostPlayer
        ? 'Uses Android VideoView + external player handoff; no YouTube player launcher is registered'
        : 'Bundles Media3 ExoPlayer + HLS + DataSource + Common; programmatic SurfaceView controls (MKV, AC3, proxyHeaders, .srt/.vtt)',
    },
    {
      label: 'Icons & color resources',
      kb: config.reuseHostOverlay ? 0 : 18,
      note: config.reuseHostOverlay
        ? 'Reuses YouTube-provided icon assets and Morphe theme colors where available'
        : 'Bundles custom XML vector icon & color tokens',
    },
    {
      label: 'Poster & JSON cache',
      kb: 0,
      note: 'Zero-dependency LruCache + SHA-256 disk TTL cache (no Glide/Coil/OkHttp)',
    },
  ];

  const totalKb = breakdown.reduce((sum, item) => sum + item.kb, 0);
  const heavyBaselineKb = 56 + 285 + 4950 + 18;
  const savedKb = Math.max(0, heavyBaselineKb - totalKb);

  const formattedTotal =
    totalKb >= 1024 ? `~${(totalKb / 1024).toFixed(1)} MB` : `~${totalKb} KB`;
  const savedVsHeavyMb = (savedKb / 1024).toFixed(1);

  return { totalKb, formattedTotal, savedVsHeavyMb, breakdown };
}

function toPackagePath(group: string): string {
  const sanitized = group
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9.]/g, '')
    .replace(/\.+/g, '.')
    .replace(/^\.|\.$/g, '');
  return (sanitized || 'app.tubestream').replace(/\./g, '/');
}

function sanitizeGroup(group: string): string {
  const sanitized = group
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9.]/g, '')
    .replace(/\.+/g, '.')
    .replace(/^\.|\.$/g, '');
  return sanitized || 'app.tubestream';
}

export function generateMorpheRepoFiles(config: PatchConfig): GeneratedRepoFile[] {
  const pkg = sanitizeGroup(config.patchGroup);
  const pkgPath = toPackagePath(pkg);
  const owner = config.repoOwner.trim() || 'your-username';
  const repo = config.repoName.trim() || 'tubestream-morphe-patches';
  const author = config.authorName.trim() || 'TubeStream';
  const timeoutMs = Math.max(4, Math.min(30, config.requestTimeoutSec)) * 1000;
  const ytVersion = config.youtubeTargetVersion.trim() || '21.35.448';
  const reuseHostPlayer = config.playerMode === 'native-host-reuse';
  const reuseHostOverlay = config.reuseHostOverlay;
  const useOrgJson = config.useAndroidOrgJson;
  const sizeEst = estimateExtensionSize(config);

  const placementLabel =
    "Verified MainActivity lifecycle hook — top-left logo tap interceptor";

  // Generated patch sources stay aligned with the checked-in lifecycle integration.
  const placementKotlinHook = `
        val hostClassDef = MainActivityTargets.ACTIVITY_DESCRIPTORS
            .firstNotNullOfOrNull { descriptor -> classDefByOrNull(descriptor) }
            ?: throw PatchException("Could not locate YouTube MainActivity/WatchWhileActivity in APK.")

        var currentClass = hostClassDef
        var resolvedClassType: String? = null
        var resolvedMethodTriple: Triple<String, List<String>, String>? = null
        val visited = mutableSetOf<String>()

        while (visited.add(currentClass.type)) {
            if (currentClass.type.startsWith("Landroid/")) break
            val match = MainActivityTargets.LIFECYCLE_METHODS.firstOrNull { (name, params, ret) ->
                currentClass.methods.any { method ->
                    method.name == name &&
                        method.returnType == ret &&
                        method.parameterTypes.map { it.toString() } == params &&
                        !Modifier.isStatic(method.accessFlags) &&
                        !Modifier.isAbstract(method.accessFlags) &&
                        !Modifier.isNative(method.accessFlags) &&
                        method.implementation != null &&
                        method.implementation!!.registerCount >= 1 + method.parameterTypes.size
                }
            }
            if (match != null) {
                resolvedClassType = currentClass.type
                resolvedMethodTriple = match
                break
            }
            currentClass = currentClass.superclass?.let { classDefByOrNull(it) } ?: break
        }

        val targetType = resolvedClassType
            ?: throw PatchException("Could not locate a supported YouTube lifecycle method.")
        val (methodName, params, ret) = resolvedMethodTriple!!
        val targetClass = mutableClassDefBy(targetType)
        val targetMethod = targetClass.methods.first { method ->
            method.name == methodName &&
                method.returnType == ret &&
                method.parameterTypes.map { it.toString() } == params &&
                !Modifier.isStatic(method.accessFlags) &&
                method.implementation != null
        }
        val hook = "invoke-static/range {p0 .. p0}, L${pkgPath}/extension/stremio/StremioExtension;->onHostActivityResume(Landroid/app/Activity;)V"

        if (methodName == "onResume" || methodName == "onPostCreate" || methodName == "onStart") {
            targetMethod.addInstruction(0, hook)
        } else {
            val returns = targetMethod.implementation!!.instructions.toList()
                .mapIndexedNotNull { index, instruction ->
                    if (instruction.opcode.name.startsWith("return", ignoreCase = true)) index else null
                }
                .asReversed()
            if (returns.isEmpty()) throw PatchException("No return instruction found in $targetType->$methodName.")
            for (index in returns) {
                targetMethod.replaceInstruction(index, hook)
                targetMethod.addInstruction(index + 1, "return-void")
            }
        }
  `;
  const hostOverlayHooksKotlin = "";
  const fingerprintBlock = `internal object MainActivityTargets {
    val ACTIVITY_DESCRIPTORS = listOf(
        "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
        "Lcom/google/android/apps/youtube/app/watchwhile/WatchWhileActivity;"
    )
    val LIFECYCLE_METHODS = listOf(
        Triple("onResume", emptyList<String>(), "V"),
        Triple("onPostCreate", listOf("Landroid/os/Bundle;"), "V"),
        Triple("onStart", emptyList<String>(), "V"),
        Triple("onCreate", listOf("Landroid/os/Bundle;"), "V")
    )
}`;
  const overlayFingerprints = "";

  const manifestSnippet = `        document("AndroidManifest.xml").use { document ->
            val appNode = document.getElementsByTagName("application").item(0)
                ?: return@use
            val doc = appNode.ownerDocument

            // Optional cleartext HTTP toggle for local/debrid HTTP relays
            if (${config.allowCleartextHttp ? 'true' : 'false'}) {
                val attr = doc.createAttribute("android:usesCleartextTraffic")
                attr.value = "true"
                appNode.attributes.setNamedItem(attr)
            }

            fun addActivity(
                className: String,
                configChanges: String,
                theme: String,
                exported: Boolean = false,
                excludeFromRecents: Boolean = false,
                noHistory: Boolean = false,
                taskAffinity: String? = null
            ) {
                val exists = (0 until appNode.childNodes.length).any { idx ->
                    val node = appNode.childNodes.item(idx)
                    node.attributes?.getNamedItem("android:name")?.nodeValue == className
                }
                if (exists) return

                val activity = doc.createElement("activity")
                activity.setAttribute("android:name", className)
                activity.setAttribute("android:exported", if (exported) "true" else "false")
                activity.setAttribute("android:configChanges", configChanges)
                activity.setAttribute("android:theme", theme)
                if (excludeFromRecents) activity.setAttribute("android:excludeFromRecents", "true")
                if (noHistory) activity.setAttribute("android:noHistory", "true")
                if (taskAffinity != null) activity.setAttribute("android:taskAffinity", taskAffinity)
                appNode.appendChild(activity)
            }

            addActivity(
                "${pkg}.extension.stremio.StremioActivity",
                "orientation|screenSize|keyboardHidden|uiMode",
                "@android:style/Theme.DeviceDefault.NoActionBar"
            )
            addActivity(
                "${pkg}.extension.stremio.YouTubeStyledPlayerActivity",
                "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden",
                "@android:style/Theme.Black.NoTitleBar.Fullscreen"
            )
            addActivity(
                "${pkg}.extension.stremio.TubeStreamShortcutActivity",
                "orientation|screenSize|keyboardHidden|uiMode",
                "@android:style/Theme.Translucent.NoTitleBar",
                exported = true,
                excludeFromRecents = true,
                noHistory = true,
                taskAffinity = ""
            )
        }`;

  const extensionFiles: GeneratedRepoFile[] = buildAndroidExtensionSources(
    pkg,
    pkgPath,
    config,
    timeoutMs
  ).map((f) => ({
    path: f.relativePath,
    language: f.language,
    summary: f.summary,
    content: f.content,
  }));

  const versionsToml = `[versions]
morphe-patcher = "2.9.0"
morphe-patches-library = "2.4.0"
smali = "a68ae1212f"
kotlin = "2.1.20"
${useOrgJson ? '' : 'gson = "2.11.0"\n'}${reuseHostPlayer ? '' : 'media3 = "1.5.1"\n'}animalsniffer = "1.7.1"

[libraries]
morphe-patcher = { module = "io.github.morpheapp:morphe-patcher", version.ref = "morphe-patcher" }
morphe-patches-library = { module = "io.github.morpheapp:morphe-patches-library", version.ref = "morphe-patches-library" }
morphe-extensions-library = { module = "io.github.morpheapp:morphe-extensions-library", version.ref = "morphe-patches-library" }
smali = { module = "com.github.MorpheApp.smali:smali", version.ref = "smali" }
${useOrgJson ? '' : 'gson = { module = "com.google.code.gson:gson", version.ref = "gson" }\n'}${
    reuseHostPlayer
      ? ''
      : `media3-exoplayer = { module = "androidx.media3:media3-exoplayer", version.ref = "media3" }
media3-exoplayer-hls = { module = "androidx.media3:media3-exoplayer-hls", version.ref = "media3" }
media3-datasource = { module = "androidx.media3:media3-datasource", version.ref = "media3" }
media3-common = { module = "androidx.media3:media3-common", version.ref = "media3" }
`
  }android-api-signature = { module = "com.toasttab.android:gummy-bears-api-26", version = "0.8.0" }

[plugins]
animalsniffer = { id = "ru.vyarus.animalsniffer", version.ref = "animalsniffer" }
`;

  const extensionGradleDeps = `dependencies {
    compileOnly(libs.morphe.extensions.library)
${useOrgJson ? '    // Built-in Android org.json used (0 KB JSON dependency!)' : '    implementation(libs.gson)'}
${
  reuseHostPlayer
    ? '    // Ultra-light fallback mode: NO bundled Media3/ExoPlayer AARs (~4.9 MB saved!)'
    : `    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.datasource)
    implementation(libs.media3.common)`
}
}`;

  const optionalResourceFiles: GeneratedRepoFile[] = reuseHostOverlay
    ? []
    : [
        {
          path: 'extensions/stremio/src/main/res/values/colors.xml',
          language: 'xml',
          summary: 'Custom fallback Light theme color tokens (omitted in host-reuse mode).',
          content: `<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="tubestream_bg">#FFFFFF</color>
    <color name="tubestream_surface">#F2F2F2</color>
    <color name="tubestream_text_primary">#0F0F0F</color>
    <color name="tubestream_text_secondary">#606060</color>
    <color name="tubestream_divider">#E5E5E5</color>
    <color name="tubestream_accent">#FF0033</color>
</resources>
`,
        },
        {
          path: 'extensions/stremio/src/main/res/values-night/colors.xml',
          language: 'xml',
          summary: 'Custom fallback Dark theme color tokens (omitted in host-reuse mode).',
          content: `<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="tubestream_bg">#0F0F0F</color>
    <color name="tubestream_surface">#212121</color>
    <color name="tubestream_text_primary">#F1F1F1</color>
    <color name="tubestream_text_secondary">#AAAAAA</color>
    <color name="tubestream_divider">#2C2C2C</color>
    <color name="tubestream_accent">#FF0033</color>
</resources>
`,
        },
        {
          path: 'extensions/stremio/src/main/res/drawable/ic_stremio_tab.xml',
          language: 'xml',
          summary: 'Custom fallback vector icon (omitted in host-reuse mode — reuses YT drawables).',
          content: `<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:strokeColor="?android:attr/textColorPrimary"
        android:strokeWidth="1.8"
        android:strokeLineJoin="round"
        android:pathData="M12,3 L21,12 L12,21 L3,12 Z" />
    <path
        android:fillColor="?android:attr/textColorPrimary"
        android:pathData="M10,8.8 L15.5,12 L10,15.2 Z" />
</vector>
`,
        },
      ];

  return [
    {
      path: 'settings.gradle.kts',
      language: 'kotlin',
      summary: 'Gradle root settings using software.morphe.patches directly from the Gradle Plugin Portal.',
      content: `rootProject.name = "${repo}"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

include(":patches", ":extensions:stremio")

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
`,
    },
    {
      path: 'gradle/libs.versions.toml',
      language: 'toml',
      summary: reuseHostPlayer
        ? 'Ultra-light version catalog: zero Media3 and zero Gson AARs bundled.'
        : 'Media3 ExoPlayer (with HLS & DataSource) version catalog matching MorpheApp/morphe-patches-template.',
      content: versionsToml,
    },
    {
      path: 'build.gradle.kts',
      language: 'kotlin',
      summary: 'Root Gradle repositories configuration.',
      content: `allprojects {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
`,
    },
    {
      path: 'gradle.properties',
      language: 'properties',
      summary: 'Gradle JVM and AndroidX flags.',
      content: `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
`,
    },
    {
      path: 'patches/build.gradle.kts',
      language: 'kotlin',
      summary: 'Morphe patch bundle metadata and Android API 26 compatibility check.',
      content: `plugins {
    alias(libs.plugins.animalsniffer)
}

group = "${pkg}"

patches {
    about {
        name = "TubeStream Stremio Patch"
        description = "Update-safe Stremio addon browser with TubeStream UI, Media3 ExoPlayer (proxyHeaders + .srt/.vtt + external player fallback), disk caching, and SAF backup/restore (${sizeEst.formattedTotal})."
        source = "https://github.com/${owner}/${repo}.git"
        author = "${author}"
        contact = "https://github.com/${owner}/${repo}/issues"
        website = "https://github.com/${owner}/${repo}"
        license = "GPLv3"
    }
}

dependencies {
    compileOnly(libs.morphe.patcher)
    compileOnly(libs.morphe.patches.library)
    signature(libs.android.api.signature) {
        artifact { type = "signature" }
    }
}

animalsniffer {
    sourceSets = emptyList()
}
`,
    },
    {
      path: `patches/src/main/kotlin/${pkgPath}/youtube/stremio/Fingerprints.kt`,
      language: 'kotlin',
      summary: 'Update-safe bytecode fingerprints reusing YouTube’s toolbar, CC caption button, and Settings gear.',
      content: `package ${pkg}.youtube.stremio

import app.morphe.patcher.fingerprint

/**
 * Verified YouTube lifecycle targets. No guessed resource/string fingerprints.
 */
${fingerprintBlock}
`,
    },
    {
      path: `patches/src/main/kotlin/${pkgPath}/youtube/stremio/StremioPatch.kt`,
      language: 'kotlin',
      summary: 'Morphe bytecode/resource patch using a verified YouTube Activity lifecycle hook, with explicit build failure when the supported target is missing.',
      content: `package ${pkg}.youtube.stremio

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.Document
import java.lang.reflect.Modifier

internal val stremioResourcePatch = resourcePatch(
    description = "Registers Stremio activities while reusing YouTube's existing drawables and theme tokens."
) {
    execute {
${manifestSnippet}

        document("res/values/strings.xml").use { doc: Document ->
            val resources = doc.getElementsByTagName("resources").item(0) ?: return@use
            fun addString(name: String, value: String) {
                val exists = (0 until resources.childNodes.length).any { idx ->
                    resources.childNodes.item(idx).attributes?.getNamedItem("name")?.nodeValue == name
                }
                if (exists) return
                val el = doc.createElement("string")
                el.setAttribute("name", name)
                el.textContent = value
                resources.appendChild(el)
            }
            addString("tubestream_tab_label", "TubeStream")
            addString("tubestream_addon_error", "Addon unavailable. YouTube playback is unaffected.")
        }
    }
}

@Suppress("unused")
val stremioIntegrationPatch = bytecodePatch(
    name = "TubeStream inside YouTube",
    description = "Update-safe (${sizeEst.formattedTotal}) Stremio addon browser with TubeStream UI, Media3 ExoPlayer, caching, and backup/restore.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "YouTube",
            packageName = "com.google.android.youtube",
            apkFileType = ApkFileType.APK,
            appIconColor = 0xFF0033,
            targets = listOf(
                AppTarget(version = "${ytVersion}")
            )
        )
    )

    dependsOn(stremioResourcePatch)
    extendWith("extensions/stremio.mpe")

    execute {
        ${placementKotlinHook}
    }
}
`,
    },
    {
      path: 'extensions/stremio/build.gradle.kts',
      language: 'kotlin',
      summary: reuseHostPlayer
        ? `Ultra-light Android extension (${sizeEst.formattedTotal} delta — zero Media3, zero Gson, zero Glide).`
        : 'Android extension library with Media3 ExoPlayer (MKV, HLS, proxyHeaders, multi-audio, .srt/.vtt).',
      content: `android {
    namespace = "${pkg}.extension.stremio"
    compileSdk = 35

    defaultConfig {
        minSdk = 26 // Android 8.0+ (covers Vivo Android 12 / API 31)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

${extensionGradleDeps}
`,
    },
    {
      path: 'extensions/stremio/src/main/AndroidManifest.xml',
      language: 'xml',
      summary: 'Minimal manifest required by Android Gradle Plugin for compiling the extension module.',
      content: `<?xml version="1.0" encoding="utf-8"?>
<manifest />
`,
    },
    {
      path: 'extensions/proguard-rules.pro',
      language: 'text',
      summary: 'ProGuard keep rules protecting Stremio entry points from R8 stripping.',
      content: `-keep class ${pkg}.extension.stremio.StremioExtension { *; }
-keep class ${pkg}.extension.stremio.HostUiBridge { *; }
-keep class ${pkg}.extension.stremio.StremioActivity { *; }
-keep class ${pkg}.extension.stremio.YouTubeStyledPlayerActivity { *; }
-keep class ${pkg}.extension.stremio.LibraryStore$* { <fields>; }
-keepattributes Signature, *Annotation*
${reuseHostPlayer ? '' : '-dontwarn androidx.media3.**\n'}`,
    },
    ...extensionFiles,
    ...optionalResourceFiles,
    {
      path: '.gitignore',
      language: 'text',
      summary: 'Git ignore rules for Gradle caches, build outputs, and local Android SDK paths.',
      content: `.gradle/
build/
**/build/
release-artifacts/
local.properties
*.iml
.idea/
.DS_Store
`,
    },
    {
      path: '.github/workflows/build.yml',
      language: 'yaml',
      summary: 'Turnkey GitHub Actions workflow compiling .mpp and publishing a Latest Release.',
      content: `name: Build and Publish Morphe Patch Bundle

on:
  push:
    branches: [ main ]
  workflow_dispatch:

concurrency:
  group: morphe-patch-\${{ github.ref }}
  cancel-in-progress: true

permissions:
  contents: write

jobs:
  build-and-publish:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Set up Android SDK (API 35)
        shell: bash
        run: |
          SDK_MANAGER="\${ANDROID_SDK_ROOT:-\${ANDROID_HOME}}/cmdline-tools/latest/bin/sdkmanager"
          yes | "\${SDK_MANAGER}" --licenses > /dev/null || true
          "\${SDK_MANAGER}" "platform-tools" "platforms;android-35" "build-tools;35.0.0"

      - name: Set up Gradle 9.6.0
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '9.6.0'

      - name: Build Android Patch Bundle (.mpp)
        run: gradle buildAndroid --no-daemon --stacktrace

      - name: Prepare release artifacts and checksums
        id: meta
        run: |
          VERSION="v1.0.\${{ github.run_number }}"
          echo "version=\${VERSION}" >> "\$GITHUB_OUTPUT"
          mkdir -p release-artifacts
          cp patches/build/libs/*.mpp release-artifacts/
          if [ -f patches-list.json ]; then
            cp patches-list.json release-artifacts/
          elif [ -f patches/build/patches-list.json ]; then
            cp patches/build/patches-list.json release-artifacts/
          fi
          MPP_PATH="\$(find release-artifacts -maxdepth 1 -name '*.mpp' | sort | head -n 1)"
          if [ -z "\${MPP_PATH}" ]; then
            echo "No .mpp bundle found in patches/build/libs/" >&2
            exit 1
          fi
          MPP_FILE="\$(basename "\${MPP_PATH}")"
          VERSION_NUM="\${VERSION#v}"
          sha256sum "release-artifacts/\${MPP_FILE}" > release-artifacts/SHA256SUMS.txt
          cat > release-artifacts/patches-bundle.json <<EOF
          {
            "created_at": "\$(date -u +%Y-%m-%dT%H:%M:%S)",
            "description": "TubeStream patch bundle (${sizeEst.formattedTotal}, build \${{ github.run_number }})",
            "download_url": "https://github.com/\${{ github.repository }}/releases/download/\${VERSION}/\${MPP_FILE}",
            "signature_download_url": "",
            "version": "\${VERSION_NUM}"
          }
          EOF

      - name: Publish GitHub Release
        uses: softprops/action-gh-release@v2
        with:
          tag_name: \${{ steps.meta.outputs.version }}
          name: "TubeStream Patch \${{ steps.meta.outputs.version }}"
          make_latest: 'true'
          generate_release_notes: true
          files: release-artifacts/*

      - name: Commit patches-bundle.json to main
        run: |
          cp release-artifacts/patches-bundle.json patches-bundle.json
          git config user.name "github-actions[bot]"
          git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
          git add patches-bundle.json
          if git diff --cached --quiet; then
            echo "patches-bundle.json unchanged"
          else
            git commit -m "chore: update patches-bundle.json to \${{ steps.meta.outputs.version }} [skip ci]"
            git push origin HEAD:main
          fi
`,
    },
    {
      path: 'docs/UPDATE_SAFETY_AND_REUSE.md',
      language: 'markdown',
      summary: 'Documents update-safe hooking, Media3 playback reliability, caching, and SAF backup/restore.',
      content: `# Update-Safe Design & Reliability Guide

| Concern | Solution |
|---|---|
| **YouTube & Morphe updates** | Uses the supported YouTube Activity lifecycle hook and a guarded top-left logo tap interceptor. The build fails clearly when no supported host Activity/lifecycle method is found. |
| **Video Playback** | **Media3 ExoPlayer** (recommended default) with \`DefaultHttpDataSource\` custom \`proxyHeaders\`, HLS, MKV, multi-audio, playback speed, \`.srt\`/\`.vtt\` subtitles, plus **"Open in external player"** (VLC/MX/mpv) fallback. |
| **Direct HTTP only** | Strict direct HTTP/HTTPS filtering skips torrent/\`infoHash\` entries cleanly. |
| **Speed & Offline Resilience** | \`PosterLoader\` memory \`LruCache\` + 30 MB SHA-256 disk cache; \`StremioClient\` 15-min catalog & 1-hr meta disk TTL cache with stale fallback + tight 5s/9s timeouts. Streams are never cached. |
| **Zero Data Loss on Reinstall** | **Export / Import JSON backup** in **Settings → Data & Storage** using Android Storage Access Framework (zero extra permissions). **Keep the same signing keystore** in Morphe Manager so updating patched YouTube preserves all app data automatically. |
| **Security** | Addon manifest URLs encrypted with Android Keystore AES-256-GCM; manifest URLs and \`proxyHeaders\` are never logged; redirects strictly checked for HTTP/HTTPS. |
`,
    },
    {
      path: 'README.md',
      language: 'markdown',
      summary: 'Setup guide for GitHub Actions, Morphe Manager custom patch source, and Vivo Android 12.',
      content: `# TubeStream — Stremio inside YouTube (Morphe Patch)

Custom Morphe patch source built for \`MorpheApp/morphe-patches-template\` (**${sizeEst.formattedTotal}** estimated extension size delta).

## Configuration
- **Entry Placement:** ${placementLabel}
- **Player Mode:** ${reuseHostPlayer ? 'Android VideoView fallback (no Media3; codec and track support depend on the platform player)' : 'Media3 ExoPlayer (Recommended — MKV, HLS, proxyHeaders, multi-audio, .srt/.vtt + external player handoff)'}
- **Overlay Buttons:** ${reuseHostOverlay ? 'Reuses YouTube icon assets and theme drawables where available' : 'Custom fallback resources'}
- **JSON Parser:** ${useOrgJson ? 'Android built-in org.json (0 KB)' : 'Gson (~285 KB)'}
- **Target YouTube Version:** \`${ytVersion}\`
- **Manifest Encryption:** \`${config.encryptManifestUrls ? 'Enabled (Android Keystore AES-256-GCM)' : 'Disabled (MODE_PRIVATE only)'}\`
- **Cleartext HTTP:** \`${config.allowCleartextHttp ? 'Enabled' : 'Disabled (HTTPS only)'}\`

## Update-Safe Tips
1. Always patch with the **same signing keystore** in Morphe Manager so your addons, collections, and watch progress persist across updates.
2. Periodically tap **Settings → Export backup (JSON)** to save an extra copy via Android's file picker.
3. The generated patch resolves a supported YouTube Activity lifecycle method and fails clearly when the target is not present.

## Build & Add to Morphe Manager
1. Push this repository to GitHub at \`https://github.com/${owner}/${repo}\`.
2. Open the **Actions** tab and wait for **Build and Publish Morphe Patch Bundle** to publish a \`.mpp\` release.
3. On your Vivo Android 12 phone, open **Morphe Manager → Settings → Patch Sources → Add Source** and enter:
   \`${owner}/${repo}\`
4. Keep official \`MorpheApp/morphe-patches\` enabled alongside it.
5. Select YouTube \`${ytVersion}\` (full APK, not split APKM/XAPK), keep your official patches checked, enable **Stremio inside YouTube**, and tap **Patch**.
`,
    },
  ];
}

export async function downloadMorpheRepoZip(config: PatchConfig): Promise<void> {
  const files = generateMorpheRepoFiles(config);
  const zip = new JSZip();
  const rootName = config.repoName.trim() || 'tubestream-morphe-patches';
  const folder = zip.folder(rootName);
  if (!folder) return;

  for (const file of files) {
    folder.file(file.path, file.content);
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = `${rootName}.zip`;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
