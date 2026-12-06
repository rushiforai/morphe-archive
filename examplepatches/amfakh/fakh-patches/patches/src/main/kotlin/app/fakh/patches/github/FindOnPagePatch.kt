/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.FIND_ON_PAGE
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val FIND_ON_PAGE_MENU = "Lapp/fakh/extension/github/FindOnPage;"
private const val INFLATER = "Landroid/view/MenuInflater;"

/**
 * Sends every menu the app inflates through the extension, which adds Find on page to the repository, issue, pull
 * request and release menus (by the name of the menu resource) and then inflates the menu as before.
 */
private val menuInflateHookPatch = bytecodePatch {
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0
        // The extension's own inflate call stays, or it would call itself.
        methodsWith(methodCall(definingClass = INFLATER, name = "inflate")) { method, owner ->
            !owner.type.startsWith("Lapp/fakh/extension/") &&
                method.implementation?.instructions?.any { it.method.isInflate() } == true
        }.forEach { (classDef, method) ->
            val target = mutableClassDefBy(classDef.type).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes
            }
            target.instructions.withIndex().filter { it.value.method.isInflate() }.forEach { (index, call) ->
                val registers = when (call) {
                    is FiveRegisterInstruction -> "{ v${call.registerC}, v${call.registerD}, v${call.registerE} }"
                    is RegisterRangeInstruction ->
                        "/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }"
                    else -> throw PatchException("Find on page: unknown inflate call")
                }
                val form = if (call is RegisterRangeInstruction) "invoke-static$registers" else "invoke-static $registers"
                target.replaceInstruction(
                    index,
                    "$form, $FIND_ON_PAGE_MENU->inflate(${INFLATER}ILandroid/view/Menu;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Find on page: no menu is inflated")
    }
}

/** Whether this is `MenuInflater.inflate(int, Menu)`. */
private fun com.android.tools.smali.dexlib2.iface.reference.MethodReference?.isInflate() =
    this != null && definingClass == INFLATER && name == "inflate" &&
        parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/Menu;")

@Suppress("unused")
val findOnPagePatch = patch(
    name = "Add Find on page menu",
    description = "Adds Find on page to the menu of a repository, issue, pull request and file, and gives a release " +
        "one. It searches the README, description, comments and the text of a file, with the match count and buttons " +
        "for the previous and next match.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch, menuInflateHookPatch, fileMenuPatch)

    execute {
        register(FIND_ON_PAGE)
    }
}
