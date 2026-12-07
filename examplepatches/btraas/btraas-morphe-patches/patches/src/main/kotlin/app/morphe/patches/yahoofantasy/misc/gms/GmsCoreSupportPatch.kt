package app.morphe.patches.yahoofantasy.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.gms.applyGmsCoreSupport
import app.morphe.patches.shared.gms.gmsCoreManifestPatch
import app.morphe.patches.yahoofantasy.misc.extension.sharedExtensionPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.patches.yahoofantasy.shared.Constants.YAHOO_FANTASY_PACKAGE_NAME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY = "Landroid/app/Activity;"
private const val COMPONENT_ACTIVITY = "Landroidx/activity/ComponentActivity;"
private const val GET_CREDENTIAL_EXCEPTION = "Landroidx/credentials/exceptions/GetCredentialException;"
private const val AUTHORIZATION_REQUEST = "Lcom/google/android/gms/auth/api/identity/AuthorizationRequest;"
private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/GmsCoreSupportPatch;"

/** SHA-1 of the certificate Yahoo Fantasy is signed with, which GmsCore reports to Google. */
private const val YAHOO_FANTASY_SIGNATURE = "bef32362c09f50807e025fad8e1f78a8c34a3805"

/** The app's Google sign-in: picks the account, then asks for access to it. */
internal object GoogleSignInFingerprint : Fingerprint(
    filters = listOf(string("post authentication: GoogleIdTokenParsingException: ")),
)

/**
 * androidx.credentials' check for the Android 14 Credential Manager, which signs in through the real
 * Google Play services of the phone. GmsCore is not part of it, so the Play services provider of
 * androidx.credentials has to be used instead, as on Android 13 and older.
 */
internal object CredentialManagerAvailableFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFrameworkImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Uses GmsCore (microG) instead of Google Play services, so Sign in with Google " +
            "works in the patched app. Requires GmsCore to be installed.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(
        gmsCoreManifestPatch(YAHOO_FANTASY_PACKAGE_NAME, YAHOO_FANTASY_SIGNATURE),
        sharedExtensionPatch,
    )

    execute {
        applyGmsCoreSupport()

        CredentialManagerAvailableFingerprint.method.returnEarly(false)

        // Name the picked account in the request for access to it (see the extension for why).
        GoogleSignInFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                instruction.opcode.let { it == Opcode.INVOKE_DIRECT || it == Opcode.INVOKE_DIRECT_RANGE } &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == AUTHORIZATION_REQUEST && it.name == "<init>"
                    }
            }
            check(index >= 0) { "No request for account access found" }
            val requestRegister = getInstruction(index).let { instruction ->
                (instruction as? RegisterRangeInstruction)?.startRegister
                    ?: (instruction as FiveRegisterInstruction).registerC
            }
            addInstruction(
                index + 1,
                "invoke-static/range { v$requestRegister .. v$requestRegister }, $EXTENSION_CLASS->setPickedAccount(Ljava/lang/Object;)V"
            )

            // Explain a failed sign-in, which the app does not show: call the extension at the start
            // of the handler that catches androidx.credentials' GetCredentialException.
            val handlerAddress = implementation!!.tryBlocks.flatMap { it.exceptionHandlers }
                .first { it.exceptionType == GET_CREDENTIAL_EXCEPTION }.handlerCodeAddress
            var address = 0
            val moveExceptionIndex = instructions.indexOfFirst { instruction ->
                (address == handlerAddress).also { address += instruction.codeUnits }
            }
            val moveException = getInstruction<OneRegisterInstruction>(moveExceptionIndex)
            check(moveException.opcode == Opcode.MOVE_EXCEPTION) { "Unexpected sign-in failure handler" }
            addInstruction(
                moveExceptionIndex + 1,
                "invoke-static/range { v${moveException.registerA} .. v${moveException.registerA} }, " +
                    "$EXTENSION_CLASS->onSignInFailed(Ljava/lang/Object;)V"
            )

            addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onSignInStarted(Ljava/lang/Object;Landroid/content/Context;)V"
            )
        }

        // The app starts GmsCore's screens (sign-in, and the consent for the Google account's data)
        // with a PendingIntent that GmsCore made. Android 14 and newer need the sender to allow that,
        // which this does for each such start.
        var replaced = 0
        for (target in listOf(ACTIVITY, COMPONENT_ACTIVITY)) {
            Fingerprint(
                filters = listOf(
                    methodCall(
                        definingClass = target,
                        name = "startIntentSenderForResult",
                        parameters = listOf(
                            "Landroid/content/IntentSender;", "I", "Landroid/content/Intent;",
                            "I", "I", "I", "Landroid/os/Bundle;",
                        ),
                    )
                )
            ).matchAllOrNull()?.forEach { match ->
                // The extension's own helper makes this call; replacing it would call itself forever.
                if (match.method.definingClass == EXTENSION_CLASS) return@forEach
                match.method.apply {
                    instructions.indices.reversed().forEach { index ->
                        val instruction = getInstruction(index)
                        if (instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEach
                        val reference = (instruction as ReferenceInstruction).reference as MethodReference
                        if (reference.definingClass != target || reference.name != "startIntentSenderForResult") return@forEach
                        val call = instruction as RegisterRangeInstruction
                        replaceInstruction(
                            index,
                            "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }, " +
                                "$EXTENSION_CLASS->startIntentSenderForResult(Landroid/app/Activity;" +
                                "Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V"
                        )
                        replaced++
                    }
                }
            }
        }
        check(replaced > 0) { "No start of GmsCore screens found" }
    }
}
