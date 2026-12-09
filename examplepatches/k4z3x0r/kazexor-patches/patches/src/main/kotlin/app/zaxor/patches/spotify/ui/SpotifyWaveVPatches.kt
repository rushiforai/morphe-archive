// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/SpotifyWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Policy-Clean Wave V Patches for Spotify X0R
// Zero DRM, zero ad-bypass, zero Premium spoofing, zero hardcoded obfuscated class anchors.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOME_LIST_BRIDGE_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.PLAYER_THEME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.ensureHomeSectionFilterHooked
import app.zaxor.patches.spotify.shared.ensureMainActivityInputHooked
import app.zaxor.patches.spotify.shared.ensureMediaFilterHooked
import app.zaxor.patches.spotify.shared.fieldRefOrNull
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlag
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private object SpWaveVPlayerBgSetColorFp : Fingerprint(
    definingClass = "Lcom/spotify/nowplaying/uiusecases/overlay/OverlayHidingGradientBackgroundView;",
    name = "setColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
)

private fun hookHomeShortcutListGetters(): Int {
    val targetTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (cls.type.endsWith("/ShortcutsSection;") ||
            cls.type.endsWith("/HomeShortcuts;") ||
            cls.type.endsWith("/ShortcutSection;")
        ) {
            targetTypes += cls.type
        }
    }
    var hooked = 0
    for (type in targetTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            if (m.parameterTypes.isNotEmpty()) continue
            val isDirectList = m.returnType == "Ljava/util/List;"
            val isListSubinterface = !isDirectList &&
                classDefByOrNull(m.returnType)?.interfaces?.contains("Ljava/util/List;") == true
            if (!isDirectList && !isListSubinterface) continue
            val alreadyHooked = insns.any { it.methodRefOrNull()?.name == "applyPinnedShortcuts" }
            if (alreadyHooked) continue
            val readsShortcutsField = insns.any {
                it.opcode == Opcode.IGET_OBJECT &&
                    it.fieldRefOrNull()?.name?.let { n ->
                        n.contains("shortcut", ignoreCase = true) ||
                            n.contains("item", ignoreCase = true) ||
                            n.contains("card", ignoreCase = true)
                    } == true
            }
            if (!readsShortcutsField) continue
            val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }.reversed()
            if (retIndices.isEmpty()) continue
            for (retIdx in retIndices) {
                val reg = (insns[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range { v$reg .. v$reg }, $HOME_LIST_BRIDGE_CLASS->applyPinnedShortcuts(Ljava/util/List;)Ljava/util/List;",
                )
                val tail = if (isDirectList) {
                    """
                        move-result-object v$reg
                        return-object v$reg
                    """.trimIndent()
                } else {
                    """
                        move-result-object v$reg
                        check-cast v$reg, ${m.returnType}
                        return-object v$reg
                    """.trimIndent()
                }
                m.addInstructions(retIdx + 1, tail)
            }
            hooked++
        }
    }
    return hooked
}

@Suppress("unused")
val pinHomeShortcutsPatch = bytecodePatch(
    name = "Pin custom shortcuts on Home",
    description = "Pins favorite playlists, albums, or artists to the top of Spotify Home shortcuts and section lists cleanly using structural bytecode bridges (never modifies ads).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PIN_HOME_SHORTCUTS)
        ensureHomeSectionFilterHooked()
        val extra = hookHomeShortcutListGetters()
        Logger.getLogger("SpotifyWaveV").info("PinHomeShortcuts wired (shortcutGetters=$extra)")
    }
}

@Suppress("unused")
val meteredDataArtworkGuardPatch = bytecodePatch(
    name = "Metered cellular artwork & canvas guard",
    description = "Checks ConnectivityManager.isActiveNetworkMetered() on cellular networks to skip Canvas video playback and downsample heavy cover art decodes automatically.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.METERED_DATA_ARTWORK_GUARD)
        ensureMediaFilterHooked()
        hookRemoteConfigBooleanFlag("canvas_enabled", "shouldAllowCanvasVideo", scopeHint = "apps-music-libs-canvas")
        hookRemoteConfigBooleanFlag("explicit_canvas_enabled", "shouldAllowCanvasVideo", scopeHint = "apps-music-libs-canvas")
        hookRemoteConfigBooleanFlag("enable_video_interceptor_overlay", "shouldAllowCanvasVideo", scopeHint = "android-libs-nowplaying-video-first-mode")
    }
}

@Suppress("unused")
val sleepTimerGentleFadeoutPatch = bytecodePatch(
    name = "Sleep timer gentle volume fade-out",
    description = "Uses a smooth 15-second cosine volume ramp before Sleep Timer pauses playback, then restores your original media volume cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.SLEEP_TIMER_GENTLE_FADEOUT)
    }
}

@Suppress("unused")
val queueSnapshotExportPatch = bytecodePatch(
    name = "Local queue & tracklist snapshot backup",
    description = "Captures active session queue and recently played track metadata locally with sanitized JSON and plain-text export (zero cloud upload).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.QUEUE_SNAPSHOT_EXPORT)
    }
}

@Suppress("unused")
val highContrastNowPlayingPatch = bytecodePatch(
    name = "High-contrast Now Playing accessibility mode",
    description = "Guarantees WCAG AA (4.5:1) contrast behind Now Playing controls by darkening bright album backdrops and applying a touch-passthrough adaptive bottom scrim.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIGH_CONTRAST_NOW_PLAYING)
        SpWaveVPlayerBgSetColorFp.matchOrNull()?.method?.let { setColor ->
            val alreadyHooked = setColor.instructions.any {
                it.methodRefOrNull()?.name == "transformPlayerColor"
            }
            if (!alreadyHooked) {
                setColor.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $PLAYER_THEME_CLASS->transformPlayerColor(I)I
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }
}

@Suppress("unused")
val bluetoothAutoResumeGuardPatch = bytecodePatch(
    name = "Car & Bluetooth auto-resume guard",
    description = "Suppresses unwanted automatic playback resume bursts immediately after Bluetooth or car audio reconnects unless you explicitly press Play.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureCosmosBridgeHooked()
        ensureMainActivityInputHooked()
        markSpotifyFeatureApplied(SpotifyFeatureId.BLUETOOTH_AUTO_RESUME_GUARD)
    }
}
