/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_FEED_GOLD
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import app.zaxor.patches.shared.isParamIntactBefore
import com.android.tools.smali.dexlib2.Opcode

private const val BOOK = "Lapp/zaxor/extension/locket/LocketFriendBook;"
private const val STRING = "Ljava/lang/String;"

private fun dataClass(prefix: String) =
    Fingerprint(name = "toString", returnType = STRING, strings = listOf(prefix))

private val fetchedUserFingerprint = dataClass("FetchedUser(uid=")

/** Display-only models as (text prefix, name parameter, first name parameter). None is written back to disk. */
private val displayModels = listOf(
    Triple(dataClass("UserDisplayProfile(uid="), 2, 3),
    Triple(dataClass("GroupPersonProfile(uid="), 2, 4),
    Triple(dataClass("PersonOption(userId="), 2, 4),
)

val locketFriendBookPatch = bytecodePatch(
    // Unpublished until nicknames are checked across every screen that shows a friend.
    name = null,
    description = "Give friends private nicknames and open their original avatar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied("lk_kx_friend_book")
        // The fetched model is cached to disk, so it is only read, never renamed.
        val recorded = mutableClassDefBy(fetchedUserFingerprint.method.definingClass).methods
            .filter { it.name == "<init>" }.sumOf { it.recordFetchedUser() }
        check(recorded > 0) { "No fetched user constructor can report itself" }
        displayModels.forEach { (fingerprint, name, firstName) ->
            mutableClassDefBy(fingerprint.method.definingClass).methods.single { method ->
                method.name == "<init>" && method.parameterTypes.size >= 5 &&
                    method.parameterTypes.all { it.toString() == STRING }
            }.applyNicknames(name, firstName)
        }
    }
}

/** Returns how many exits were hooked. Some constructors reuse `this` for a temporary; those are left alone. */
internal fun MutableMethod.recordFetchedUser(): Int {
    val exits = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID && isParamIntactBefore(0, it.index) }
        .map { it.index }
    // A range call reaches `this` in any register and needs no free one.
    exits.asReversed().forEach { addInstructions(it, "invoke-static/range {p0 .. p0}, $BOOK->fetched(Ljava/lang/Object;)V") }
    return exits.size
}

/** `p1` is the user id in all three models. Must run before the constructor reads its parameters. */
internal fun MutableMethod.applyNicknames(name: Int, firstName: Int) {
    check(implementation!!.registerCount <= 16) { "Name parameters are out of reach" }
    addInstructions(
        0,
        """
            invoke-static {p1, p$name}, $BOOK->displayName($STRING$STRING)$STRING
            move-result-object p$name
            invoke-static {p1, p$firstName}, $BOOK->displayName($STRING$STRING)$STRING
            move-result-object p$firstName
        """.trimIndent(),
    )
}
