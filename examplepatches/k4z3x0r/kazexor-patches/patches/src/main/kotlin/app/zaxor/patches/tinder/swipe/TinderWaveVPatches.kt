// patches/src/main/kotlin/app/zaxor/patches/tinder/swipe/TinderWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Wave V Original Non-Root Innovations for Tinder X0R

package app.zaxor.patches.tinder.swipe

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SWIPE
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SYSTEM
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_PREFIX
import app.zaxor.patches.tinder.shared.TinderConstants.WAVE_V_CONTROLLER_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.tinderMethodRef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private fun formatTinderStaticCall(ins: Instruction, targetDescriptor: String): String = when (ins) {
    is FiveRegisterInstruction -> {
        val regs = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
            .take(ins.registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static { $regs }, $targetDescriptor"
    }
    is RegisterRangeInstruction -> {
        val end = ins.startRegister + ins.registerCount - 1
        "invoke-static/range { v${ins.startRegister} .. v$end }, $targetDescriptor"
    }
    else -> throw IllegalStateException("Unexpected invoke format: ${ins.opcode}")
}

@Suppress("unused")
val tinderAccidentalSuperlikeGuardPatch = patch(
    name = "Confirm before accidental Super Like / swipe-up",
    description = "Guards against accidental Super Like taps and unintended upward swipe-up gestures by requiring quick confirmation while preserving normal Play Integrity and official entitlements.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.TINDER_ACCIDENTAL_SUPERLIKE_GUARD) }
}

@Suppress("unused")
val tinderSessionSwipeBudgetPatch = patch(
    name = "Conscious daily swipe session budget guard",
    description = "Tracks active session swipe pace locally and surfaces mindful 75% and 100% cooldown reminders with optional extension so browsing stays intentional.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.TINDER_SESSION_SWIPE_BUDGET) }
}

@Suppress("unused")
val tinderHighContrastBioTextPatch = patch(
    name = "High-contrast profile bio scrim (WCAG AA)",
    description = "Applies a reversible WCAG AA/AAA dark translucent scrim and high-contrast typography boost behind profile bios and prompts over bright photos.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.TINDER_HIGH_CONTRAST_BIO_TEXT) }
}

@Suppress("unused")
val tinderPreUploadExifStripPatch = patch(
    name = "Pre-upload profile photo EXIF & GPS stripper",
    description = "Strips EXIF camera tags, GPS coordinates, XMP/IPTC metadata, and trailing motion payloads losslessly from JPEG profile photos before upload while preserving JFIF and ICC color profiles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.TINDER_PRE_UPLOAD_EXIF_STRIP)
        val targetMethod = "$WAVE_V_CONTROLLER_CLASS->compressBitmapStrippingExif(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z"
        val matches = mutableListOf<Triple<String, Method, List<Pair<Int, String>>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val hits = mutableListOf<Pair<Int, String>>()
                for (idx in insns.indices) {
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.tinderMethodRef() ?: continue
                    if (ref.definingClass == "Landroid/graphics/Bitmap;" &&
                        ref.name == "compress" &&
                        ref.returnType == "Z" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(
                            "Landroid/graphics/Bitmap\$CompressFormat;",
                            "I",
                            "Ljava/io/OutputStream;",
                        )
                    ) {
                        hits += idx to formatTinderStaticCall(insn, targetMethod)
                    }
                }
                if (hits.isNotEmpty()) {
                    matches += Triple(cls.type, m, hits)
                }
            }
        }
        for ((classType, method, hits) in matches) {
            val mutCls = mutableClassDefBy(classType)
            val mutMethod = mutCls.methods.firstOrNull { mm ->
                mm.name == method.name &&
                    mm.returnType == method.returnType &&
                    mm.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString) &&
                    mm.implementation != null
            } ?: continue
            for ((idx, smali) in hits.asReversed()) {
                mutMethod.replaceInstruction(idx, smali)
            }
        }
    }
}

@Suppress("unused")
val tinderOfflineSafetyChecklistPatch = patch(
    name = "In-app date safety & meeting checklist notes",
    description = "Provides a private offline date safety checklist and meeting preparation notes vault inside Tinder X0R with zero cloud upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.TINDER_OFFLINE_SAFETY_CHECKLIST) }
}
