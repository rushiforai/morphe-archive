package dev.jason.gboardpatches.patches.gboard.features.advancedvoice

import app.morphe.patcher.patch.*
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val ADVANCED_VOICE_FEATURE_MARKER = "dev.jason.gboardpatches.feature.advanced_voice_typing"
private val ADVANCED_VOICE_PACKAGE_QUERIES = listOf("com.google.android.tts", "com.google.audio.hearing.visualization.accessibility.scribe")

internal val gboardAdvancedVoiceFeatureMarkerPatch = resourcePatch(description = "標記 Advanced Voice Typing feature 已被打入 target APK") {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        applyFeatureMarker(ADVANCED_VOICE_FEATURE_MARKER)
        ensurePackageQueries()
    }
}

context(context: ResourcePatchContext)
private fun ensurePackageQueries() = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val queries = manifest.childElements("queries").firstOrNull() ?: document.createElement("queries").also { created ->
            manifest.childElements("application").firstOrNull()?.let { manifest.insertBefore(created, it) } ?: manifest.appendChild(created)
        }
        ADVANCED_VOICE_PACKAGE_QUERIES.forEach { pkgName ->
            (queries.childElements("package").firstOrNull { it.manifestAndroidAttribute("name") == pkgName }
                ?: document.createElement("package").also(queries::appendChild)).setManifestAndroidAttribute("name", pkgName)
        }
    }
}
