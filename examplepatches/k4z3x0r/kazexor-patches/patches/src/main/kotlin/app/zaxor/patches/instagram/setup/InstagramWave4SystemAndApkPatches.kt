/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/setup/InstagramWave4SystemAndApkPatches.kt
// Kotlin / Morphe Patcher / 7 Clean-Room Instagram System, Manifest, GPS, Font/Emoji & Slimmer patches

package app.zaxor.patches.instagram.setup

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETUP
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLocationSpoofHook
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import org.w3c.dom.Element
import java.io.File

private val STRIPPABLE_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACTIVITY_RECOGNITION",
    "android.permission.BODY_SENSORS",
)

private val stripPermissionsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in STRIPPABLE_PERMISSIONS) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val instagramStripUnusedPermissionsPatch = bytecodePatch(
    name = "Instagram Strip Unused Manifest Permissions",
    description = "Removes unnecessary ad-ID, ad-services, and sensor permissions from AndroidManifest.xml at patch time for tighter privacy.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, stripPermissionsResourcePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STRIP_UNUSED_PERMISSIONS)
    }
}

private val customVersionCodeOpt = stringOption(
    key = "customVersionCode",
    default = "999999999",
    title = "Custom Android Version Code",
    description = "Numeric android:versionCode written to AndroidManifest.xml to prevent unintended store overwrites.",
)

private val customVersionCodeResourcePatch = resourcePatch {
    execute {
        val code = (customVersionCodeOpt.value ?: "999999999").trim().filter { it.isDigit() }
            .ifEmpty { "999999999" }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement ?: return@use
            manifest.setAttribute("android:versionCode", code)
        }
    }
}

@Suppress("unused")
val instagramCustomVersionCodePatch = bytecodePatch(
    name = "Instagram Custom Version Code Override",
    description = "Overrides android:versionCode inside AndroidManifest.xml so patched builds stay protected from unintended Play Store updates.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, customVersionCodeResourcePatch)
    extendWith(EXTENSION_FILE)
    customVersionCodeOpt()
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_VERSION_CODE)
    }
}

@Suppress("unused")
val instagramNotificationChannelCustomizerPatch = bytecodePatch(
    name = "Instagram Notification Channel Customizer",
    description = "Customizes Instagram Android notification channel names, priority tiers, and smart notification grouping cleanly at runtime. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.NOTIFICATION_CHANNEL_CUSTOMIZER)
    }
}

@Suppress("unused")
val instagramVirtualGpsSpooferPatch = bytecodePatch(
    name = "Instagram Virtual GPS Location Spoofer",
    description = "Provides an offline coordinate preset & custom latitude/longitude spoofer studio for Instagram location tagging without root or mock-location flags. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.VIRTUAL_GPS_SPOOFER)
        ensureInstagramLocationSpoofHook()
    }
}

@Suppress("unused")
val instagramCustomFontAppleEmojiPatch = bytecodePatch(
    name = "Instagram Custom Typeface & Apple Emoji Pack",
    description = "Enables local .ttf/.otf custom typeface loading with SFNT validation, Typeface caching, emoji/multilingual fallback, and 1-tap reset inside Aurora Hub. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_FONT_APPLE_EMOJI)
    }
}

@Suppress("unused")
val instagramMicrogSignatureTrustBridgePatch = bytecodePatch(
    name = "Instagram MicroG & Signature Trust Bridge",
    description = "Improves GmsCore/MicroG compatibility, suppresses re-signed build integrity nags, and handles x86/ARM compatibility telemetry cleanly. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MICROG_SIGNATURE_TRUST_BRIDGE)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramArEffectsAssetSlimmerPatch = bytecodePatch(
    name = "Instagram AR Effects & Asset Slimmer",
    description = "Blocks heavy Spark AR effect pre-fetching and background wake-up sync pings to keep storage, RAM, and battery lean. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AR_EFFECTS_ASSET_SLIMMER)
        ensureInstagramTigonFilterHook()
    }
}

private val PRESET_ICON_MAP = mapOf(
    "throwback" to "@mipmap/aura_throwback_icon",
    "neon" to "@mipmap/cannes_neon_icon",
    "flame" to "@mipmap/cannes_flame_icon",
    "floral" to "@mipmap/cannes_floral_icon",
    "kpop" to "@mipmap/cannes_kpop_icon",
    "metal" to "@mipmap/cannes_metal_icon",
    "slime" to "@mipmap/cannes_slime_icon",
    "felipe" to "@mipmap/aura_felipe_icon",
    "haruko" to "@mipmap/aura_haruko_icon",
    "humberto" to "@mipmap/aura_humberto_icon",
    "ricky" to "@mipmap/aura_ricky_icon",
    "uzo" to "@mipmap/aura_uzo_icon",
    "zipeng" to "@mipmap/aura_zipeng_icon",
)

private val customIconPathOpt = stringOption(
    key = "customIconPath",
    default = "",
    title = "Custom PNG/WebP icon path (optional)",
    description = "Absolute path to a square 192x192+ PNG/WebP file to replace Instagram's mipmap launcher icons.",
)

