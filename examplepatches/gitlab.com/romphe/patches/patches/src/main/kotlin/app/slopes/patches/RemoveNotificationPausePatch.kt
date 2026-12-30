package app.slopes.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val requiredNotificationCommands = setOf("command_pause", "command_resume", "command_end")

// Builds both the Android < 36 custom RemoteViews notification and the Android
// 16+ promoted Live Update notification in one method (2026.21: Ll17;->g).
private val recordingNotificationBuilderFingerprint = Fingerprint(
    returnType = "Landroid/app/Notification;",
    custom = { method, _ ->
        if (method.parameterTypes.size != 1) {
            false
        } else {
            val strings = method.implementation?.instructions
                ?.asSequence()
                ?.filter { it.opcode == Opcode.CONST_STRING }
                ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                ?.toSet()
                .orEmpty()
            requiredNotificationCommands.all { it in strings }
        }
    },
)

@Suppress("unused")
val removeNotificationPausePatch = patch(
    name = "Remove notification pause action",
    description = "Removes the Pause action from the ongoing recording notification and Live Update while keeping Resume and End.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Slopes",
            packageName = "com.consumedbycode.slopes",
            appIconColor = 0x1565C0,
            targets = listOf(
                AppTarget(version = "2026.21", versionCode = 3915, isExperimental = false, minSdk = 32),
                AppTarget(version = "2026.22", versionCode = 4091, isExperimental = false, minSdk = 32),
                AppTarget(version = "2026.23", versionCode = 4131, isExperimental = false, minSdk = 32),
            ),
        ),
    )

    execute {
        val supported = mapOf(
            "2026.21" to "3915",
            "2026.22" to "4091",
            "2026.23" to "4131",
        )
        if (packageMetadata.packageName != "com.consumedbycode.slopes" ||
            supported[packageMetadata.versionName] != packageMetadata.versionCode
        ) {
            throw PatchException(
                "Remove notification pause action supports only Slopes 2026.21 (version code 3915), " +
                    "2026.22 (version code 4091), and 2026.23 (version code 4131).",
            )
        }

        val method = recordingNotificationBuilderFingerprint.matchAll(1..1).single().method
        val instructions = method.implementation!!.instructions.toList()

        val pauseMatches = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "command_pause"
        }
        if (pauseMatches.size != 1) {
            throw PatchException("Unexpected Pause action count in the recording notification builder.")
        }

        val startIndex = pauseMatches.single().index
        if (startIndex + 5 >= instructions.size) {
            throw PatchException("Unexpected Pause action sequence in the recording notification builder.")
        }

        val i0 = instructions[startIndex]
        val i1 = instructions[startIndex + 1]
        val i2 = instructions[startIndex + 2]
        val i3 = instructions[startIndex + 3]
        val i4 = instructions[startIndex + 4]
        val i5 = instructions[startIndex + 5]

        val cmdReg = (i0 as? OneRegisterInstruction)?.registerA
        val requestCodeReg = (i1 as? OneRegisterInstruction)?.registerA
        val titleResReg = (i2 as? OneRegisterInstruction)?.registerA
        val actionMethod = (i3 as? ReferenceInstruction)?.reference as? MethodReference
        val invokeAction = i3 as? FiveRegisterInstruction
        val actionReg = (i4 as? OneRegisterInstruction)?.registerA
        val addMethod = (i5 as? ReferenceInstruction)?.reference as? MethodReference
        val invokeAdd = i5 as? FiveRegisterInstruction

        val validActionCall = actionMethod?.definingClass == method.definingClass &&
            invokeAction?.registerCount == 4 &&
            when (actionMethod.parameterTypes) {
                listOf("I", "I", "Ljava/lang/String;") ->
                    invokeAction.registerD == titleResReg &&
                        invokeAction.registerE == requestCodeReg &&
                        invokeAction.registerF == cmdReg

                listOf("Ljava/lang/String;", "I", "I") ->
                    invokeAction.registerD == cmdReg &&
                        invokeAction.registerE == titleResReg &&
                        invokeAction.registerF == requestCodeReg

                else -> false
            }

        val valid = i0.opcode == Opcode.CONST_STRING &&
            i1.opcode == Opcode.CONST_16 &&
            i2.opcode == Opcode.CONST &&
            i3.opcode == Opcode.INVOKE_VIRTUAL &&
            validActionCall &&
            i4.opcode == Opcode.MOVE_RESULT_OBJECT &&
            i5.opcode == Opcode.INVOKE_VIRTUAL &&
            addMethod?.definingClass == "Ljava/util/ArrayList;" &&
            addMethod.name == "add" &&
            addMethod.parameterTypes == listOf("Ljava/lang/Object;") &&
            addMethod.returnType == "Z" &&
            invokeAdd?.registerCount == 2 &&
            invokeAdd.registerD == actionReg

        if (!valid) {
            throw PatchException("Unexpected Pause action sequence in the recording notification builder.")
        }

        method.removeInstructions(startIndex, 6)
    }
}
