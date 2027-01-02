/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STARRED_FRAGMENT = "Lcom/github/android/starredreposandlists/StarredRepositoriesAndListsFragment;"

@Suppress("unused")
val starredScrollPatch = patch(
    name = "Keep Stars scroll position",
    description = "Keeps your position in the starred repository list when you return from a repository.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    extendWith("extensions/extension.mpe")

    execute {
        val (owner, method) = methodsWith(methodCall(definingClass = STARRED_FRAGMENT, name = "A3")) { candidate, _ ->
            candidate.returnType == "Ljava/lang/Object;" &&
                candidate.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") &&
                candidate.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "loadNextPage"
                } == true
        }.singleOrNull() ?: throw PatchException("Stars: Compose content not found")
        val content = mutableClassDefBy(owner.type).methods.first {
            it.name == method.name && it.parameterTypes == method.parameterTypes
        }
        val code = content.implementation!!.instructions.toList()
        val stateCall = code.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.size == 3 &&
                ref.parameterTypes[0] == "I" && ref.parameterTypes[1] == "I" && ref.returnType.startsWith("L")
        }
        if (stateCall < 0 || code.getOrNull(stateCall + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Stars: list state not found")
        }
        val stateType = ((code[stateCall] as ReferenceInstruction).reference as MethodReference).returnType
        val layout = mutableClassDefBy(stateType).methods.single {
            it.name == "g" && it.parameterTypes.size == 3 && it.returnType == "V"
        }
        layout.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, Lapp/fakh/extension/github/StarredScroll;->layout(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        val navigation = mutableClassDefBy(STARRED_FRAGMENT).methods.single {
            it.name == "E0" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;")
        }
        navigation.addInstructions(
            0,
            "invoke-static {}, Lapp/fakh/extension/github/StarredScroll;->save()V",
        )
        val state = (code[stateCall + 1] as OneRegisterInstruction).registerA
        content.addInstructions(
            stateCall + 2,
            """
                invoke-static/range { p0 .. p0 }, Lapp/fakh/extension/github/StarredScroll;->owner(Ljava/lang/Object;)V
                invoke-static/range { v$state .. v$state }, Lapp/fakh/extension/github/StarredScroll;->restore(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$state
                check-cast v$state, $stateType
            """,
        )
    }
}
