package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Unlocks Google Maps' native "Speed limits" toggle in Navigation Settings globally,
 * even in regions or fresh degoogled installs where `speed_limits_ever_shown` has never flipped true.
 */
@Suppress("unused")
val unlockSpeedLimitsSettingPatch = bytecodePatch(
    name = "Unlock speed limits setting",
    description = "Prevents Maps from hiding the native Speed Limits toggle inside Navigation Settings " +
        "in restricted regions or fresh non-GMS installs. Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        // 1. Resolve the static preference key field for "speed_limits_ever_shown".
        var everShownField: FieldReference? = null
        classDefForEach { cls ->
            if (everShownField != null || ownExtensionClass(cls.type)) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions ?: return@classDefForEach
            val ins = clinit.toList()
            for (i in ins.indices) {
                if (ins[i].opcode == Opcode.CONST_STRING &&
                    ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "speed_limits_ever_shown"
                ) {
                    val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                    if (sput != null) {
                        everShownField = (ins[sput] as ReferenceInstruction).reference as FieldReference
                        break
                    }
                }
            }
        }
        val keyField = everShownField
            ?: throw PatchException("Unlock speed limits: 'speed_limits_ever_shown' preference key not found")

        // 2. Find Navigation Settings preference setup method reading keyField before PreferenceGroup removal.
        val matches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == keyField.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/os/Bundle;", "Ljava/lang/String;")) continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any {
                        it.opcode == Opcode.SGET_OBJECT &&
                            (it as ReferenceInstruction).reference.toString() == keyField.toString()
                    }
                ) {
                    matches += cls.type to m
                }
            }
        }
        val (ownerType, target) = matches.singleOrNull()
            ?: throw PatchException("Unlock speed limits: expected 1 Navigation Settings method, found ${matches.size}")

        val mutMethod = mutableClassDefBy(ownerType).methods.single {
            it.name == target.name &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;", "Ljava/lang/String;")
        }
        val code = mutMethod.implementation!!.instructions.toList()
        val keyReadIdx = code.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() == keyField.toString()
        }
        val moveResultIdx = (keyReadIdx + 1 until minOf(code.size, keyReadIdx + 5)).firstOrNull { idx ->
            code[idx].opcode == Opcode.MOVE_RESULT &&
                code.getOrNull(idx - 1)?.let { prev ->
                    ((prev as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Z"
                } == true
        } ?: throw PatchException("Unlock speed limits: boolean pref read result not found after ${keyField.name}")

        val reg = (code[moveResultIdx] as OneRegisterInstruction).registerA
        mutMethod.addInstructions(
            moveResultIdx + 1,
            """
                invoke-static/range { v$reg .. v$reg }, $UI_TWEAKS->overrideSpeedLimitsEverShown(Z)Z
                move-result v$reg
            """.trimIndent(),
        )

        markZaxorPatched("unlockSpeedLimitsPatched")
    }
}
