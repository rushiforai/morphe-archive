package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.handoff

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HANDOFF = "Lapp/morphe/extension/syncforreddit/ui/handoff/Handoff;"

/** Every screen of Sync's extends this one. */
private const val BASE_ACTIVITY = "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;"

private const val COMMENTS_FRAGMENT =
    "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"

/** Sync's link handler, which opens any Reddit address inside the app. */
private const val LINK_HANDLER =
    "Lcom/laurencedawson/reddit_sync/ui/activities/IntentActivity;"

private const val REQUEST_INFO = "Landroid/app/HandoffActivityDataRequestInfo;"
private const val DATA = "Landroid/app/HandoffActivityData;"

@Suppress("unused")
val handoffPatch = bytecodePatch(
    name = "Continue on another device",
    description = "On Android 17 and later, offers the post, subreddit, or picture open in Sync to " +
        "the reader's other devices with Handoff, opening it there in Sync, or in a browser where " +
        "Sync is not installed.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$HANDOFF->watch(Landroid/app/Application;)V",
            "$HANDOFF->commentsShown(Ljava/lang/Object;Landroid/view/View;)V",
            "$HANDOFF->dataFor(Landroid/app/Activity;)Ljava/lang/Object;",
            "$HANDOFF->arrived(Landroid/app/Activity;)V",
        )
        Fingerprint(definingClass = HANDOFF, name = "isPatchIncluded").method.returnEarly(true)

        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $HANDOFF->watch(Landroid/app/Application;)V",
        )

        // What Android asks a screen for when the reader picks it on another device. Overriding
        // a method of Android 17's is harmless below it: nothing there ever calls it.
        val base = mutableClassDefBy(BASE_ACTIVITY)
        if (base.methods.any { it.name == "onHandoffActivityDataRequested" }) {
            throw PatchException("Sync's screens already answer Handoff")
        }
        base.methods.add(
            ImmutableMethod(
                BASE_ACTIVITY,
                "onHandoffActivityDataRequested",
                listOf(ImmutableMethodParameter(REQUEST_INFO, null, null)),
                DATA,
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-static { p0 }, $HANDOFF->dataFor(Landroid/app/Activity;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, $DATA
                    return-object v0
                    """,
                )
            },
        )

        // A thread's comments as they are given their view, for the post's address: index 0
        // of onViewCreated, which nothing branches over.
        mutableClassDefBy(COMMENTS_FRAGMENT).methods.singleOrNull {
            it.name == "o2" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }?.addInstruction(
            0,
            "invoke-static { p0, p1 }, $HANDOFF->commentsShown(Ljava/lang/Object;Landroid/view/View;)V",
        ) ?: throw PatchException("No onViewCreated on the comments")

        // The link handler on the other device, given the address before it reads it.
        mutableClassDefBy(LINK_HANDLER).methods.singleOrNull {
            it.name == "onCreate" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
        }?.addInstruction(0, "invoke-static { p0 }, $HANDOFF->arrived(Landroid/app/Activity;)V")
            ?: throw PatchException("No onCreate on the link handler")
    }
}
