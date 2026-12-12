package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Where Sync asks to become translucent, so that the screen behind goes on being drawn while a
 * post is dragged off it.
 *
 * <p>Matched on the name of the call it reaches for rather than on the class, which has no name
 * of its own left. The whole string is written down here, which is what a fingerprint string has
 * to be.
 */
internal val becomeTranslucentFingerprint = Fingerprint(
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    strings = listOf("convertToTranslucent"),
)

/** The same, where it asks to be an ordinary opaque activity again. */
internal val becomeOpaqueFingerprint = Fingerprint(
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    strings = listOf("convertFromTranslucent"),
)

/**
 * The application starting, which is the one moment before any activity exists -- so a watcher
 * registered here sees the subreddit window being created, and knows what it was opened over.
 * The class keeps its name, since the manifest names it.
 */
internal val applicationStartsFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/RedditApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal const val DRAG_ACTIVITY =
    "Lcom/laurencedawson/reddit_sync/ui/activities/BaseMaterialDragActivity;"

/**
 * Sync's helper for starting a screen, which makes the window it is started from opaque first
 * and then starts it. Found by doing exactly that: a cast to the drag activity, a call on it
 * taking nothing, and `startActivity`. The class and the method are the minifier's.
 */
internal val startsAnotherFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    custom = { method, _ ->
        val all = method.implementation?.instructions?.toList() ?: emptyList()
        all.any {
            it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == DRAG_ACTIVITY
        } && all.any {
            it.getReference<MethodReference>()?.let { called ->
                called.definingClass == DRAG_ACTIVITY && called.parameterTypes.isEmpty() &&
                    called.returnType == "V"
            } == true
        } && all.any {
            it.getReference<MethodReference>()?.name == "startActivity"
        }
    },
)
