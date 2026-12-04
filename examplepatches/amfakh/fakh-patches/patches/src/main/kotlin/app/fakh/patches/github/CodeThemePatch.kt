/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.CODE_THEME
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CODE_THEMES = "Lapp/fakh/extension/github/CodeThemes;"

/**
 * Colors the app and its highlighted code with a VS Code color theme, one for light mode and one for dark mode. The
 * app's colors come from the hooks Material You uses; this patch adds the colors of code.
 *
 * GitHub sends highlighted code as HTML. The app's tag handler gives each kind of token a color resource, such as `k`
 * for keywords, and reads it with `Context.getColor`. Every such read in the handler asks the extension instead, which
 * answers with the chosen theme's color or the resource's own.
 */
@Suppress("unused")
val codeThemePatch = patch(
    name = "Color theme",
    description = "Colors the app and its code with VS Code color themes from Open VSX (Android 12+), one per mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Theme")
    dependsOn(themeColorsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(CODE_THEME)

        // The tag handler is the class that knows the tag "ghplsr", a string token of the highlighted HTML.
        val handler = methodsWith(string("ghplsr")) { _, classDef ->
            classDef.interfaces.contains("Landroid/text/Html\$TagHandler;")
        }.map { it.first.type }.distinct().singleOrNull()
            ?: throw PatchException("The app's code tag handler not found")

        var replaced = 0
        mutableClassDefBy(handler).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (ref.definingClass != "Landroid/content/Context;" || ref.name != "getColor") return@forEachIndexed
                val call = when (instruction.opcode) {
                    Opcode.INVOKE_VIRTUAL -> (instruction as FiveRegisterInstruction).let {
                        "invoke-static { v${it.registerC}, v${it.registerD} }"
                    }
                    Opcode.INVOKE_VIRTUAL_RANGE -> (instruction as RegisterRangeInstruction).let {
                        "invoke-static/range { v${it.startRegister} .. v${it.startRegister + 1} }"
                    }
                    else -> return@forEachIndexed
                }
                method.replaceInstruction(index, "$call, $CODE_THEMES->color(Landroid/content/Context;I)I")
                replaced++
            }
        }
        if (replaced == 0) throw PatchException("The colors of the code tag handler not found")
    }
}
