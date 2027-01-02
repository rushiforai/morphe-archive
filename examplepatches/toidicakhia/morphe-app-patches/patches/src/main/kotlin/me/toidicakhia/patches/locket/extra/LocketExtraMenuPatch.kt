/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles extra menu patch for Locket.

package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnNewIntentFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketGoldOptionsSectionFingerprint
import me.toidicakhia.patches.locket.history.writesRegister
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXTRA_MENU_ENTRY = "Lme/toidicakhia/extension/locket/extra/LocketExtraEntry;"
private const val LOCKET_LOCALE = "Lme/toidicakhia/extension/locket/LocketLocale;"

private const val EXTRA_ROW_TITLE = "Locket Extra"
private const val EXTRA_GEAR = "0x7f070180"
private const val SETTINGS_ICON_METHOD = "Liag;->a(IFFLy33;Lso6;II)V"

private const val SETTINGS_ROW_METHOD =
    "Liag;->c(Lc9g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;" + "Ljava/lang/String;JZZLso6;II)V"

/**
 * Injects the Locket Extra settings entrypoints into Locket:
 * - Hooks `MainActivity.onResume` -> `LocketExtraEntry.install(Activity)`
 * - Hooks `MainActivity.onNewIntent` -> `LocketExtraEntry.handleIntent(Activity, Intent)`
 * - Adds a "Locket Extra" row below Manage subscription in Locket Gold options (`Laag.invoke`)
 */
@Suppress("unused")
internal val locketExtraMenuPatch = patch(
    description = "Adds the Locket Extra settings screen to the Locket Gold options section of the profile " +
        "menu with live search, category filters, runtime controls, sub-settings, and tools.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch, locketExtraStringsPatch)
    extendWith("extensions/extension.mpe")

    execute {

        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static/range {p0 .. p0}, $LOCKET_LOCALE->applyToActivity(Landroid/app/Activity;)V",
        )

        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static/range {p0 .. p0}, $EXTRA_MENU_ENTRY->install(Landroid/app/Activity;)V")

        LocketMainActivityOnNewIntentFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $EXTRA_MENU_ENTRY->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        val gold = LocketGoldOptionsSectionFingerprint.matchSingle()
        mutableClassDefBy(gold.classDef.type).methods.add(injectExtraGoldRow(gold.method))
        tintExtraGear(mutableClassDefBy("Lbag;").methods.single {
            it.name == "invoke" && it.parameterTypes.size == 2 && it.returnType == "Ljava/lang/Object;"
        })
    }
}

internal fun tintExtraGear(renderer: MutableMethod) {
    val body = renderer.instructions.toList()
    val invoke = body.indices.singleOrNull { index ->
        val op = body[index]
        op is RegisterRangeInstruction && op.startRegister == 1 && op.registerCount == 7 &&
            (op as? ReferenceInstruction)?.reference?.toString() == SETTINGS_ICON_METHOD
    } ?: throw PatchException("Expected the Privacy row icon renderer.")
    // The row's packed color also paints its label; replace only the icon color filter.
    renderer.addInstructionsWithLabels(invoke, """
        const v6, $EXTRA_GEAR
        if-ne v1, v6, :restore
        iget-object v6, v0, Lbag;->w:Ljava/lang/String;
        const-string v7, "$EXTRA_ROW_TITLE"
        invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v6
        if-eqz v6, :restore
        new-instance v4, Ly33;
        const-wide v6, 0xffffb80000000000L
        invoke-direct {v4, v6, v7}, Ly33;-><init>(J)V
        :restore
        const/4 v6, 0x0
        const/4 v7, 0x0
    """.trimIndent())
}

internal fun injectExtraGoldRow(goldMethod: MutableMethod): MutableMethod {
    val insns = goldMethod.instructions.toList()
    // Manage subscription is the final unconditional row in the Gold options content.
    val rowCall = insns.indices.singleOrNull { index ->
        val insn = insns[index]
        if (insn.opcode != Opcode.INVOKE_STATIC_RANGE ||
            (insn as? ReferenceInstruction)?.reference?.toString() != SETTINGS_ROW_METHOD
        ) return@singleOrNull false
        val base = (insn as RegisterRangeInstruction).startRegister
        val writer = (index - 1 downTo 0).firstOrNull { writesRegister(insns[it], base) }
            ?.let(insns::get)
        writer?.opcode == Opcode.SGET_OBJECT &&
            (writer as? ReferenceInstruction)?.reference?.toString() == "Lc9g;->e:Lc9g;"
    } ?: throw PatchException("Expected one Manage subscription row composable in Laag.invoke.")

    val rowRange = insns[rowCall] as RegisterRangeInstruction
    if (rowRange.registerCount != 14) {
        throw PatchException("Unexpected Manage subscription row register range in Laag.invoke.")
    }
    val composerReg = rowRange.startRegister + 11
    // Use a separate register frame to preserve the native row arguments.
    val helper = ImmutableMethod(
        goldMethod.definingClass, "morpheDrawExtraRow",
        listOf(ImmutableMethodParameter("Lso6;", null, null)), "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null,
        MutableMethodImplementation(14),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            move-object v11, p0
            sget-object v0, Lc9g;->H0:Lc9g;
            const v1, $EXTRA_GEAR
            const v2, 0x41a347ae
            const v3, 0x41a347ae
            invoke-static {}, $EXTRA_MENU_ENTRY->menuAction()Lkotlin/jvm/functions/Function1;
            move-result-object v4
            const/4 v5, 0x0
            const-string v6, "$EXTRA_ROW_TITLE"
            const-wide/16 v7, 0x0
            const/4 v9, 0x0
            const/4 v10, 0x0
            const/16 v12, 0xd86
            const/16 v13, 0x3a0
            invoke-static/range {v0 .. v13}, $SETTINGS_ROW_METHOD
            return-void
        """,
    )
    goldMethod.addInstruction(
        rowCall + 1,
        "invoke-static/range {v$composerReg .. v$composerReg}, ${helper.definingClass}->${helper.name}(Lso6;)V",
    )
    return helper
}
