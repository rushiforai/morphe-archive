package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.actions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val ACTIONS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/actions/SyncUpActions;"

/** Sync's own register of actions, which answers three questions about each number. */
private const val ACTIONS_MANAGER = "Lt7/b;"

private const val SHEET =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/ActionsBottomSheetFragment;"

/** What Sync's own method declares, and so what the fingerprint has to match. */
private const val ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"

/**
 * What the extension declares, which is the plain framework class rather than Sync's.
 *
 * <p><b>These two are not interchangeable.</b> A call is resolved by its exact descriptor, so
 * naming the parameter after the register's own type rather than after the declared one asks for
 * a method that does not exist — which compiles, patches and verifies, and throws
 * `NoSuchMethodError` the first time the instruction runs. That shipped once: every action in
 * the app, Sync's own included, stopped doing anything, because this hook is the first
 * instruction of the one method all of them go through.
 */
private const val EXTENSION_ACTIVITY = "Landroid/app/Activity;"

private const val FRAGMENT_MANAGER = "Landroidx/fragment/app/FragmentManager;"

/**
 * Lets this bundle offer actions of its own wherever Sync offers one of its own.
 *
 * <p>Sync keeps its actions as a numbered table and everything that offers one stores only the
 * number, so an action of ours is a number the table has never heard of. The three questions it
 * answers about a number — what it is called, what it draws with, whether it is turned on — are
 * answered for ours first, and so is the one that carries an action out.
 *
 * <p><b>Each of those has to be answered before Sync looks, not after.</b> The table throws
 * `RuntimeException("Unknown action")` for a number it does not know, so falling through would
 * take the app down rather than leaving the action undone.
 *
 * <p>Has no name, and so is not offered on its own: it is machinery, and what a reader chooses
 * is the action that uses it.
 */
internal val syncUpActionsPatch = bytecodePatch(
    description = "Lets the bundle offer actions of its own beside Sync's.",
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        // Every descriptor this patch injects, checked against what the extension actually
        // declares before a single instruction goes in. See `requireExtensionMethod`: a
        // descriptor that names the wrong parameter type compiles, patches and verifies, and
        // then throws `NoSuchMethodError` on a device — which is how every action in the app
        // was once left doing nothing at all.
        requireExtensionMethods(
            "$ACTIONS_CLASS_DESCRIPTOR->nameOf(I)Ljava/lang/String;",
            "$ACTIONS_CLASS_DESCRIPTOR->iconOf(I)I",
            "$ACTIONS_CLASS_DESCRIPTOR->ours(I)Z",
            "$ACTIONS_CLASS_DESCRIPTOR->perform($EXTENSION_ACTIVITY I)Z",
        )

        // More actions and Hide read are carried out with what Sync's floating button calls,
        // reached by name, so a build where either has moved fails here and not on a device.
        fun publicIn(type: String, name: String, parameters: String, returns: String) {
            classDefByOrNull(type)?.methods?.firstOrNull {
                it.name == name && it.returnType == returns &&
                    it.parameterTypes.joinToString("") == parameters &&
                    it.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value != 0
            } ?: throw PatchException("$type->$name($parameters)$returns is not there")
        }
        publicIn("Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/ActionsBottomSheetFragment;",
            "z4", "Landroid/content/Context;", "V")
        publicIn("Ln7/a;", "<init>", "", "V")
        publicIn("Lj9/a;", "a", "", "Lbd/b;")
        publicIn("Lbd/b;", "i", "Ljava/lang/Object;", "V")

        fun answer(named: String, returns: String, answering: String, answered: String) {
            Fingerprint(
                definingClass = ACTIONS_MANAGER,
                name = named,
                parameters = listOf("I"),
                returnType = returns,
            ).method.apply {
                if (implementation!!.registerCount < 2) {
                    throw PatchException("$named has no register to borrow")
                }
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p0 }, $ACTIONS_CLASS_DESCRIPTOR->$answering
                        $answered
                    """,
                    ExternalLabel("sync", getInstruction(0)),
                )
            }
        }

        answer(
            "h", "Ljava/lang/String;", "nameOf(I)Ljava/lang/String;",
            """
                move-result-object v0
                if-eqz v0, :sync
                return-object v0
            """.trimIndent(),
        )

        answer(
            "d", "I", "iconOf(I)I",
            """
                move-result v0
                if-eqz v0, :sync
                return v0
            """.trimIndent(),
        )

        answer(
            "f", "Z", "ours(I)Z",
            """
                move-result v0
                if-eqz v0, :sync
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // And what carries one out. The action's number is the fourth of five parameters, and
        // the method has locals to spare, so the answer is read into one of those.
        Fingerprint(
            definingClass = SHEET,
            name = "w4",
            parameters = listOf(ACTIVITY, FRAGMENT_MANAGER, "Ljava/lang/String;", "I", SHEET),
            returnType = "V",
        ).method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p3 }, $ACTIONS_CLASS_DESCRIPTOR->perform($EXTENSION_ACTIVITY I)Z
                    move-result v0
                    if-eqz v0, :sync
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
