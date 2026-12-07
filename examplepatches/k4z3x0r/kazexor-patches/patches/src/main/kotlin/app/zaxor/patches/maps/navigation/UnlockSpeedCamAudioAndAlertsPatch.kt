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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Unlocks Google Maps' native Navigation Alert Options preference screen and full spoken
 * speed-camera voice alerts (`navigation_play_speed_camera_full_audio_setting`) globally,
 * overriding region-locked server feature flags.
 */
@Suppress("unused")
val unlockSpeedCamAudioAndAlertsPatch = bytecodePatch(
    name = "Unlock speed-cam full audio & alert options",
    description = "Unlocks Maps' native Navigation Alert Options menu and full spoken speed-camera audio " +
        "alerts globally regardless of server region flags. Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        // 1. Unlock `navigation_alert_options_setting` visibility gate inside Navigation Settings.
        val navSettingsMatches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/os/Bundle;", "Ljava/lang/String;")) continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any {
                        it.opcode == Opcode.CONST_STRING &&
                            ((it as ReferenceInstruction).reference as? StringReference)?.string == "navigation_alert_options_setting"
                    }
                ) {
                    navSettingsMatches += cls.type to m
                }
            }
        }
        val (navOwner, navMethod) = navSettingsMatches.singleOrNull()
            ?: throw PatchException("Unlock speed-cam alerts: expected 1 Navigation Settings method, found ${navSettingsMatches.size}")
        val navMut = mutableClassDefBy(navOwner).methods.single {
            it.name == navMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;", "Ljava/lang/String;")
        }
        val navCode = navMut.implementation!!.instructions.toList()
        val strIdx = navCode.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string == "navigation_alert_options_setting"
        }
        val boolValIdx = (strIdx + 1 until minOf(navCode.size - 1, strIdx + 15)).firstOrNull { idx ->
            val ref = (navCode[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/lang/Boolean;" && ref.name == "booleanValue" &&
                navCode[idx + 1].opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Unlock speed-cam alerts: alert options Boolean gate not found in $navOwner->${navMethod.name}")
        val navReg = (navCode[boolValIdx + 1] as OneRegisterInstruction).registerA
        val hasNavGate = (boolValIdx + 2 until minOf(navCode.size, boolValIdx + 8)).any { idx ->
            navCode[idx].opcode == Opcode.IF_EQZ && (navCode[idx] as OneRegisterInstruction).registerA == navReg
        }
        if (!hasNavGate) {
            throw PatchException("Unlock speed-cam alerts: expected IF_EQZ on v$navReg after booleanValue() in $navOwner->${navMethod.name}")
        }
        navMut.addInstructions(
            boolValIdx + 2,
            """
                invoke-static/range { v$navReg .. v$navReg }, $UI_TWEAKS->overrideSpeedCamAlertsUnlocked(Z)Z
                move-result v$navReg
            """.trimIndent(),
        )

        // 2. Override the server flag guarding `navigation_play_speed_camera_full_audio_setting` in the speech builder.
        var fullAudioKey: FieldReference? = null
        classDefForEach { cls ->
            if (fullAudioKey != null || ownExtensionClass(cls.type)) return@classDefForEach
            if (cls.staticFields.count() < 50) return@classDefForEach
            val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                ?: return@classDefForEach
            for (i in ins.indices) {
                if (ins[i].opcode == Opcode.CONST_STRING &&
                    ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "navigation_play_speed_camera_full_audio_setting"
                ) {
                    val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                    if (sput != null) {
                        fullAudioKey = (ins[sput] as ReferenceInstruction).reference as FieldReference
                        break
                    }
                }
            }
        }
        val keyField = fullAudioKey
            ?: throw PatchException("Unlock speed-cam alerts: 'navigation_play_speed_camera_full_audio_setting' key not found")

        val speechMatches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == keyField.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "<clinit>" || m.parameterTypes.size != 1 || !m.returnType.startsWith("L")) continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == keyField.toString() }) {
                    speechMatches += cls.type to m
                }
            }
        }
        val (speechOwner, speechMethod) = speechMatches.singleOrNull()
            ?: throw PatchException("Unlock speed-cam alerts: expected 1 speed-cam audio builder, found ${speechMatches.size}")
        val speechMut = mutableClassDefBy(speechOwner).methods.single {
            it.name == speechMethod.name &&
                it.returnType == speechMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) == speechMethod.parameterTypes.map(CharSequence::toString)
        }
        val speechCode = speechMut.implementation!!.instructions.toList()
        val keyReadIdx = speechCode.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == keyField.toString()
        }
        val serverFlagIdx = (keyReadIdx - 1 downTo maxOf(0, keyReadIdx - 10)).firstOrNull { idx ->
            speechCode[idx].opcode == Opcode.IGET_BOOLEAN
        } ?: throw PatchException("Unlock speed-cam alerts: server flag IGET_BOOLEAN not found before ${keyField.name} in $speechOwner->${speechMethod.name}")
        val flagReg = (speechCode[serverFlagIdx] as TwoRegisterInstruction).registerA
        if (serverFlagIdx + 1 >= speechCode.size ||
            speechCode[serverFlagIdx + 1].opcode != Opcode.IF_EQZ ||
            (speechCode[serverFlagIdx + 1] as OneRegisterInstruction).registerA != flagReg
        ) {
            throw PatchException("Unlock speed-cam alerts: expected positive IF_EQZ gate after IGET_BOOLEAN in $speechOwner->${speechMethod.name}")
        }
        speechMut.addInstructions(
            serverFlagIdx + 1,
            """
                invoke-static/range { v$flagReg .. v$flagReg }, $UI_TWEAKS->overrideSpeedCamAlertsUnlocked(Z)Z
                move-result v$flagReg
            """.trimIndent(),
        )

        markZaxorPatched("unlockSpeedCamAlertsPatched")
    }
}
