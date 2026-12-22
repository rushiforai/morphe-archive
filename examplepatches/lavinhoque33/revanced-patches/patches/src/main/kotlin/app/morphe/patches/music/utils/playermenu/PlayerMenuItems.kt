/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.utils.playermenu

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.misc.fix.proto.parseByteArrayMethodRef
import app.morphe.patches.shared.misc.fix.proto.protoDefaultInstanceFingerprint
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findFreeRegister
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** The highest register an `invoke-static { vN }` instruction can use. */
private const val MAX_INVOKE_REGISTER = 15

/**
 * A part of the player menu that the app version does not have.
 */
internal class MissingMenuPart(part: String) : Exception(part)

private fun <T : Any> T?.orMissing(part: String): T = this ?: throw MissingMenuPart(part)

private fun requireMenuPart(condition: Boolean, part: String) {
    if (!condition) throw MissingMenuPart(part)
}

/**
 * All the places in the app that add an item of a patch to the player menu and handle its click.
 * Found before the app is changed, as the app is only changed if all of them exist.
 */
internal class PlayerMenuHooks(
    val appItems: Match,
    val menuItemDefaultInstance: FieldReference,
    val parseMenuItem: MutableMethod,
    val itemClick: Match,
    val clickItemField: FieldReference,
    val clickRegister: Int
)

private fun Method.instructionAt(index: Int) = implementation!!.instructions.elementAt(index)

/**
 * Patches that add an item must depend on the proto library fix, which finds the parser of the menu item.
 *
 * @throws MissingMenuPart If the app version lacks a part of the player menu. The app is unchanged then.
 */
internal fun BytecodePatchContext.findPlayerMenuHooks(): PlayerMenuHooks {
    val appItems = PlayerMenuAppItemsFingerprint.matchOrNull().orMissing("app items method")
    val menuItemType = appItems.instructionMatches.last().methodReference.returnType
    val menuItemDefaultInstance = protoDefaultInstanceFingerprint(menuItemType).matchOrNull()
        .orMissing("menu item default instance")
        .instructionMatches.first().fieldReference

    // An item of another patch moves the returns, but it leaves their registers as they are.
    val returnRegisters = appItems.originalMethod.findInstructionIndicesReversed(Opcode.RETURN_OBJECT)
        .map { index -> (appItems.originalMethod.instructionAt(index) as OneRegisterInstruction).registerA }
    requireMenuPart(returnRegisters.isNotEmpty(), "app items return")
    requireMenuPart(returnRegisters.all { it <= MAX_INVOKE_REGISTER }, "app items return registers")

    val parseMenuItem = parseByteArrayMethodRef.get().orMissing("proto parser")

    val itemClick = MenuItemClickFingerprint.matchOrNull().orMissing("menu item click method")
    val clickItemField = itemClick.instructionMatches.first().fieldReference
    val clickRegister = findClickRegister(itemClick.originalMethod)

    return PlayerMenuHooks(
        appItems,
        menuItemDefaultInstance,
        parseMenuItem,
        itemClick,
        clickItemField,
        clickRegister
    )
}

/**
 * @return A register to read the menu item of the clicked view into,
 * which the click method writes to before it reads from it.
 */
private fun findClickRegister(clickMethod: Method): Int {
    val register = try {
        clickMethod.findFreeRegister(0)
    } catch (_: IllegalArgumentException) {
        throw MissingMenuPart("free register in the menu item click")
    }
    requireMenuPart(register <= MAX_INVOKE_REGISTER, "menu item click register")

    return register
}

/**
 * Builds the method that adds the item of an extension to the items that the app adds to the player menu.
 * It returns the items that it gets if the extension has no item to add.
 *
 * @param definingClass The class of the method that creates the items.
 * @param extensionClass The extension class with `get<name>MenuItem` and `add<name>MenuItem`.
 * @param name The name of the item in the names of the extension methods.
 * @param menuItemDefaultInstance The default instance of the menu item type of the app.
 * @param parseMenuItem The method that parses a menu item from bytes.
 */
internal fun buildAddMenuItemMethod(
    definingClass: String,
    extensionClass: String,
    name: String,
    menuItemDefaultInstance: String,
    parseMenuItem: String
): MutableMethod = ImmutableMethod(
    definingClass,
    "patch_add${name}MenuItem",
    listOf(ImmutableMethodParameter("Ljava/util/List;", null, null)),
    "Ljava/util/List;",
    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(3),
).toMutable().apply {
    val addItem = "$extensionClass->add${name}MenuItem(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;"

    addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $extensionClass->get${name}MenuItem(Ljava/util/List;)[B
            move-result-object v0
            if-eqz v0, :no_item
            sget-object v1, $menuItemDefaultInstance
            invoke-static { v1, v0 }, $parseMenuItem
            move-result-object v0
            invoke-static { p0, v0 }, $addItem
            move-result-object p0
            :no_item
            return-object p0
        """
    )
}

/**
 * Adds an item of an extension to the items that the app adds to the end of the player menu.
 *
 * The extension class has these injection points:
 * - `byte[] get<name>MenuItem(List)`: the menu item renderer, or null if the menu gets no item.
 * - `List add<name>MenuItem(List, Object)`: the items with the parsed item added.
 * - `void onMenuItemClick(Object)`: called with the item renderer of every clicked menu item.
 */
internal fun PlayerMenuHooks.addMenuItem(extensionClass: String, name: String) {
    val addMenuItemMethod = buildAddMenuItemMethod(
        appItems.classDef.type,
        extensionClass,
        name,
        menuItemDefaultInstance.toString(),
        parseMenuItem.toString()
    )
    appItems.classDef.methods.add(addMenuItemMethod)

    appItems.method.apply {
        // The returns are read from the method as it is now, as an item of another patch can have moved them.
        // Highest index first, so the indices of the others stay the same.
        findInstructionIndicesReversed(Opcode.RETURN_OBJECT).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            // A branch can jump to the return, so the code goes at the label of the return.
            addInstructionsAtControlFlowLabel(
                index,
                """
                    invoke-static { v$register }, $addMenuItemMethod
                    move-result-object v$register
                """
            )
        }
    }

    // The item has no command, so the app only closes the menu when it is clicked.
    itemClick.method.addInstructions(
        0,
        """
            iget-object v$clickRegister, p0, $clickItemField
            invoke-static { v$clickRegister }, $extensionClass->onMenuItemClick(Ljava/lang/Object;)V
        """
    )
}
