package app.polishapps.patches.gg.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_GG
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val manifestPatch = privacyManifestPatch(
    COMPATIBILITY_GG,
    extraFlags = mapOf("firebase_sessions_enabled" to "false"),
)

private const val PUSH_DIAGNOSTICS = "Lpl/gadugadu/push/diagnostics/PushDiagnosticsWork;"

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks Firebase Analytics, Crashlytics, Sessions and the ML Kit usage logs, stops the reports about " +
        "delivered push notifications (network type, charging state, GG number) and removes the advertising ID " +
        "permissions. Push notifications are left on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GG)

    dependsOn(manifestPatch)

    execute {
        // The worker hands the report to a suspend function that posts it to mobile.gadu-gadu.pl and returns
        // whether that worked. Report success, so the job finishes instead of retrying.
        val worker = methodIn(PUSH_DIAGNOSTICS, "work") { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 1
        }
        val sender = worker.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { reference ->
                reference.returnType == "Ljava/lang/Object;" && reference.parameterTypes.size == 3 &&
                    reference.parameterTypes.take(2).map { it.toString() } ==
                    listOf("Landroid/content/Context;", "Ljava/lang/String;")
            }
            ?: throw PatchException("$PUSH_DIAGNOSTICS: report sender not found")
        methodIn(sender.definingClass, "push report sender") { method ->
            method.name == sender.name && method.returnType == sender.returnType &&
                method.parameterTypeNames() == sender.parameterTypes.map { it.toString() }
        }.prependReturn(
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
