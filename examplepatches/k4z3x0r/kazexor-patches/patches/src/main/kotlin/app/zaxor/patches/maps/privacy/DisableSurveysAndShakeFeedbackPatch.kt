package app.zaxor.patches.maps.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Suppresses Google Maps HaTS user satisfaction surveys and accidental Shake-to-Send-Feedback
 * dialogs while driving or riding. Both hooks are structural and respect Master Pause.
 */
@Suppress("unused")
val disableSurveysAndShakeFeedbackPatch = bytecodePatch(
    name = "Disable surveys & shake feedback",
    description = "Suppresses HaTS satisfaction survey popups and accidental shake-to-send-feedback dialogs " +
        "on rough roads or mounts. Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        fun resolvePrefKey(name: String): FieldReference {
            var resolved: FieldReference? = null
            classDefForEach { cls ->
                if (resolved != null || ownExtensionClass(cls.type)) return@classDefForEach
                if (cls.staticFields.count() < 50) return@classDefForEach
                val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                    ?: return@classDefForEach
                for (i in ins.indices) {
                    if (ins[i].opcode == Opcode.CONST_STRING &&
                        ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == name
                    ) {
                        val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                        if (sput != null) {
                            resolved = (ins[sput] as ReferenceInstruction).reference as FieldReference
                            break
                        }
                    }
                }
            }
            return resolved ?: throw PatchException("Disable surveys: preference key '$name' not found")
        }

        // 1. HaTS survey eligibility gate reading force_disable_hats_surveys_for_testing.
        val hatsKey = resolvePrefKey("force_disable_hats_surveys_for_testing")
        val hatsMethods = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == hatsKey.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "Z") continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == hatsKey.toString() }) {
                    hatsMethods += cls.type to m
                }
            }
        }
        val (hatsOwner, hatsTarget) = hatsMethods.singleOrNull()
            ?: throw PatchException("Disable surveys: expected 1 HaTS survey gate, found ${hatsMethods.size}")
        val hatsMut = mutableClassDefBy(hatsOwner).methods.single {
            it.name == hatsTarget.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val hatsImpl = hatsMut.implementation!!
        if (hatsImpl.registerCount - 1 < 1) {
            throw PatchException("Disable surveys: insufficient local registers in $hatsOwner->${hatsTarget.name}")
        }
        val hatsCode = hatsImpl.instructions.toList()
        val hatsKeyIdx = hatsCode.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == hatsKey.toString()
        }
        val hasExpectedPolarity = (hatsKeyIdx + 1 until minOf(hatsCode.size, hatsKeyIdx + 6)).any {
            hatsCode[it].opcode == Opcode.IF_NEZ
        }
        if (!hasExpectedPolarity) {
            throw PatchException("Disable surveys: HaTS branch polarity changed in $hatsOwner->${hatsTarget.name}")
        }
        val hatsFirst = hatsCode.first()
        hatsMut.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UI_TWEAKS->shouldDisableSurveys()Z
                move-result v0
                if-eqz v0, :zaxor_stock_hats
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_hats", hatsFirst),
        )

        // 2. Shake-to-send-feedback handler reading shake_to_send_feedback_default_off in class containing "ShakenDialog".
        val shakeKey = resolvePrefKey("shake_to_send_feedback_default_off")
        val shakeMethods = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == shakeKey.definingClass) return@classDefForEach
            for (m in cls.methods) {
                val ins = m.implementation?.instructions?.toList() ?: continue
                val hasKey = ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == shakeKey.toString() }
                val hasDialog = ins.any {
                    it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as? StringReference)?.string == "ShakenDialog"
                }
                if (hasKey && hasDialog) shakeMethods += cls.type to m
            }
        }
        val (shakeOwner, shakeTarget) = shakeMethods.singleOrNull()
            ?: throw PatchException("Disable surveys: expected 1 ShakenDialog handler, found ${shakeMethods.size}")
        val shakeMut = mutableClassDefBy(shakeOwner).methods.single {
            it.name == shakeTarget.name &&
                it.returnType == shakeTarget.returnType &&
                it.parameterTypes.map(CharSequence::toString) == shakeTarget.parameterTypes.map(CharSequence::toString)
        }
        val shakeCode = shakeMut.implementation!!.instructions.toList()
        val keyIdx = shakeCode.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == shakeKey.toString()
        }
        val moveResIdx = (keyIdx + 1 until minOf(shakeCode.size, keyIdx + 5)).firstOrNull { idx ->
            shakeCode[idx].opcode == Opcode.MOVE_RESULT &&
                ((shakeCode.getOrNull(idx - 1) as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Z"
        } ?: throw PatchException("Disable surveys: boolean pref read after shake key not found in $shakeOwner->${shakeTarget.name}")
        val reg = (shakeCode[moveResIdx] as OneRegisterInstruction).registerA
        shakeMut.addInstructions(
            moveResIdx + 1,
            """
                invoke-static/range { v$reg .. v$reg }, $UI_TWEAKS->filterShakeFeedbackEnabled(Z)Z
                move-result v$reg
            """.trimIndent(),
        )

        markZaxorPatched("disableSurveysPatched")
    }
}
