package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.notifications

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
    "Lapp/morphe/extension/syncforreddit/ui/notifications/LiveDownloads;"
private const val NOTIFY =
    "Landroid/app/NotificationManager;->notify(ILandroid/app/Notification;)V"
private const val PERMISSION = "android.permission.POST_PROMOTED_NOTIFICATIONS"

/**
 * The method that posts a download's progress: `AbstractDownloadMediaJob`, which keeps its name,
 * taking the words, the total, and how far it has got, and setting a progress bar.
 */
internal val downloadProgressFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/jobs/media/AbstractDownloadMediaJob;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I", "I"),
    strings = listOf(" - ", "job_uid"),
)

private val liveDownloadsResourcesPatch = resourcePatch(
    description = "Asks for the permission a Live Update needs.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val asked = document.getElementsByTagName("uses-permission")
            val already = (0 until asked.length).any {
                (asked.item(it) as Element).getAttribute("android:name") == PERMISSION
            }
            if (!already) {
                val permission = document.createElement("uses-permission")
                permission.setAttribute("android:name", PERMISSION)
                manifest.insertBefore(permission, document.getElementsByTagName("application").item(0))
            }
        }
    }
}

@Suppress("unused")
val liveDownloadsPatch = bytecodePatch(
    name = "Show downloads as a Live Update",
    description = "Shows a download's progress at the top of the notifications, on the lock " +
            "screen, and in the status bar, on Android 16 and later.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, liveDownloadsResourcesPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        downloadProgressFingerprint.method.apply {
            val posted = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    instruction.getReference<MethodReference>()?.toString() == NOTIFY
            }
            if (posted.size != 1) {
                throw PatchException("Expected the download's progress to be posted once, found ${posted.size}")
            }
            val (at, instruction) = posted.single()
            val call = instruction as FiveRegisterInstruction
            replaceInstruction(
                at,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
            )
        }
    }
}
