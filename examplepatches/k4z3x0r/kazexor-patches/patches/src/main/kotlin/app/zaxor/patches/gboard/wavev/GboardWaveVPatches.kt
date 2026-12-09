// patches/src/main/kotlin/app/zaxor/patches/gboard/wavev/GboardWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Wave V Non-Root UX, Privacy Hygiene, A11y & Cache Guard Patches for Gboard X0R

package app.zaxor.patches.gboard.wavev

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gboard.settings.gboardSettingsMenuPatch
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_CLIPBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_HAPTICS
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_PRIVACY
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_SYSTEM
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_TOOLBAR
import app.zaxor.patches.gboard.shared.GboardConstants.CATEGORY_TYPING
import app.zaxor.patches.gboard.shared.GboardConstants.COMPATIBILITY_GBOARD
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_PREFIX
import app.zaxor.patches.gboard.shared.GboardConstants.WAVE_V_HELPERS_CLASS
import app.zaxor.patches.gboard.shared.GboardFeatureId
import app.zaxor.patches.gboard.shared.ensureGboardFlagEngineHooked
import app.zaxor.patches.gboard.shared.gbContainsString
import app.zaxor.patches.gboard.shared.gbLocalRegisterCount
import app.zaxor.patches.gboard.shared.gbMethodRef
import app.zaxor.patches.gboard.shared.markGboardFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

// 1. Disable AI proofread & rewrite promo nags
@Suppress("unused")
val gboardDisableAiProofreadNagsPatch = patch(
    name = "Disable AI proofread & rewrite promo nags",
    description = "Suppresses AI proofread, magic rewrite, and writing-tools promotional tooltips and banners via the Dynamic Flag Engine.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TYPING)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.DISABLE_AI_PROOFREAD_NAGS)
    }
}

// 2. Compact suggestion strip density
@Suppress("unused")
val gboardCompactSuggestionStripPatch = patch(
    name = "Compact suggestion strip density",
    description = "Tightens suggestion strip vertical height and density via Dynamic Flag Engine overrides for extra screen space.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.COMPACT_SUGGESTION_STRIP)
    }
}

// 3. High-contrast long-press symbol hints
@Suppress("unused")
val gboardHighContrastLongPressHintsPatch = patch(
    name = "High-contrast long-press symbol hints",
    description = "Boosts long-press secondary symbol hint contrast and opacity to WCAG AA (>=4.5:1) legibility.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.HIGH_CONTRAST_LONGPRESS_HINTS)
    }
}

// 4. Sensitive clipboard auto-expire guard (60s)
@Suppress("unused")
val gboardSensitiveClipboardAutoExpirePatch = patch(
    name = "Sensitive clipboard auto-expire guard (60s)",
    description = "Automatically detects OTP codes, payment cards, and API tokens copied via Gboard X0R and clears them after 60 seconds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_CLIPBOARD)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.SENSITIVE_CLIPBOARD_AUTO_EXPIRE)
    }
}

// 5. Hide floating sticker & emoji promo badges
@Suppress("unused")
val gboardHideStickerEmojiPromosPatch = patch(
    name = "Hide floating sticker & emoji promo badges",
    description = "Removes floating Emoji Kitchen, sticker pack, and Bitmoji promotional badges via the Dynamic Flag Engine.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.HIDE_STICKER_EMOJI_PROMOS)
    }
}

// 6. Fine-grained keypress haptic duration cap
@Suppress("unused")
val gboardCustomHapticDurationCapPatch = patch(
    name = "Fine-grained keypress haptic duration cap",
    description = "Caps VibrationEffect.createOneShot keypress haptic pulse durations (1–40ms) for crisp, battery-friendly tactile feedback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_HAPTICS)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.CUSTOM_HAPTIC_DURATION_CAP)
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.startsWith("Lcom/google/android/libraries/inputmethod/") &&
                !cls.type.startsWith("Lcom/google/android/apps/inputmethod/")
            ) return@classDefForEach
            val hasOneShot = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        insn.gbMethodRef()?.let { r ->
                            r.definingClass == "Landroid/os/VibrationEffect;" &&
                                r.name == "createOneShot" &&
                                r.parameterTypes.map(CharSequence::toString) == listOf("J", "I")
                        } == true
                } == true
            }
            if (hasOneShot) targets += cls.type
        }
        for (clsType in targets) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        insn is FiveRegisterInstruction &&
                        insn.gbMethodRef()?.let { r ->
                            r.definingClass == "Landroid/os/VibrationEffect;" &&
                                r.name == "createOneShot" &&
                                r.parameterTypes.map(CharSequence::toString) == listOf("J", "I")
                        } == true
                }.toList()
                for ((idx, insn) in sites.asReversed()) {
                    val five = insn as FiveRegisterInstruction
                    val lowReg = five.registerC
                    val highReg = five.registerD
                    if (highReg == lowReg + 1 && highReg <= 15) {
                        m.addInstructions(
                            idx,
                            """
                                invoke-static { v$lowReg, v$highReg }, $WAVE_V_HELPERS_CLASS->clampHapticDurationLong(J)J
                                move-result-wide v$lowReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}

// 7. Disable voice-typing feedback telemetry prompts
@Suppress("unused")
val gboardBlockVoiceFeedbackTelemetryPatch = patch(
    name = "Disable voice-typing feedback telemetry prompts",
    description = "Disables voice-typing satisfaction surveys, audio donation nags, and dictation feedback telemetry via Flag Engine & guards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_PRIVACY)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.BLOCK_VOICE_FEEDBACK_TELEMETRY)
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { it.gbContainsString("voice_feedback") || it.gbContainsString("voice_donation") }) {
                targets += cls.type
            }
        }
        for (clsType in targets) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                val nl = m.name.lowercase()
                if (m.returnType == "V" && (nl.contains("feedback") || nl.contains("survey")) && m.gbLocalRegisterCount() >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $WAVE_V_HELPERS_CLASS->isBlockVoiceFeedbackTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :gb_voice_fb_allow
                            return-void
                        """.trimIndent(),
                        ExternalLabel("gb_voice_fb_allow", orig),
                    )
                }
            }
        }
    }
}

// 8. Persist landscape split-keyboard preference
@Suppress("unused")
val gboardLandscapeSplitPrefGuardPatch = patch(
    name = "Persist landscape split-keyboard preference",
    description = "Preserves your preferred split-keyboard layout in landscape orientation across rotations and restarts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_TOOLBAR)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.LANDSCAPE_SPLIT_PREF_GUARD)
    }
}

// 9. Local personal text-shortcut JSON backup/restore
@Suppress("unused")
val gboardLocalShortcutBackupJsonPatch = patch(
    name = "Local personal text-shortcut JSON backup/restore",
    description = "Provides 100% offline personal text-shortcut storage with schema-validated JSON export and import (zero cloud sync).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        markGboardFeatureApplied(GboardFeatureId.LOCAL_SHORTCUT_BACKUP_JSON)
    }
}

// 10. Memory-safe GIF & sticker cache size limiter
@Suppress("unused")
val gboardGifStickerCacheCapPatch = patch(
    name = "Memory-safe GIF & sticker cache size limiter",
    description = "Enforces a configurable MB cap on Gboard GIF and sticker disk caches via symlink-safe oldest-first eviction.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    category(CATEGORY_SYSTEM)
    dependsOn(gboardSettingsMenuPatch)

    execute {
        ensureGboardFlagEngineHooked()
        markGboardFeatureApplied(GboardFeatureId.GIF_STICKER_CACHE_CAP)
    }
}
