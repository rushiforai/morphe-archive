package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/share/ShareActions;"
private const val RECEIVER_CLASS =
    "app.morphe.extension.syncforreddit.ui.share.ShareActionReceiver"
private const val CHOOSER =
    "Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"

/**
 * `RedditHelper`, which every share of a post, a comment, or a link goes through. Found by the
 * words it says after copying an address, since its name is the minifier's.
 */
internal val redditHelperFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("URL copied to clipboard"),
    custom = { _, classDef -> classDef.sourceFile == null || classDef.sourceFile == "RedditHelper.java" },
)

private val shareActionsResourcesPatch = resourcePatch(
    description = "Declares the receiver that carries out a copy chosen in the share sheet.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val receiver = document.createElement("receiver")
            receiver.setAttribute("android:name", RECEIVER_CLASS)
            receiver.setAttribute("android:exported", "false")
            application.appendChild(receiver)
        }
    }
}

@Suppress("unused")
val shareActionsPatch = bytecodePatch(
    name = "Sync's actions in the share sheet",
    description = "Adds Open in browser, Copy title, and Copy as Markdown to the top of " +
            "Android's share sheet when sharing from Sync, on Android 14 and later.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, shareActionsResourcesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        var replaced = 0
        redditHelperFingerprint.classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.toString() == CHOOSER
            }.forEach { (at, instruction) ->
                val call = instruction as FiveRegisterInstruction
                redditHelperFingerprint.classDef.let {
                    mutableClassDefBy(it).methods.first { mutable ->
                        mutable.name == method.name && mutable.parameterTypes == method.parameterTypes
                    }.replaceInstruction(
                        at,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$EXTENSION_CLASS_DESCRIPTOR->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
                    )
                }
                replaced++
            }
        }
        // A post, a link, and anything else; Sync has shared through exactly these three.
        if (replaced < 3) {
            throw PatchException("Expected Sync's three ways of sharing, found $replaced")
        }
    }
}
