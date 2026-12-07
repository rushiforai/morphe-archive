package app.morphe.patches.ghome.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.ghome.misc.extension.sharedExtensionPatch
import app.morphe.patches.ghome.shared.Constants.COMPATIBILITY_GOOGLE_HOME
import app.morphe.patches.shared.gms.applyGmsCoreSupport
import app.morphe.patches.shared.gms.gmsCoreManifestPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference


/**
 * SHA-1 of Google Home's original signing certificate (Google's, before key rotation),
 * which GmsCore reports to Google.
 */
private const val GOOGLE_HOME_SIGNATURE = "24bb24c05e47e0aefa68a58a766179d9b613a600"

/** The account check result: toString "AccountCapabilityResult(result=". */
internal object AccountCapabilityResultFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("AccountCapabilityResult(result=")),
)

/** The notification SDK's android ID reader: string "Failed to get android ID.". */
internal object NotificationAndroidIdFingerprint : Fingerprint(
    returnType = "J",
    parameters = listOf(),
    filters = listOf(string("Failed to get android ID.")),
)

/** The Home service device loader: string "devices(enableMultipart=". */
internal object HomeServiceDevicesFingerprint : Fingerprint(
    filters = listOf(string("devices(enableMultipart=")),
)

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Uses GmsCore (microG) instead of Google Play services, so you can sign in to " +
            "the patched app. Requires GmsCore to be installed. Some features that need Google " +
            "Play services may not work.",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_HOME)

    dependsOn(
        gmsCoreManifestPatch(COMPATIBILITY_GOOGLE_HOME.packageName!!, GOOGLE_HOME_SIGNATURE),
        sharedExtensionPatch,
    )

    execute {
        applyGmsCoreSupport()

        // GmsCore reports every account as restricted (a school account), which blocks sign-in.
        val resultClass = mutableClassDefBy(AccountCapabilityResultFingerprint.originalMethod.definingClass)
        resultClass.methods.first { it.name == "<init>" && it.parameterTypes.firstOrNull() == "I" }
            .addInstructions(
                0,
                """
                    invoke-static { p1 }, Lapp/morphe/extension/ghome/gms/AccountCapabilityPatch;->accountCheckResult(I)I
                    move-result p1
                """
            )

        // GmsCore's settings provider has no android ID: the notification SDK's registration is
        // rejected without one, and camera notifications never arrive.
        NotificationAndroidIdFingerprint.method.apply {
            val contextField = mutableClassDefBy(definingClass).fields.first { it.type == "Landroid/content/Context;" }
            addInstructions(
                0,
                """
                    iget-object v0, p0, $definingClass->${contextField.name}:Landroid/content/Context;
                    invoke-static { v0 }, Lapp/morphe/extension/ghome/gms/AndroidIdPatch;->androidId(Landroid/content/Context;)J
                    move-result-wide v0
                    return-wide v0
                """
            )
        }

        // GmsCore has no Home service: don't wait 20 seconds for it on every start.
        // The loader's request wrapper (request, name, fallback, int, boolean) reads the wait (a Duration).
        val loaderClass = mutableClassDefBy(HomeServiceDevicesFingerprint.originalMethod.definingClass)
        val wrapper = loaderClass.methods.single {
            it.parameterTypes.size == 5 && it.parameterTypes[1] == "Ljava/lang/String;" &&
                it.parameterTypes[3] == "I" && it.parameterTypes[4] == "Z" && it.parameterTypes[0] != "Ljava/lang/String;"
        }
        val durationCall = wrapper.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).returnType == "Lj\$/time/Duration;"
        }
        check(durationCall >= 0) { "Home service wait not found" }
        val register = wrapper.getInstruction<OneRegisterInstruction>(durationCall + 1).registerA
        wrapper.addInstructions(
            durationCall + 2,
            """
                invoke-static { v$register }, Lapp/morphe/extension/ghome/gms/HomeServiceTimeoutPatch;->timeout(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, Lj${'$'}/time/Duration;
            """
        )
    }
}
