package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.comments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/comments/CollapseAnimation;"

private const val LEAVING_METHOD =
    "leaving(Landroid/view/View;Ljava/util/List;" +
        "Landroid/animation/TimeInterpolator;)Landroid/animation/ObjectAnimator;"

private const val ARRIVING_METHOD =
    "arriving(Landroid/view/View;Ljava/util/List;" +
        "Landroid/animation/TimeInterpolator;)Landroid/animation/ObjectAnimator;"

private const val REMEMBERING_METHOD = "remembering(Ljava/util/List;)V"

private const val SNAPSHOT_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/comments/CollapseSnapshot;"
private const val COLLAPSING_METHOD = "collapsing(Ljava/lang/Object;)V"

private const val AS_FAR_METHOD = "asFarAsTheRest(F)F"

private const val ANIMATORS =
    "Lcom/laurencedawson/reddit_sync/ui/util/animation/recycler/comments/"

/** The holder wrapper both animators are handed, which is what makes the base's method findable. */
private const val HOLDER = "Lob/b;"

/** One of an animator's two halves: the `ObjectAnimator` it gives a single row. */
private fun halfOf(animator: String, name: String) = Fingerprint(
    definingClass = "$ANIMATORS$animator;",
    name = name,
    parameters = listOf(HOLDER),
    returnType = "Landroid/animation/ObjectAnimator;",
)

/** Where an animator is told a row is going to be folded away or unfolded. */
private fun told(animator: String, name: String) = Fingerprint(
    definingClass = "$ANIMATORS$animator;",
    name = name,
    returnType = "Z",
)

/**
 * The base class's own dispatcher, named by nothing but its shape so the minified class holding
 * it does not have to be written down. It is the one place an easing curve is chosen, and it
 * chooses one only for the rows being moved.
 */
private val dispatchesOneRowFingerprint = Fingerprint(
    name = "getObjectAnimator",
    parameters = listOf(HOLDER, "I"),
    returnType = "Landroid/animation/Animator;",
)

/**
 * The base class's own lookup from a phase to the list it keeps for it, which names all three
 * lists in one method -- so the rows being moved are located without the minified class that
 * holds them being written down, and a build where that field moved fails here rather than on a
 * device.
 */
private val keepsEachPhaseFingerprint = Fingerprint(
    name = "getPendingList",
    parameters = listOf("I"),
    returnType = "Ljava/util/ArrayList;",
)

/**
 * The whole of a fold, which is where the rows being moved are still all in hand. The base class
 * is the one that holds them, so it is found by holding them: the name is the framework's and
 * every other `ItemAnimator` in the app answers to it.
 */
private val runsAPassFingerprint = Fingerprint(
    name = "runPendingAnimations",
    parameters = emptyList(),
    returnType = "V",
    custom = { _, classDef -> classDef.fields.any { it.name == "mPendingMoves" } },
)

/** A field of the base class's, read off an instruction that already names it. */
private fun Method.theFieldCalled(wanted: String, opcode: Opcode): String {
    val field = instructions.firstOrNull {
        it.opcode == opcode && it.getReference<FieldReference>()?.name == wanted
    }?.getReference<FieldReference>()
        ?: throw PatchException("$name does not name $wanted")

    return "${field.definingClass}->${field.name}:${field.type}"
}

/**
 * The curve the moved rows are given. Two curves over one distance are in different places
 * mid-flight, so this is read off the base rather than chosen: it is the whole of what keeps the
 * folding block's bottom edge against the rows moving to meet it on every frame.
 */
private fun Method.theEasing(): String {
    val setsIt = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            it.getReference<MethodReference>()?.name == "setInterpolator"
    }
    if (setsIt < 0) throw PatchException("the base chooses no easing curve")

    for (at in setsIt - 1 downTo 0) {
        val instruction = instructions.elementAt(at)
        if (instruction.opcode == Opcode.NEW_INSTANCE) {
            return instruction.getReference<TypeReference>()?.type
                ?: throw PatchException("the easing curve has no type")
        }
    }
    throw PatchException("the base's easing curve is not built where it is set")
}

