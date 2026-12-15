/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/pro/SpotifyProEcosystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / 6 Cohesive Clean-Room Ecosystem & Audiophile Flagship Suites

package app.zaxor.patches.spotify.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_AUDIO
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_LYRICS_VAULT
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETUP
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val COIL_IMAGE_VIEW_TARGET = "Lcoil3/target/ImageViewTarget;"
private const val PRO_AUDIO_SUITE_CLASS = "${EXTENSION_PREFIX}SpotifyProAudioSuite;"

private fun isAccentColorArgCall(ref: MethodReference?): Boolean {
    if (ref == null) return false
    val params = ref.parameterTypes.map(CharSequence::toString)
    return when (ref.definingClass) {
        "Landroid/graphics/Paint;", "Landroid/text/TextPaint;" ->
            ref.name == "setColor" && ref.returnType == "V" && params == listOf("I")
        "Landroid/graphics/drawable/Drawable;" ->
            ref.name == "setTint" && ref.returnType == "V" && params == listOf("I")
        "Landroid/graphics/BlendModeColorFilter;" ->
            ref.name == "<init>" && ref.returnType == "V" && params == listOf("I", "Landroid/graphics/BlendMode;")
        "Landroid/graphics/PorterDuffColorFilter;" ->
            ref.name == "<init>" && ref.returnType == "V" && params == listOf("I", "Landroid/graphics/PorterDuff\$Mode;")
        else -> false
    }
}

private fun isAccentColorReturnCall(ref: MethodReference?): Boolean {
    if (ref == null || ref.returnType != "I") return false
    val params = ref.parameterTypes.map(CharSequence::toString)
    return when (ref.definingClass) {
        "Landroid/content/res/Resources;" ->
            ref.name == "getColor" && (params == listOf("I") || params == listOf("I", "Landroid/content/res/Resources\$Theme;"))
        "Landroid/content/Context;" ->
            ref.name == "getColor" && params == listOf("I")
        else -> false
    }
}

internal fun isAndroidAutoAllowlistMethod(m: Method): Boolean {
    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z") return false
    if (m.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) return false
    val insns = m.implementation?.instructions ?: return false
    var hasGearhead = false
    var hasAutoTest = false
    for (i in insns) {
        val s = ((i as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
        if (s == "com.google.android.projection.gearhead") hasGearhead = true
        if (s == "com.spotify.auto.mediatest") hasAutoTest = true
    }
    return hasGearhead && hasAutoTest
}

@Suppress("unused")
val androidAutoCarBridgePatch = patch(
    name = "Android Auto & Car Head Unit Bridge",
    description = "Expands SpotifyMediaBrowserService caller verification so patched and cloned Spotify builds work seamlessly on Android Auto, DHU, and Headunit Reloaded.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ANDROID_AUTO_CAR_BRIDGE)
        var patched = 0
        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val target = cd.methods.firstOrNull(::isAndroidAutoAllowlistMethod) ?: return@classDefForEach
            val mut = mutableClassDefBy(cd).methods.first { it == target }
            if ((mut.implementation?.registerCount ?: 0) < 2) return@classDefForEach
            val origEntry = mut.getInstruction(0)
            val lbl = "zx_auto_orig_$patched"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->isAndroidAutoCallerAllowed(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel(lbl, origEntry),
            )
            patched++
        }
        if (patched == 0) {
            throw PatchException("Spotify Android Auto caller allowlist method not found")
        }
    }
}