private val presetIconOpt = stringOption(
    key = "presetIcon",
    default = "default",
    title = "Built-in Instagram Designer Icon Preset",
    description = "Choose: default, throwback, neon, flame, floral, kpop, metal, slime, felipe, haruko, humberto, ricky, uzo, or zipeng.",
)

private fun detectImageFormat(bytes: ByteArray): String? {
    if (bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() &&
        bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x4E.toByte() &&
        bytes[3] == 0x47.toByte() &&
        bytes[4] == 0x0D.toByte() &&
        bytes[5] == 0x0A.toByte() &&
        bytes[6] == 0x1A.toByte() &&
        bytes[7] == 0x0A.toByte()
    ) {
        return "png"
    }
    if (bytes.size >= 12 &&
        bytes[0] == 0x52.toByte() &&
        bytes[1] == 0x49.toByte() &&
        bytes[2] == 0x46.toByte() &&
        bytes[3] == 0x46.toByte() &&
        bytes[8] == 0x57.toByte() &&
        bytes[9] == 0x45.toByte() &&
        bytes[10] == 0x42.toByte() &&
        bytes[11] == 0x50.toByte()
    ) {
        return "webp"
    }
    return null
}

private fun readPngDimensions(bytes: ByteArray): Pair<Int, Int>? {
    // PNG IHDR chunk starts at byte 8: [len:4][type="IHDR":4][width:4][height:4]
    if (bytes.size < 24) return null
    if (bytes[12] != 0x49.toByte() || bytes[13] != 0x48.toByte() ||
        bytes[14] != 0x44.toByte() || bytes[15] != 0x52.toByte()
    ) {
        return null
    }
    val w = ((bytes[16].toInt() and 0xFF) shl 24) or
        ((bytes[17].toInt() and 0xFF) shl 16) or
        ((bytes[18].toInt() and 0xFF) shl 8) or
        (bytes[19].toInt() and 0xFF)
    val h = ((bytes[20].toInt() and 0xFF) shl 24) or
        ((bytes[21].toInt() and 0xFF) shl 16) or
        ((bytes[22].toInt() and 0xFF) shl 8) or
        (bytes[23].toInt() and 0xFF)
    return w to h
}

private val customLauncherIconResourcePatch = resourcePatch {
    execute {
        val customPath = customIconPathOpt.value?.trim().orEmpty()
        if (customPath.isNotEmpty()) {
            val src = File(customPath)
            if (src.isFile && src.length() in 128L..(4L * 1024L * 1024L)) {
                val rawBytes = src.readBytes()
                val srcFormat = detectImageFormat(rawBytes)
                if (srcFormat != null) {
                    val dimensionsValid = if (srcFormat == "png") {
                        val dims = readPngDimensions(rawBytes)
                        dims != null && dims.first in 48..4096 && dims.second in 48..4096
                    } else {
                        // Verified RIFF/WEBP header within size bounds
                        rawBytes.size >= 16
                    }
                    if (dimensionsValid) {
                        val resDir = get("res")
                        resDir.listFiles { f -> f.isDirectory && f.name.startsWith("mipmap") }?.forEach { mipDir ->
                            mipDir.listFiles { f ->
                                f.isFile &&
                                    (f.name.startsWith("icon.") || f.name.startsWith("ig_launcher_foreground") || f.name.startsWith("ic_launcher")) &&
                                    (f.name.endsWith(".png") || f.name.endsWith(".webp"))
                            }?.forEach { target ->
                                val targetExt = target.extension.lowercase()
                                if (targetExt == srcFormat) {
                                    target.writeBytes(rawBytes)
                                } else {
                                    // Never write mismatched format bytes into a .png or .webp target;
                                    // replace with the matching extension so AAPT2 compiles cleanly.
                                    val replacement = File(target.parentFile, "${target.nameWithoutExtension}.$srcFormat")
                                    replacement.writeBytes(rawBytes)
                                    if (target != replacement) {
                                        target.delete()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        val preset = presetIconOpt.value?.trim()?.lowercase().orEmpty()
        val mapped = PRESET_ICON_MAP[preset]
        if (mapped != null) {
            document("AndroidManifest.xml").use { doc ->
                val appEl = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
                appEl.setAttribute("android:icon", mapped)
            }
        }
    }
}

@Suppress("unused")
val instagramCustomLauncherIconPatch = bytecodePatch(
    name = "Instagram Custom Launcher Icon",
    description = "Replaces Instagram's launcher logo with any custom PNG/WebP icon path or switches to one of 13 built-in designer icons (Throwback, Neon, Flame, Floral, Kpop, Metal, Slime, etc.). [Packaging option: static + live switcher]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, customLauncherIconResourcePatch)
    extendWith(EXTENSION_FILE)
    customIconPathOpt()
    presetIconOpt()
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_LAUNCHER_ICON)
    }
}