@Suppress("unused")
val collapseAnimationPatch = bytecodePatch(
    name = "Stop comments ghosting as a thread folds",
    description = "Collapsing or expanding a comment draws the thread twice over for a moment, " +
        "one copy sliding across the other. Compresses the comments being folded away or " +
        "unfolded into the space they occupy, so nothing is ever drawn over anything.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$LEAVING_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$ARRIVING_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$REMEMBERING_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$AS_FAR_METHOD",
            "$SNAPSHOT_CLASS_DESCRIPTOR->$COLLAPSING_METHOD",
        )

        // The moment a thread says it is about to collapse a comment, while the row still shows
        // its body: a picture is taken to fill the gap the body leaves while the fold closes it.
        Fingerprint(definingClass = SNAPSHOT_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.apply {
                addInstructions(0, """
                    const/4 v0, 0x1
                    return v0
                """)
            }
        val collapsing = mutableClassDefBy(
            "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"
        ).methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.instructions.any { instruction ->
                    instruction.opcode == Opcode.CONST_STRING && instruction
                        .getReference<com.android.tools.smali.dexlib2.iface.reference.StringReference>()
                        ?.string == "Setting CollapseAnimation"
                }
        } ?: throw PatchException("A thread no longer says when it is about to collapse")
        collapsing.addInstructions(0,
            "invoke-static { p0 }, $SNAPSHOT_CLASS_DESCRIPTOR->$COLLAPSING_METHOD")

        val easing = dispatchesOneRowFingerprint.method.theEasing()

        val moving = keepsEachPhaseFingerprint.method
            .theFieldCalled("mPendingMoves", Opcode.IGET_OBJECT)

        // The rows below the block are taken down as the pass opens, because the base class
        // **clears the list it is holding them in** between building the removals and building
        // the additions. A collapse is built in the first of those and could read them where they
        // lay; an expand is built in the last and found an empty list, so it fell back to pinning
        // the block's bottom edge and grew the comments upwards out of it -- backwards, and
        // exactly what a reader sees. Nothing is held between one fold and the next: what is kept
        // is two numbers a row, not the row.
        runsAPassFingerprint.method.addInstructions(
            0,
            """
            iget-object         v0, p0, $moving
            invoke-static       { v0 }, $EXTENSION_CLASS_DESCRIPTOR->$REMEMBERING_METHOD
            """,
        )

        // **Each animator has exactly one half that fades a row where it stands, and that half
        // is the whole of the bug.** The base class pre-translates every *moved* row to where it
        // came from and animates the translation back to zero, so those are right. The subtree
        // is the add or the remove, and both animators fade it in place at its full height -- so
        // it stands still while every row below slides through it.
        //
        // Measured on a four-deep chain: parent at y 0-100, subtree at 100-280, rows below
        // starting at 280 and ending at 100. Halfway through, the rows below are drawn at 190
        // and the subtree is still at 100-280, so 190-280 holds two legible comments. Note that
        // *translating* the subtree only relocates that -- moved up by its own height it covers
        // 10-100 of the parent instead, the same ninety pixels. What removes it is compressing
        // the block into the space there actually is, which the extension does with the holders
        // the base is still holding in the list it was told them through.
        // **The halves this patch does not stand in for send their rows the wrong distance.**
        // Sync starts an arriving row at `mRemovalHeight` and sends a departing one to
        // `mAdditionsHeight` -- the block's own height, where everything below a fold travels
        // the block *and* the tapped comment's body. Those rows are therefore drawn the body's
        // height out of step with the rows beside them for the whole fold, which on a thread
        // whose parent carried a code block was two comments over one another, 92 to 162 pixels
        // of it, in the middle of the screen. Each method reads that height once, through a
        // single `int-to-float`, so the answer is corrected in the register it lands in and
        // nothing else about either method moves.
        listOf(
            "CommentsCollapseAnimator" to "getAddAnimator",
            "CommentsExpandAnimator" to "getRemoveAnimator",
        ).forEach { (animator, half) ->
            halfOf(animator, half).method.apply {
                val widened = instructions.withIndex().filter { (_, it) ->
                    it.opcode == Opcode.INT_TO_FLOAT
                }
                if (widened.size != 1) {
                    throw PatchException(
                        "$animator.$half widens ${widened.size} numbers, not one",
                    )
                }

                val (at, instruction) = widened.first()
                val register = (instruction as OneRegisterInstruction).registerA

                addInstructions(
                    at + 1,
                    """
                    invoke-static       { v$register }, $EXTENSION_CLASS_DESCRIPTOR->$AS_FAR_METHOD
                    move-result         v$register
                    """,
                )
            }
        }

        listOf(
            Triple("CommentsCollapseAnimator", "getRemoveAnimator", LEAVING_METHOD),
            Triple("CommentsExpandAnimator", "getAddAnimator", ARRIVING_METHOD),
        ).forEach { (animator, half, extensionMethod) ->
            val folding = if (half == "getRemoveAnimator") {
                told(animator, "animateRemove").method
                    .theFieldCalled("mPendingRemovals", Opcode.IGET_OBJECT)
            } else {
                told(animator, "animateAdd").method
                    .theFieldCalled("mPendingAdditions", Opcode.IGET_OBJECT)
            }

            halfOf(animator, half).method.apply {
                val itemView = theFieldCalled("itemView", Opcode.IGET_OBJECT)

                addInstructions(
                    0,
                    """
                    iget-object         v0, p1, $itemView
                    iget-object         v1, p0, $folding
                    new-instance        v2, $easing
                    invoke-direct       { v2 }, $easing-><init>()V
                    invoke-static       { v0, v1, v2 }, $EXTENSION_CLASS_DESCRIPTOR->$extensionMethod
                    move-result-object  v0
                    return-object       v0
                    """,
                )
            }
        }
    }
}
