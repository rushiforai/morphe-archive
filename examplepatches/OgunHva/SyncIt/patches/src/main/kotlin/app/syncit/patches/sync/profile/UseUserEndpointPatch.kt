package app.syncit.patches.sync.profile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.syncit.patches.sync.Constants.SYNC_FOR_REDDIT
import app.syncit.patches.sync.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/syncit/extension/ProfileEndpointPatch;"

/** The constructor every Reddit request is built through. */
internal val requestFingerprint = Fingerprint(
    definingClass = "Lx8/a;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "I",
        "Ljava/lang/String;",
        "Lcom/android/volley/Response${'$'}Listener;",
        "Lcom/android/volley/Response${'$'}ErrorListener;",
    ),
)

@Suppress("unused")
val useUserEndpointPatch = patch(
    name = "Use /user/ for profiles",
    description = "Rewrites the deprecated /u profile path to /user when a Reddit request is " +
            "built, which Reddit still serves. Safe beside another bundle's string-based fix."
) {
    compatibleWith(SYNC_FOR_REDDIT)

    dependsOn(sharedExtensionPatch)

    execute {
        val method = requestFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        val superIndex = instructions.indexOfFirst { instruction ->
            val reference = instruction.getReference<MethodReference>()
            reference?.definingClass == "Lcom/android/volley/Request;" &&
                    reference.name == "<init>" &&
                    reference.parameterTypes == listOf(
                        "I",
                        "Ljava/lang/String;",
                        "Lcom/android/volley/Response\$ErrorListener;",
                    )
        }
        check(superIndex >= 0) { "Could not find where the request URL is passed on." }

        // p3 is the URL every request constructor receives.
        method.addInstructions(
            superIndex,
            """
                invoke-static { p3 }, $EXTENSION_CLASS_DESCRIPTOR->fix(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
            """
        )
    }
}
