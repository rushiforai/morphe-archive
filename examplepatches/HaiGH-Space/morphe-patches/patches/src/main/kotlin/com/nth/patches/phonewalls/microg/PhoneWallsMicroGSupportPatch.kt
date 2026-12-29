package com.nth.patches.phonewalls.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.nth.patches.phonewalls.shared.PhoneWallsConstants.COMPATIBILITY_PHONEWALLS
import com.nth.patches.shared.misc.microg.MICROG_SIGN_IN_DESCRIPTION
import com.nth.patches.shared.misc.microg.microGAuthPatch
import com.nth.patches.shared.misc.microg.microGVersionOption
import com.nth.patches.shared.misc.microg.playServicesCredentialProviderPatch

private const val GMS_CORE_SIGN_IN_CLASS = "Lcom/nth/patches/extension/microg/GmsCoreSignIn;"

private fun String.toJavaClassName(): String =
    removePrefix("L").removeSuffix(";").replace('/', '.')

@Suppress("unused")
val phoneWallsMicroGSupportPatch = patch(
    name = "MicroG Support",
    description = MICROG_SIGN_IN_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHONEWALLS)
    microGVersionOption()
    dependsOn(
        microGAuthPatch,
        playServicesCredentialProviderPatch,
    )

    execute {
        val customCredentialType = CustomCredentialCtorFingerprint.originalClassDef.type
        val credentialResponseType = GetCredentialResponseConverterFingerprint.originalMethod.returnType
        val cancelExceptionType = GetCredentialCancelExceptionFingerprint.originalClassDef.type

        val placeholders = mapOf(
            "<custom-credential-class>" to customCredentialType.toJavaClassName(),
            "<credential-response-class>" to credentialResponseType.toJavaClassName(),
            "<cancel-exception-class>" to cancelExceptionType.toJavaClassName(),
        )

        val signInClass = mutableClassDefBy(GMS_CORE_SIGN_IN_CLASS)
        placeholders.forEach { (placeholder, className) ->
            val method = signInClass.methods.single { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        insn.getReference<StringReference>()?.string == placeholder
                } == true
            }
            method.implementation!!.instructions.forEachIndexed { idx, insn ->
                if ((insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                    insn.getReference<StringReference>()?.string == placeholder
                ) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    method.replaceInstruction(idx, "const-string v$reg, \"$className\"")
                }
            }
        }

        val onGetCredentialMethod = PlayServicesOnGetCredentialFingerprint.method
        onGetCredentialMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1, p2, p4, p5 }, $GMS_CORE_SIGN_IN_CLASS->tryGetGoogleIdCredential(Landroid/content/Context;Ljava/lang/Object;Ljava/util/concurrent/Executor;Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :continue_original
                return-void
            """.trimIndent(),
            ExternalLabel("continue_original", onGetCredentialMethod.getInstruction(0)),
        )

        PhoneWallsGoogleSignInFallbackFingerprint.matchOrNull()?.let { match ->
            val instanceOfMatch = match.instructionMatches.first()
            val register = (instanceOfMatch.instruction as OneRegisterInstruction).registerA
            match.method.addInstruction(instanceOfMatch.index + 1, "const/4 v$register, 0x0")
        }
    }
}
