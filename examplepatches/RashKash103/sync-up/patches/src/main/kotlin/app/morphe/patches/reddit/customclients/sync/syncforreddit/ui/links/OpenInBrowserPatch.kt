package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/links/OpenInBrowser;"

private const val AIM_VIEW_METHOD = "aim(Landroid/content/Context;Landroid/content/Intent;)V"
private const val AIM_TAB_METHOD =
    "aim(Landroid/content/Context;Landroid/net/Uri;Landroid/content/Intent;)Z"

@Suppress("unused")
val openInBrowserPatch = bytecodePatch(
    name = "Fix Open in browser",
    description = "Opens Reddit and Imgur links in a browser when Open in browser, or any " +
            "other way out of the app, is used, instead of opening them in Sync again.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$AIM_VIEW_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$AIM_TAB_METHOD",
        )

        // The bare ACTION_VIEW. It is built and then handed to Sync's own starter, which makes
        // the window opaque and sets the flags; the request is aimed just before that, so
        // whatever else rewrote the address at the top of the method has already run.
        viewOutsideFingerprint.method.apply {
            val starts = indexOfFirstInstructionOrThrow {
                val reference = getReference<MethodReference>()
                opcode == Opcode.INVOKE_STATIC &&
                    reference?.parameterTypes?.map { it.toString() } ==
                    listOf("Landroid/content/Context;", "Landroid/content/Intent;")
            }
            val call = getInstruction<FiveRegisterInstruction>(starts)
            if (call.registerC > 15 || call.registerD > 15) {
                throw PatchException("The request is started from registers a call cannot reach")
            }
            addInstruction(
                starts,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->$AIM_VIEW_METHOD",
            )
        }

        // The Custom Tab. Its request is the one Intent field of the tab object, which the
        // method already reads for the incognito extra; it is read again just before the launch.
        openInCustomTabFingerprint.method.apply {
            val launches = indexOfFirstInstructionOrThrow {
                val reference = getReference<MethodReference>()
                opcode == Opcode.INVOKE_VIRTUAL &&
                    reference?.returnType == "V" &&
                    reference.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/content/Context;", "Landroid/net/Uri;")
            }
            val launch = getInstruction<FiveRegisterInstruction>(launches)
            val tab = launch.registerC
            val context = launch.registerD
            val uri = launch.registerE

            val requestIndex = indexOfFirstInstructionOrThrow {
                val reference = getReference<FieldReference>()
                opcode == Opcode.IGET_OBJECT &&
                    reference?.type == "Landroid/content/Intent;" &&
                    reference.definingClass ==
                    getInstruction(launches).getReference<MethodReference>()!!.definingClass
            }
            val requestField = getInstruction(requestIndex).getReference<FieldReference>()!!
            // The register the method reads that field into is free again by the launch: it is
            // only ever used to put the incognito extra on.
            val scratch = getInstruction<TwoRegisterInstruction>(requestIndex).registerA
            if (scratch in listOf(tab, context, uri) || maxOf(scratch, tab, context, uri) > 15) {
                throw PatchException("No free register to read the tab's request into")
            }

            // Where the extension showed Android's chooser itself, Sync's launch is stepped over.
            addInstructionsWithLabels(
                launches,
                """
                    iget-object v$scratch, v$tab, $requestField
                    invoke-static { v$context, v$uri, v$scratch }, $EXTENSION_CLASS_DESCRIPTOR->$AIM_TAB_METHOD
                    move-result v$scratch
                    if-nez v$scratch, :chosen
                """,
                ExternalLabel("chosen", getInstruction(launches + 1)),
            )
        }
    }
}