@Suppress("unused")
val ultraLiteImageBlockerPatch = patch(
    name = "Ultra-Lite Image Blocker & Safe Cache Cleaner",
    description = "Combines Coil3 Data Saver image blocking with a 1-tap safe offline cache cleaner (keeps downloaded Premium music intact) — each toggleable inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ULTRA_LITE_IMAGE_BLOCKER)
        markSpotifyFeatureApplied(SpotifyFeatureId.SAFE_OFFLINE_CACHE_CLEANER)
        val cls = mutableClassDefByOrNull(COIL_IMAGE_VIEW_TARGET)
            ?: throw PatchException("Coil3 ImageViewTarget not found: $COIL_IMAGE_VIEW_TARGET")
        val setDrawable = cls.methods.firstOrNull {
            it.name == "setDrawable" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/drawable/Drawable;") &&
                it.implementation != null
        } ?: throw PatchException("Coil3 ImageViewTarget.setDrawable(Drawable)V not found")
        setDrawable.addInstructions(
            0,
            """
                invoke-static {p1}, $HOOKS_CLASS->filterImageDrawable(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
                move-result-object p1
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val nowPlayingControlGesturesSuitePatch = patch(
    name = "Now Playing Touch Lock, Scroll Lock & Shake Gestures",
    description = "Combines Now Playing Touch Lock & volume-key skip, Vertical Scroll Lock, and pocket-safe Shake-to-Skip accelerometer gestures — each toggleable inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.TOUCH_LOCK_VOL_SKIP)
        markSpotifyFeatureApplied(SpotifyFeatureId.NOW_PLAYING_SCROLL_LOCK)
        markSpotifyFeatureApplied(SpotifyFeatureId.SHAKE_TO_SKIP_GESTURE)
    }
}

@Suppress("unused")
val audiophileDacLoopShuffleSkipperSuitePatch = patch(
    name = "Audiophile DAC, A-B Loop, Shuffle+ & Auto-Skipper",
    description = "Bundles Audiophile DAC/BT kHz telemetry, Track A-B Section Repeater, Fisher-Yates Queue Shuffler, Smart Track Auto-Skipper, and 1-tap Instant Blacklist inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.AUDIOPHILE_DAC_TELEMETRY)
        markSpotifyFeatureApplied(SpotifyFeatureId.TRACK_AB_LOOP_REPEATER)
        markSpotifyFeatureApplied(SpotifyFeatureId.TRUE_RANDOM_SHUFFLE_PLUS)
        markSpotifyFeatureApplied(SpotifyFeatureId.SMART_TRACK_AUTO_SKIPPER)
        markSpotifyFeatureApplied(SpotifyFeatureId.INSTANT_BLACKLIST_BUTTON)
    }
}

@Suppress("unused")
val customAccentVinylRoundySuitePatch = patch(
    name = "Custom Accent Studio, Vinyl DSP & RoundyUI",
    description = "Bundles live Custom Accent Color Studio, Vinyl Pitch & Slowed+Reverb DSP, and RoundyUI soft-corner outline polish — each toggleable inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_ACCENT_THEME_STUDIO)
        markSpotifyFeatureApplied(SpotifyFeatureId.VINYL_PITCH_REVERB_DSP)
        markSpotifyFeatureApplied(SpotifyFeatureId.ROUNDY_UI_SOFT_CORNERS)

        var colorHooks = 0
        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val candidateMethods = cd.methods.filter { m ->
                val insns = m.implementation?.instructions ?: return@filter false
                insns.any { i ->
                    val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
                    isAccentColorArgCall(ref) || isAccentColorReturnCall(ref)
                }
            }
            if (candidateMethods.isEmpty()) return@classDefForEach
            val mutCls = mutableClassDefBy(cd)
            for (origMethod in candidateMethods) {
                val m = mutCls.methods.firstOrNull { it == origMethod } ?: continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (isAccentColorArgCall(ref)) {
                        val colorReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        if (colorReg in 0..255) {
                            m.addInstructions(
                                idx,
                                """
                                    invoke-static/range {v$colorReg .. v$colorReg}, $PRO_AUDIO_SUITE_CLASS->remapSpotifyAccentColor(I)I
                                    move-result v$colorReg
                                """.trimIndent(),
                            )
                            colorHooks++
                        }
                    } else if (isAccentColorReturnCall(ref)) {
                        val next = insns.getOrNull(idx + 1) ?: continue
                        if (next.opcode != Opcode.MOVE_RESULT) continue
                        val reg = (next as OneRegisterInstruction).registerA
                        if (reg in 0..255) {
                            m.addInstructions(
                                idx + 2,
                                """
                                    invoke-static/range {v$reg .. v$reg}, $PRO_AUDIO_SUITE_CLASS->remapSpotifyAccentColor(I)I
                                    move-result v$reg
                                """.trimIndent(),
                            )
                            colorHooks++
                        }
                    }
                }
            }
        }
        if (colorHooks == 0) {
            throw PatchException("No Spotify Paint/ColorFilter/Resources accent color sites found")
        }
    }
}

@Suppress("unused")
val lanSonglinkPomodoroSaverSuitePatch = patch(
    name = "LAN Streamer, Songlink, Pomodoro & HD Saver",
    description = "Bundles LAN/NAS personal audio server streaming, Cross-Platform Songlink/YouTube Music converter, Focus Pomodoro timer, and HD track metadata snapshot saver inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAN_SERVER_AUDIO_STREAMER)
        markSpotifyFeatureApplied(SpotifyFeatureId.CROSS_PLATFORM_SONGLINK)
        markSpotifyFeatureApplied(SpotifyFeatureId.FOCUS_POMODORO_TIMER)
        markSpotifyFeatureApplied(SpotifyFeatureId.HD_ARTWORK_METADATA_SAVER)
    }
}
