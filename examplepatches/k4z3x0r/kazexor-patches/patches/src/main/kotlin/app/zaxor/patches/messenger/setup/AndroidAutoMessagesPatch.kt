// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/AndroidAutoMessagesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Android Auto CarExtender + structural gate (0 hardcoded MC IDs)

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.SYSTEM_CALLS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val androidAutoMessagesPatch = bytecodePatch(
    name = "Android Auto messages",
    description = "Unlocks Android Auto messaging notifications and appends the invisible Mark-as-Read action required for car readout and reply (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.ANDROID_AUTO_MESSAGES)
        var carExtenderTarget: Pair<String, String>? = null
        var carGateTarget: Pair<String, String>? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if (carExtenderTarget == null &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    "car_conversation" in strs &&
                    "android.car.EXTENSIONS" in strs
                ) {
                    carExtenderTarget = cls.type to m.hookId()
                }
                if (carGateTarget == null && "add_android_auto_extension" in strs) {
                    carGateTarget = cls.type to m.hookId()
                }
            }
        }

        var hooked = 0
        carExtenderTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val extStrIdx = code.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "android.car.EXTENSIONS"
            }
            if (extStrIdx >= 0) {
                val putIdx = (extStrIdx + 1 until minOf(code.size, extStrIdx + 6)).firstOrNull { j ->
                    ((code[j] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                        "Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V"
                }
                if (putIdx != null) {
                    val extrasReg = code[putIdx].invokeRegisters().firstOrNull()
                    if (extrasReg != null) {
                        m.addInstruction(
                            putIdx + 1,
                            "invoke-static/range {v$extrasReg .. v$extrasReg}, $SYSTEM_CALLS_CLASS->enrichCarExtensionBundle(Landroid/os/Bundle;)V",
                        )
                        hooked++
                    }
                }
            }
        }

        carGateTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val markerIdx = code.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "add_android_auto_extension"
            }
            if (markerIdx > 0) {
                val ifIdx = (markerIdx - 1 downTo maxOf(0, markerIdx - 8)).firstOrNull { j ->
                    code[j].opcode == Opcode.IF_EQZ &&
                        j >= 2 &&
                        code[j - 1].opcode == Opcode.MOVE_RESULT &&
                        (code[j - 1] as OneRegisterInstruction).registerA == (code[j] as OneRegisterInstruction).registerA &&
                        ((code[j - 2] as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.returnType == "Z" && ref.parameterTypes.lastOrNull()?.toString() == "J"
                        } == true
                }
                if (ifIdx != null) {
                    val flagReg = (code[ifIdx] as OneRegisterInstruction).registerA
                    m.addInstructions(
                        ifIdx,
                        """
                            invoke-static/range {v$flagReg .. v$flagReg}, $SYSTEM_CALLS_CLASS->allowCarExtension(Z)Z
                            move-result v$flagReg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        if (hooked < 2) {
            throw PatchException("Messenger androidAutoMessages: Expected 2 CarExtender/gate hooks, got $hooked")
        }
    }
}
