// patches/src/main/kotlin/app/zaxor/patches/capcut/editor/CapCutEditorErgonomicsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Original CapCut Timeline & Editing Ergonomics Patches

package app.zaxor.patches.capcut.editor

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_EDITOR
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.capcutInvokeArgs
import app.zaxor.patches.capcut.shared.capcutMethodRef
import app.zaxor.patches.capcut.shared.isCapCutSubtypeOf
import app.zaxor.patches.capcut.shared.isPatchableBytecode
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

@Suppress("unused")
val capcutKeepScreenOnEditorPatch = patch(
    name = "Keep screen on in editor",
    description = "Holds per-window tracked FLAG_KEEP_SCREEN_ON inside Editor, Timeline, Preview, and Export screens so sessions never sleep.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.KEEP_SCREEN_ON_EDITOR) }
}

@Suppress("unused")
val capcutHighRefreshRatePatch = patch(
    name = "120Hz / adaptive high refresh rate",
    description = "Requests the highest supported display refresh rate mode (90/120/144Hz) for ultra-fluid timeline scrubbing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val capcutEditorBackGuardPatch = patch(
    name = "Accidental-exit editor back guard",
    description = "Installs double-back protection inside Editor and Export screens (API 33+ OnBackInvokedCallback) preventing accidental exits or aborted renders.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EDITOR_BACK_GUARD) }
}

@Suppress("unused")
val capcutExportWakeLockChimePatch = patch(
    name = "Export wake-lock & completion chime",
    description = "Keeps screen awake during active exports, tracks render duration, and alerts cleanly upon completion.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_WAKELOCK_CHIME) }
}

@Suppress("unused")
val capcutEditorOrientationLockPatch = patch(
    name = "Editor orientation & landscape lock",
    description = "Locks Editor/Timeline windows to Portrait, Landscape, or Sensor Landscape for wide multi-track editing and restores cleanly on exit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EDITOR_ORIENTATION_LOCK) }
}

@Suppress("unused")
val capcutDisableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Silences View haptic feedback and Vibrator pulses during timeline scrubbing and UI taps (zero virtual recursion, live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_HAPTICS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.capcutMethodRef() ?: return@any false
                    (r.name == "performHapticFeedback" && r.returnType == "Z" && isCapCutSubtypeOf(r.definingClass, "Landroid/view/View;")) ||
                        (r.name == "vibrate" && r.returnType == "V" && isCapCutSubtypeOf(r.definingClass, "Landroid/os/Vibrator;"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var replaced = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (!m.isPatchableBytecode()) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.capcutMethodRef() ?: continue
                    val args = capcutInvokeArgs(insn) ?: continue
                    val isRange = insn is RegisterRangeInstruction
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val inv = if (isRange) "invoke-static/range" else "invoke-static"
                    val call = when {
                        r.name == "performHapticFeedback" && r.returnType == "Z" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/view/View;") && params == listOf("I") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;I)Z"
                        r.name == "performHapticFeedback" && r.returnType == "Z" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/view/View;") && params == listOf("I", "I") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;II)Z"
                        r.name == "vibrate" && r.returnType == "V" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("J") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;J)V"
                        r.name == "vibrate" && r.returnType == "V" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("[J", "I") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;[JI)V"
                        r.name == "vibrate" && r.returnType == "V" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("Landroid/os/VibrationEffect;") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
                        r.name == "vibrate" && r.returnType == "V" &&
                            isCapCutSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") &&
                            params == listOf("Landroid/os/VibrationEffect;", "Landroid/media/AudioAttributes;") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V"
                        else -> null
                    }
                    if (call != null) {
                        m.replaceInstruction(i, call)
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("CapCut: Could not locate View.performHapticFeedback or Vibrator.vibrate call sites.")
        }
    }
}

@Suppress("unused")
val capcutAmoledEditorCanvasPatch = patch(
    name = "AMOLED pure black editor canvas",
    description = "Forces pure #000000 OLED window, status bar, and navigation bar chrome across dark editor screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.AMOLED_EDITOR_CANVAS) }
}

@Suppress("unused")
val capcutOledNightDimmerPatch = patch(
    name = "Color-grading safe OLED night dimmer",
    description = "Adjustable 0-65% warm/pure dim screen filter that automatically pauses inside Editor/Preview so color grading remains accurate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val capcutOutdoorBrightnessBoostPatch = patch(
    name = "Outdoor preview brightness boost",
    description = "Raises window brightness (50-100%) inside Editor/Preview screens for sunny conditions and restores system brightness on exit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.OUTDOOR_BRIGHTNESS_BOOST) }
}

@Suppress("unused")
val capcutFramingSafeZoneGridPatch = patch(
    name = "Framing & social safe-zone grid overlay",
    description = "Touch-passthrough preview-only Rule of Thirds (3x3), Golden Ratio, and 9:16 TikTok/Reels/Shorts HUD safe-zone guide (never baked into exports).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.FRAMING_SAFE_ZONE_GRID) }
}

@Suppress("unused")
val capcutDefaultStartupEditTabPatch = patch(
    name = "Default startup tab (Projects / Edit)",
    description = "Prioritizes CapCut's local Projects/Edit workspace when launching instead of promotional template feeds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DEFAULT_STARTUP_EDIT_TAB) }
}

@Suppress("unused")
val capcutCleanHomeBadgesPatch = patch(
    name = "Clean Home badges & red dots",
    description = "Reduces distracting unread red dots and promotional badge counters on home navigation tabs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CLEAN_HOME_BADGES) }
}

@Suppress("unused")
val capcutAspectRatioCinemaMattePatch = patch(
    name = "Cinema aspect-ratio preview matte",
    description = "Touch-passthrough preview letterbox/pillarbox framing matte (2.39:1 Anamorphic, 1.85:1 Cinema, 4:5 Portrait, 1:1 Square) inside Editor (never baked into exports).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.ASPECT_RATIO_CINEMA_MATTE) }
}

@Suppress("unused")
val capcutWhiteBalanceRefPillPatch = patch(
    name = "Color-grading 18% gray & D65 reference bar",
    description = "Displays a compact non-interactive pure-black / 18% middle-gray / D65 white swatch strip at the top edge of Editor for mobile color grading.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.WHITE_BALANCE_REF_PILL) }
}

@Suppress("unused")
val capcutCinemaMatteGuidesPatch = patch(
    name = "Cinema 2.39:1 & 4:5 aspect matte guides",
    description = "Touch-passthrough preview-only cinema letterbox and 4:5 framing bars inside Editor (never baked into exports).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CINEMA_MATTE_GUIDES) }
}

@Suppress("unused")
val capcutGoldenRatioOverlayPatch = patch(
    name = "Golden ratio & center crosshair overlay",
    description = "Touch-passthrough preview-only Fibonacci golden-ratio grid and center crosshair guide inside Editor.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.GOLDEN_RATIO_OVERLAY) }
}

@Suppress("unused")
val capcutWorkspaceQuickPresetsPatch = patch(
    name = "Workspace quick presets (Creator / Color / Battery)",
    description = "Enables 1-tap studio workspace preset switching with atomic undo inside CapCut X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.WORKSPACE_QUICK_PRESETS) }
}

@Suppress("unused")
val capcutOfflineEditingBannerPatch = patch(
    name = "Offline editing status badge",
    description = "Shows a non-blocking corner badge inside Editor when editing offline so you know local saves remain intact.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.OFFLINE_EDITING_BANNER) }
}
