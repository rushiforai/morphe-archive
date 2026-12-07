package dev.mozkey.panta.patches.engine

import com.akshaykadam.pixelboard.patches.gboard.shared.addHelperMethodIfMissing
import com.akshaykadam.pixelboard.patches.gboard.shared.isMethodReference
import com.akshaykadam.pixelboard.patches.gboard.shared.mutableClass
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.addInstructions
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import dev.mozkey.panta.patches.extension.pantaExtensionCarrierPatch

internal const val LATIN_IME_CLASS = "Lcom/android/inputmethod/latin/LatinIME;"
private const val INPUT_CONNECTION_TYPE = "Landroid/view/inputmethod/InputConnection;"
private const val SOFT_COMMIT_CLASS = "Ldev/mozkey/bridge/SoftCommit;"
private const val FIX_SELECTION_REF = "$SOFT_COMMIT_CLASS->fixSelection(IIIIII)I"
private const val FIXED_CAND_END_REF = "$SOFT_COMMIT_CLASS->fixedCandEnd()I"
private const val WRAP_IC_REF = "$SOFT_COMMIT_CLASS->wrap($INPUT_CONNECTION_TYPE)$INPUT_CONNECTION_TYPE"

internal val mozkeySoftCommitPatch = bytecodePatch(
    description = "Hook LatinIME InputConnection and onUpdateSelection for Mozkey soft commit.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(pantaExtensionCarrierPatch)

    execute {
        val latinIme = mutableClass(LATIN_IME_CLASS)
        val superClass = latinIme.superclass
            ?: error("$LATIN_IME_CLASS has no superclass")

        latinIme.addHelperMethodIfMissing(
            name = "getCurrentInputConnection",
            parameterTypes = emptyList(),
            returnType = INPUT_CONNECTION_TYPE,
            accessFlags = AccessFlags.PUBLIC.value,
            registerCount = 2,
            body = """
                invoke-super {p0}, $superClass->getCurrentInputConnection()$INPUT_CONNECTION_TYPE
                move-result-object v0
                invoke-static {v0}, $WRAP_IC_REF
                move-result-object v0
                return-object v0
            """,
        )

        val onUpdateSelection = findMethodInHierarchy(
            startClassType = LATIN_IME_CLASS,
            methodName = "onUpdateSelection",
            parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
            returnType = "V",
        )
        val instructions = onUpdateSelection.implementation?.instructions
            ?: error("onUpdateSelection has no implementation")
        if (instructions.any { it.isMethodReference(FIX_SELECTION_REF) }) {
            return@execute
        }

        onUpdateSelection.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p6}, $FIX_SELECTION_REF
                move-result p5
                invoke-static {}, $FIXED_CAND_END_REF
                move-result p6
            """.trimIndent(),
        )
    }
}
