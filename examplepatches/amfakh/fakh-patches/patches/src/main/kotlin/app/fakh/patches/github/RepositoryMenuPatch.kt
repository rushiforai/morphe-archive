/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.REPOSITORY_MENU
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.register
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val MENU_CLASS = "Lapp/fakh/extension/github/RepositoryMenu;"

private const val MENU_ROW = "Lapp/fakh/extension/github/RepositoryMenu\$Row;"

/** The types of the classes whose static initializer has all of these strings, as an enum has its constants' names. */
private fun enumsNamed(vararg names: String): List<String> =
    names.map { name -> methodsWith(string(name)) { method, _ -> method.name == "<clinit>" }.map { it.first.type }.toSet() }
        .reduce { common, types -> common intersect types }.toList()

/** Makes the class [type] a row of the menu, telling the extension which item it opens from [kind]. */
private fun makeRow(type: String, kind: String) {
    val row = mutableClassDefBy(type)
    row.interfaces.add(MENU_ROW)
    addMethod(type, "fakhKind", emptyList(), "Ljava/lang/String;", 2, kind)
}

@Suppress("unused")
val repositoryMenuPatch = patch(
    name = "Repository menu",
    description = "Chooses which items the repository screen shows, such as Issues, Actions or Releases.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)

    execute {
        // The items are the app's own enum, whose constants keep their names. Another enum has the same names, for the
        // icons, so the kind is the one that a row of the screen holds.
        val candidates = enumsNamed("MERGE_QUEUE", "AGENT_TASKS", "BROWSE_CODE").filter { !it.startsWith("Lapp/fakh/") }
        val found = candidates.mapNotNull { kind -> screenBuilder(kind)?.let { kind to it } }
        val (kind, builder) = found.singleOrNull() ?: throw PatchException("Expected one repository menu kind, found $candidates")
        val body = builder.instructions.toList()
        // A row of an item holds the kind it opens.
        val rowTypes = body.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.typeReference }.distinct()
            .filter { type -> runCatching { mutableClassDefBy(type) }.getOrNull()?.fields?.any { it.type == kind } == true }
        val itemRow = rowTypes.singleOrNull() ?: throw PatchException("Expected one item row, found $rowTypes")
        val field = mutableClassDefBy(itemRow).fields.single { it.type == kind }
        val releasesRow = methodsWith(string("menu_releases_button:", StringComparisonType.STARTS_WITH)) { method, _ ->
            method.name == "<init>"
        }.map { it.first.type }.distinct().singleOrNull() ?: throw PatchException("Releases row not found")
        makeRow(
            itemRow,
            """
                iget-object v0, p0, $itemRow->${field.name}:$kind
                invoke-virtual { v0 }, Ljava/lang/Enum;->name()Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )
        makeRow(
            releasesRow,
            """
                const-string v0, "RELEASES"
                return-object v0
            """,
        )
        // Every row goes into the list through this, which leaves out the ones the user hid.
        var replaced = 0
        body.withIndex().filter { (_, instruction) ->
            val called = instruction.method
            instruction.opcode == Opcode.INVOKE_VIRTUAL && called != null && called.definingClass == "Ljava/util/ArrayList;" &&
                called.name == "add" && called.parameterTypes.size == 1 && called.returnType == "Z"
        }.forEach { (at, instruction) ->
            val registers = instruction as FiveRegisterInstruction
            builder.replaceInstruction(
                at,
                "invoke-static { v${registers.registerC}, v${registers.registerD} }, $MENU_CLASS->add(Ljava/util/ArrayList;Ljava/lang/Object;)Z",
            )
            replaced++
        }
        if (replaced < 10) throw PatchException("Expected the rows to be added in the repository screen builder, found $replaced")
        register(REPOSITORY_MENU)
    }
}

/**
 * The function that builds the list of the screen, if the enum [kind] is the screen's: the one that reads the most of
 * its constants, and that adds a row which holds one.
 */
private fun screenBuilder(kind: String) = methodsWith(fieldAccess(definingClass = kind)) { method, _ -> method.name != "<clinit>" }
    .map { (classDef, method) ->
        mutableClassDefBy(classDef.type).methods.first { it.name == method.name && it.parameterTypes == method.parameterTypes }
    }
    .maxByOrNull { code -> code.instructions.count { it.opcode == Opcode.SGET_OBJECT && it.field?.definingClass == kind } }
    ?.takeIf { code ->
        code.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.typeReference }.any { type ->
            runCatching { mutableClassDefBy(type) }.getOrNull()?.fields?.any { it.type == kind } == true
        }
    }
