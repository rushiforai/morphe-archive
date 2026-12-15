package io.github.oyste

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val PACKAGE = "com.Slack"

internal val slack = Compatibility(
    packageName = PACKAGE,
    name = "Slack",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x4A154B
)

private const val PICKER_FEATURE = "Lslack/services/reaction/picker/impl/featureflags/EmojiPickerFeature;"

@Suppress("unused")
val customEmojiPatch = patch(
    name = "Create custom emoji",
    description = "Shows Slack’s native Add custom emoji action when a search in the emoji picker has no matches.",
    default = true
) {
    compatibleWith(slack)

    execute {
        // The optimizer can move the provider between classes. Match its exact job instead.
        // Never replace the shared isEnabled method or a caller that also checks permissions.
        val provider = Fingerprint(
            returnType = "Z",
            filters = listOf(
                fieldAccess(
                    definingClass = PICKER_FEATURE,
                    type = PICKER_FEATURE,
                    name = "ANDROID_UPLOAD_CUSTOM_EMOJI",
                    opcode = Opcode.SGET_OBJECT
                ),
                methodCall(name = "isEnabled", returnType = "Z"),
                opcode(Opcode.MOVE_RESULT),
                opcode(Opcode.RETURN)
            )
        ).matchAllOrNull()?.singleOrNull { match ->
            val code = match.originalMethod.implementation!!.instructions.toList()
            code.size == 4 &&
                (code[2] as OneRegisterInstruction).registerA == (code[3] as OneRegisterInstruction).registerA
        } ?: error("Cannot identify Slack’s native emoji upload switch. Try the original Slack 26.12.10.0 APKM.")

        // Only the picker feature result changes. Slack handles media policy, workspace
        // permissions, sign-in, image selection, cropping and upload in its own code.
        val result = provider.instructionMatches[2]
        val register = (result.instruction as OneRegisterInstruction).registerA
        provider.method.replaceInstruction(result.index, "const/16 v$register, 0x1")
    }
}
