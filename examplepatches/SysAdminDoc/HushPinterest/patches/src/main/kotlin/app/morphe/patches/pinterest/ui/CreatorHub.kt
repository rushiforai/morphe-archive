/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The Creator Hub button's label. Only the method building your own profile's row of buttons reads it. */
internal const val CREATOR_HUB_TEXT = "creator_hub_entry_point_button_text"

/** The layout of the board suggestions card ("Keep track of what inspires you"). Only the card's view inflates it. */
internal const val BOARD_SUGGESTIONS_LAYOUT = "pin_cluster_carousel_layout"

internal const val CREATOR_HUB_HOOK = "$UI_HOOKS->creatorHubButton(Ljava/util/Collection;Ljava/lang/Object;)V"

/** The add(Object) at [index] of [method] puts the Creator Hub button, in register [button], into the list in [list]. */
internal class CreatorHubAdd(val method: Method, val index: Int, val list: Int, val button: Int)

private val LISTS = setOf("Ljava/util/ArrayList;", "Ljava/util/List;", "Ljava/util/Collection;")

/**
 * Where your own profile's row of buttons gets the Creator Hub button (14.46.0 `twe0.D3`, which
 * also adds Edit profile and the business assistant). The button is built from the Creator Hub
 * label and goes into the row's list by the plain add(Object) right after its constructor, whose
 * answer nothing reads. Throws when the build has no one such add.
 */
internal fun BytecodePatchContext.creatorHubAdd(what: String): CreatorHubAdd {
    val builders = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filterTo(builders) { method ->
            method.implementation != null && method.fields().any { it.name == CREATOR_HUB_TEXT && it.type == "I" }
        }
    }
    val builder = builders.one("$what: Creator Hub button")
    val body = builder.instructions()
    val text = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == CREATOR_HUB_TEXT }
    val label = (body[text] as OneRegisterInstruction).registerA
    val init = (text + 1 until body.size).firstOrNull { at ->
        val call = (body[at] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == "<init>" && label in body[at].passed()
    } ?: throw PatchException("$what: nothing builds a button from the Creator Hub label")
    val button = body[init].passed().first()
    val add = body.getOrNull(init + 1) as? FiveRegisterInstruction
    val call = (add as? ReferenceInstruction)?.reference as? MethodReference
    if (add == null || call == null || add.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE) ||
        call.name != "add" || call.parameters() != listOf("Ljava/lang/Object;") || call.returnType != "Z" ||
        call.definingClass !in LISTS || add.registerCount != 2 || add.registerD != button
    ) {
        throw PatchException("$what: the Creator Hub button doesn't go straight into a list")
    }
    if (body.getOrNull(init + 2)?.opcode in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE)) {
        throw PatchException("$what: something reads the Creator Hub button's add")
    }
    return CreatorHubAdd(builder, init + 1, add.registerC, add.registerD)
}

/**
 * The board suggestions card's view (14.46.0 `z8x`, a ConstraintLayout holding the title, the line
 * under it and the row of suggested boards). Every screen that shows the card, your profile's
 * boards and saved tabs among them, builds this one view. Throws when the build has no one such view.
 */
internal fun BytecodePatchContext.boardSuggestionsCard(what: String): ClassDef {
    val cards = mutableListOf<ClassDef>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        val inflates = owner.methods.any { method ->
            method.name == "<init>" && method.fields().any { it.name == BOARD_SUGGESTIONS_LAYOUT && it.type == "I" }
        }
        if (inflates) cards += owner
    }
    return cards.one("$what: board suggestions card")
}
