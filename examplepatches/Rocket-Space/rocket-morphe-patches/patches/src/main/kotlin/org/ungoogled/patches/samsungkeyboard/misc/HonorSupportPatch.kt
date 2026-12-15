package org.ungoogled.patches.samsungkeyboard.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.ungoogled.patches.samsungkeyboard.SamsungKeyboardConstants.COMPATIBILITY_SAMSUNG_KEYBOARD

private const val DEVICE_ID = "SM-S918B"
private const val CSC = "OXM"

@Suppress("unused")
val honorSupportPatch = bytecodePatch(
    name = "Rocket: Honor (MagicOS) support",
    description = "Makes Samsung Keyboard usable on Honor phones, including Samsung's language pack downloads.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SAMSUNG_KEYBOARD)
    dependsOn(enableNonOneUiPatch)

    execute {
        fun Any.methodRef() = ((this as? ReferenceInstruction)?.reference as? MethodReference)
        fun Any.fieldRef() = ((this as? ReferenceInstruction)?.reference as? FieldReference)
        fun Any.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

        fun MutableMethod.replaceBody(body: String) {
            removeInstructions(implementation!!.instructions.count())
            addInstructions(0, body)
        }

        val service = mutableClassDefBy("Lwj/i;")

        val deviceId = service.methods.firstOrNull { method ->
            method.returnType == "Ljava/lang/String;" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.let { instructions ->
                    instructions.any {
                        it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.let { f ->
                            f.definingClass == "Landroid/os/Build;" && f.name == "MODEL"
                        } == true
                    } && instructions.any { it.stringRef() == "SAMSUNG-" }
                } == true
        } ?: throw PatchException("wj.i device model method not found")
        deviceId.replaceBody(
            """
                const-string v0, "$DEVICE_ID"
                return-object v0
            """,
        )

        val csc = service.methods.firstOrNull { method ->
            method.returnType == "Ljava/lang/String;" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any {
                    it.methodRef()?.let { m -> m.definingClass == "Lem/b;" && m.name == "P2" } == true
                } == true
        } ?: throw PatchException("wj.i csc method not found")
        csc.replaceBody(
            """
                const-string v0, "$CSC"
                return-object v0
            """,
        )

        val voice = mutableClassDefBy("Lyx/a;")
        val update = voice.methods.firstOrNull { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.let { instructions ->
                    instructions.any {
                        it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.let { f ->
                            f.definingClass == "Lyx/a;" && f.name == "p"
                        } == true
                    }
                } == true
        } ?: throw PatchException("yx.a voice feature update not found")
        val instructions = update.implementation!!.instructions.toList()
        var forced = 0
        for (index in instructions.indices) {
            val check = instructions[index].methodRef() ?: continue
            if (check.definingClass != "Lyj/u;" || check.name != "d") continue
            val result = instructions.getOrNull(index + 1) ?: continue
            if (result.opcode != Opcode.MOVE_RESULT) continue
            val register = (result as OneRegisterInstruction).registerA
            update.replaceInstruction(
                index + 1,
                if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1",
            )
            forced++
        }
        if (forced == 0) throw PatchException("yx.a speech feature check not found")

        val enabled = voice.methods.firstOrNull {
            it.name == "isEnabled" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("yx.a.isEnabled not found")
        enabled.replaceBody(
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        val available = voice.methods.firstOrNull {
            it.name == "F" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("yx.a.F not found")
        available.replaceBody(
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        val component = mutableClassDefBy("Lcom/samsung/android/honeyboard/icecone/multimodal/component/MultiModalVoiceComponent;")
        val modalState = component.methods.firstOrNull {
            it.name == "getModalState" && it.returnType == "I" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("MultiModalVoiceComponent.getModalState not found")
        modalState.replaceBody(
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
