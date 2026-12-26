/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireLocals
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Hide badges beside names"
internal const val NAME_BADGES_HOOK = "$EXTENSION_PACKAGE/ui/NameBadges;->hidden()Z"

/** A blog's badges as Tumblr's models keep them, and how many of their pictures a place may show. Both names are kept. */
internal const val BADGE_ACCESSORIES = "Lcom/tumblr/rumblr/model/premiumold/TumblrmartAccessories;"
internal const val BADGE_ICON_LIMIT = "Lcom/tumblr/rumblr/model/premiumold/InteractionBadgeIconLimit;"

/** Tumblr's badge helper: [icons] lists the pictures to draw after a name, [header] says whether a post's header shows any. */
internal class NameBadgeSites(val icons: Method, val header: Method)

/**
 * Tumblr draws a blog's badges after its name through one helper class. Its `(accessories,
 * limit) -> List` method lists the badge pictures for a name, and every place that draws them after
 * a name reads that list: replies, the conversation title, the messages inbox, message requests,
 * and the span builder a post's header and a reblog's header call. Its one other
 * `(accessories) -> Z` that doesn't go through that list says whether a header shows badges at all;
 * on yes the header adds a space and then the pictures.
 *
 * Both ask [NAME_BADGES_HOOK] first thing. On true the list comes back empty and the header check
 * says no, so the name is drawn alone, in its usual place, with its usual tap. A blog's own page
 * draws its badges in a row of its own, which reads the badges directly, so it stays.
 *
 * In Tumblr 47.7.0.108 the helper is `se1`, the list `h` and the header check `l` (2026-12-25).
 */
@Suppress("unused")
val hideNameBadgesPatch = bytecodePatch(
    name = PATCH,
    description = "Leaves the badges out after blog names in posts, replies and messages. A blog's own page still shows" +
        " its badges. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideNameBadges")
        requireStatusMethod("nameBadges")
        hookNameBadges(resolveNameBadges())
        enableCapability("nameBadges")
        enableStatus("hideNameBadges")
    }
}

internal fun BytecodePatchContext.resolveNameBadges(): NameBadgeSites {
    requireExtensionHook(PATCH, NAME_BADGES_HOOK)
    val lists = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filterTo(lists) { method ->
            method.isStatic() && method.returnType == "Ljava/util/List;" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(BADGE_ACCESSORIES, BADGE_ICON_LIMIT)
        }
    }
    val icons = lists.only(PATCH, "the list of badge pictures after a name")
    val header = classDefBy(icons.definingClass).methods.filter { method ->
        method.isStatic() && method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(BADGE_ACCESSORIES) &&
            method.instructionList().none { step -> step.methodRef()?.sameAs(icons) == true }
    }.only(PATCH, "the check whether a post's header shows badges")
    return NameBadgeSites(icons, header)
}

/** Puts both questions in, after checking both methods can take them, so a refusal leaves neither half in. */
internal fun BytecodePatchContext.hookNameBadges(found: NameBadgeSites) {
    val icons = mutableOf(found.icons)
    val header = mutableOf(found.header)
    for (method in listOf(icons, header)) {
        requireShape(PATCH, !method.isJumpTarget(0), "Tumblr's code jumps back to the start of ${method.name}")
        method.requireLocals(PATCH, 1)
    }
    icons.badgesFirst(
        """
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
            return-object v0
        """,
    )
    header.badgesFirst(
        """
            const/4 v0, 0x0
            return v0
        """,
    )
}

/** Asks [NAME_BADGES_HOOK] first thing and runs [answer] when it says true; on false Tumblr's code runs as it was. */
private fun MutableMethod.badgesFirst(answer: String) {
    addInstructions(
        0,
        """
            invoke-static {}, $NAME_BADGES_HOOK
            move-result v0
            if-eqz v0, :hush_badges
            $answer
        """,
        ExternalLabel("hush_badges", getInstruction(0)),
    )
}
