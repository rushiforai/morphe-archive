/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.parameterRegister
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Quick tags"
private const val EDIT_TEXT = "Landroid/widget/EditText;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"

internal const val QUICK_TAGS_HOOK =
    "$EXTENSION_PACKAGE/ui/QuickTags;->bind(${EDIT_TEXT}Landroid/view/View;$VIEW_GROUP)V"

/** The views Tumblr hands the class that runs a tag screen: the box, the suggestions, the tags, the error line and the drop area. */
private val TAG_VIEWS = listOf(EDIT_TEXT, "Landroidx/recyclerview/widget/RecyclerView;", VIEW_GROUP, "Landroid/widget/TextView;", VIEW_GROUP)

/** The gap between Tumblr's suggestions, which only that class asks for. A resource, so its name is kept. */
internal const val TAG_GAP = "advanced_post_options_tag_pill_space"

/**
 * Puts a row of the person's own tag sets on the screen that tags a post.
 *
 * One class runs both of Tumblr's tag screens, the full page and the sheet. Its setup takes the
 * [TAG_VIEWS] and spaces the suggestions by [TAG_GAP], and hands the first three of those views to
 * `QuickTags.bind` before anything else, while each is still in its own register.
 *
 * In Tumblr 47.6.0.109 that's `xhl.e` (2026-12-21).
 */
@Suppress("unused")
val quickTagsPatch = bytecodePatch(
    name = PATCH,
    description = "Adds a row of your own tag sets to the screen where you tag a post or reblog, so one tap puts a" +
        " whole set on it. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("quickTags")
        requireStatusMethod("quickTagRow")
        val setup = resolveTagScreen()
        setup.addInstructions(
            0,
            "invoke-static/range { ${setup.parameterRegister(0)} .. ${setup.parameterRegister(2)} }, $QUICK_TAGS_HOOK",
        )
        enableCapability("quickTagRow")
        enableStatus("quickTags")
    }
}

/** Whether the method sets up a tag screen: an instance method that starts with [TAG_VIEWS] and reads [TAG_GAP]. */
internal fun Method.setsUpTagScreen(): Boolean = !isStatic() && returnType == "V" &&
    parameterTypes.take(TAG_VIEWS.size).map(CharSequence::toString) == TAG_VIEWS &&
    instructionList().any { it.fieldRef()?.name == TAG_GAP }

/** Finds that setup and checks it before any edit. */
internal fun BytecodePatchContext.resolveTagScreen(): MutableMethod {
    requireExtensionHook(PATCH, QUICK_TAGS_HOOK)
    val found = mutableListOf<Method>()
    classDefForEach { owner ->
        if (!owner.type.startsWith(EXTENSION_ROOT)) found += owner.methods.filter { it.setsUpTagScreen() }
    }
    val setup = found.only(PATCH, "the method that sets up the tag screen")
    requireShape(PATCH, !setup.isJumpTarget(0), "the tag screen's setup jumps back to its start")
    return mutableOf(setup)
}
