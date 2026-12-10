package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.report

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.api.redditCredentialsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/report/ReportReasons;"

private const val OFFER_METHOD =
    "offer(Landroid/app/Activity;Landroidx/fragment/app/FragmentManager;Lxa/d;)V"

private const val CHOSE_METHOD = "chose(Ljava/lang/String;)Z"

/** Reads what a row says, which is how ours are told from Sync's own. */
private const val OPTION_SAYS_METHOD = "b"

/** The empty box Sync opens to ask for a reason. */
private const val REPORT_BOX_CLASS = "Lt9/y1;"

private const val FRAGMENT_CLASS = "Landroidx/fragment/app/Fragment;"

private const val ACTIVITY_CLASS = "Landroidx/fragment/app/FragmentActivity;"

private const val POST_CLASS = "Lxa/d;"

@Suppress("unused")
val reportReasonsPatch = bytecodePatch(
    name = "Offer reasons when reporting",
    description = "Offers the subreddit's own rules and Reddit's site-wide reasons when " +
            "reporting a post, and sends the one chosen as the reason Reddit records. Sync " +
            "only ever asks for a reason to be typed.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, redditCredentialsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        postMoreSheetFingerprint.method.apply {
            // Where Report is answered: the empty box is named, then shown.
            val names = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_CLASS &&
                        it.getReference<TypeReference>()?.type == REPORT_BOX_CLASS
            }
            if (names < 0) {
                throw PatchException("Found nowhere that the report box is opened")
            }

            val shows = instructions.withIndex().drop(names).first { (_, instruction) ->
                instruction.getReference<MethodReference>()?.definingClass == "Ls9/g;"
            }.index

            // The sheet asks the fragment for its activity elsewhere in this same method, which
            // is where the name of that call is read from rather than written down: it belongs
            // to androidx and the minifier renames it with every build.
            val asksForItsActivity = instructions.firstNotNullOfOrNull {
                it.getReference<MethodReference>()?.takeIf { reference ->
                    reference.definingClass == FRAGMENT_CLASS &&
                            reference.returnType == ACTIVITY_CLASS &&
                            reference.parameterTypes.isEmpty()
                }?.name
            } ?: throw PatchException("The sheet never asks for its activity")

            // And the post itself, asked of the sheet the same way it asks a moment later.
            val asksForItsPost = instructions.firstNotNullOfOrNull {
                it.getReference<MethodReference>()?.takeIf { reference ->
                    reference.definingClass == definingClass &&
                            reference.returnType == POST_CLASS &&
                            reference.parameterTypes.isEmpty()
                }?.name
            } ?: throw PatchException("The sheet never asks for its post")

            val call = getInstruction<FiveRegisterInstruction>(shows)
            val sheet = call.registerC.let { _ ->
                // The sheet is the receiver of those two calls, not of the show itself, which
                // is static. It is the method's own `this`, which is the last parameter
                // register of an instance method taking none of its own.
                implementation!!.registerCount - 1 - (parameters.size)
            }

            if (sheet > 15 || call.registerD > 15 || call.registerE > 15) {
                throw PatchException("The report is opened from registers a call cannot reach")
            }

            // The sheet manager is already in the second register of the show and is wanted,
            // so the other two are the scratch: everything after this jumps away.
            addInstructions(
                shows,
                """
                    invoke-virtual { v$sheet }, $FRAGMENT_CLASS->$asksForItsActivity()$ACTIVITY_CLASS
                    move-result-object v${call.registerC}
                    invoke-virtual { v$sheet }, $definingClass->$asksForItsPost()$POST_CLASS
                    move-result-object v${call.registerE}
                """
            )

            replaceInstruction(
                shows + 4,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->$OFFER_METHOD"
            )
        }

        // And the sheet's own answer to a tapped row, so that a row of ours is acted on rather
        // than handed to the moderator tools it belongs to.
        reasonChosenFingerprint.method.apply {
            val registers = implementation!!.registerCount
            val sheet = registers - 2
            val row = registers - 1
            if (row > 15) {
                throw PatchException("The row is in v$row, which a call cannot reach")
            }
            // A local, not the row it is handed: every local is undefined until the method
            // writes it, so one can be borrowed at the very start and the method will set it
            // again before it reads it. Writing to the row instead leaves Sync's own code
            // reading a boolean where its object was, which patches cleanly and then fails
            // verification the moment the sheet is opened.
            if (registers < 3) {
                throw PatchException("The sheet answers a tap with no register to borrow")
            }
            val scratch = 0

            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$OPTION_SAYS_METHOD()Ljava/lang/String;
                    move-result-object v$scratch
                    invoke-static { v$scratch }, $EXTENSION_CLASS_DESCRIPTOR->$CHOSE_METHOD
                    move-result v$scratch
                    if-eqz v$scratch, :sync
                    invoke-virtual { v$sheet }, Lt9/z1;->x3()V
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
