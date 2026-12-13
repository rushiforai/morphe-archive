/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.SEARCH_DEFAULT
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val GLOBAL_SEARCH = "Lcom/github/android/home/search/GlobalSearchFragment;"

private const val SEARCH_DEFAULT_CLASS = "Lapp/fakh/extension/github/SearchDefault;"

private const val SEARCH_VIEW = "Landroidx/appcompat/widget/SearchView;"

/** The extension's method that opens a category, and the search type the screen's button for it reads. */
private val CATEGORIES = listOf(
    "openCode" to "CODE",
    "openRepositories" to "REPOSITORIES",
    "openIssues" to "ISSUES",
    "openPulls" to "PULL_REQUESTS",
    "openPeople" to "USERS",
    "openOrganizations" to "ORGANIZATIONS",
)

@Suppress("unused")
val searchDefaultPatch = patch(
    name = "Default search category",
    description = "Lets Enter in search open Repositories, Issues, Pull requests, People or Organizations instead of Code.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(SEARCH_DEFAULT)

        val search = mutableClassDefBy(GLOBAL_SEARCH)

        // Each category button of the search screen is a method with no parameters that reads its search type once.
        val extension = mutableClassDefBy(SEARCH_DEFAULT_CLASS)
        CATEGORIES.forEach { (stub, type) ->
            val button = search.methods.singleOrNull { method ->
                method.parameters.isEmpty() && method.returnType == "V" && method.implementation != null &&
                    method.instructions.any { instruction ->
                        instruction.opcode == Opcode.SGET_OBJECT &&
                            (instruction as ReferenceInstruction)
                                .reference.let { it is FieldReference && it.name == type && it.definingClass.endsWith("/MobileSubjectType;") }
                    }
            } ?: throw PatchException("GitHub: the search button for $type not found")
            extension.methods.single { it.name == stub }.addInstructions(
                0,
                """
                    check-cast p0, $GLOBAL_SEARCH
                    invoke-virtual { p0 }, $GLOBAL_SEARCH->${button.name}()V
                """,
            )
        }

        // onViewCreated(View, Bundle) ends with the search field in its field of type SearchView.
        val searchField = search.fields.singleOrNull { it.type == SEARCH_VIEW }
            ?: throw PatchException("GitHub: the search field of the search screen not found")
        val onViewCreated = search.methods.singleOrNull {
            it.returnType == "V" && it.types == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: throw PatchException("GitHub: GlobalSearchFragment.onViewCreated not found")
        // Right after the field is set, its register holds the search field and the object register holds the screen.
        // Later in the method the screen's register is reused, so the call cannot go at the end.
        val store = onViewCreated.instructions.indexOfFirst {
            it.opcode == Opcode.IPUT_OBJECT && (it as ReferenceInstruction).reference.let { reference ->
                reference is FieldReference && reference.name == searchField.name
            }
        }
        if (store < 0) throw PatchException("GitHub: where the search screen keeps its search field not found")
        val fields = onViewCreated.instructions[store] as TwoRegisterInstruction
        if (fields.registerA > 15 || fields.registerB > 15) throw PatchException("GitHub: search field registers too high")
        onViewCreated.addInstructions(
            store + 1,
            "invoke-static { v${fields.registerA}, v${fields.registerB} }, " +
                "$SEARCH_DEFAULT_CLASS->install(Landroid/view/View;Ljava/lang/Object;)V",
        )
    }
}
