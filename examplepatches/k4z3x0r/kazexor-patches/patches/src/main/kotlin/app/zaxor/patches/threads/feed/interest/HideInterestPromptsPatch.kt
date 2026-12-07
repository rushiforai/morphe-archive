/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457.0.0.57.74 (2026-11-30).
 */
package app.zaxor.patches.threads.feed.interest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.classesNoted
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.holdsNote
import app.zaxor.patches.threads.misc.extension.noteSites
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags

private const val PATCH = "Hide interest prompts"
internal const val INTEREST_PROMPTS = "$EXTENSION_PACKAGE/feed/InterestPrompts;"

/** The note Compose keeps for the function that draws the card. */
internal const val SEE_MORE_SEE_LESS_ROW = "com.instagram.barcelona.feed.post.ui.SeeMoreSeeLessRow (SeeMoreSeeLessRow.kt:178)"

/**
 * Hides the "Interested in this post?" card under posts, and "Is this relevant to your search?" in
 * search (#34).
 *
 * Threads builds a post from a list of parts, and the card is one of them: a title, two buttons
 * (Interested and Not interested, or Yes and No) and an X, all drawn by one Compose function Threads
 * calls SeeMoreSeeLessRow. That function asks the extension first thing whether to draw, and returns
 * before drawing anything when the answer is no, so the card takes no room and the post below moves
 * up. Nothing is tapped or sent: the card's buttons simply aren't there.
 *
 * The function is found by the note Compose compiled into it, has to hold that note once and be the
 * only method that does, and has to be a static void function with a local register to spare, or the
 * patch refuses rather than cutting into the wrong code.
 */
@Suppress("unused")
val hideInterestPromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Takes away the \"Interested in this post?\" card under posts, and \"Is this relevant to your " +
        "search?\" in search. Nothing is answered for you. On by default. Turn it off in Threads X0R settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideInterestPrompts")
        val method = interestPromptFunction()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $INTEREST_PROMPTS->show()Z
                move-result v0
                if-nez v0, :draw
                return-void
            """,
            ExternalLabel("draw", method.getInstruction(0)),
        )
        enableStatus("hideInterestPrompts")
    }
}

/** The one Compose function holding the card's note, checked so an early return can go in first thing. */
internal fun BytecodePatchContext.interestPromptFunction(): MutableMethod {
    val method = classesNoted(SEE_MORE_SEE_LESS_ROW)
        .flatMap { it.methods }
        .filter { it.holdsNote(SEE_MORE_SEE_LESS_ROW) }
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" }
        .singleOrPatchException("$PATCH: the interest prompt, the method holding \"$SEE_MORE_SEE_LESS_ROW\"")
    val mutable = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
    val sites = mutable.implementation!!.instructions.noteSites(SEE_MORE_SEE_LESS_ROW)
    if (sites.size != 1) {
        throw PatchException("$PATCH: ${method.definingClass}->${method.name} holds \"$SEE_MORE_SEE_LESS_ROW\" ${sites.size} times, not once")
    }
    if (!AccessFlags.STATIC.isSet(mutable.accessFlags) || mutable.returnType != "V") {
        throw PatchException("$PATCH: ${method.definingClass}->${method.name}, the interest prompt, isn't a static void function")
    }
    mutable.requireLocals(PATCH, 1)
    return mutable
}
