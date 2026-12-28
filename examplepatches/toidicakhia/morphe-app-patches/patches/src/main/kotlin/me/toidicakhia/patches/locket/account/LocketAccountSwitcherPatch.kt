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
package me.toidicakhia.patches.locket.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val WELCOME = "Lme/toidicakhia/extension/locket/account/LocketAccountWelcome;"
private const val SETTINGS_ROW_METHOD =
    "Liag;->c(Lc9g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLso6;II)V"
private const val ACCOUNTS = "Lme/toidicakhia/extension/locket/account/LocketAccounts;"

@Suppress("unused")
val locketAccountSwitcherPatch = patch(
    name = "Account switcher",
    description = "Adds an Accounts screen to Locket Extra and the Danger Zone of the profile menu to log in to, " +
        "create, switch and remove Locket accounts on one phone. " +
        "Each account keeps its own login and local data. Switching restarts Locket.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.SYSTEM)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val onCreate = LocketMainApplicationOnCreateFingerprint.matchSingle()
        onCreate.method.addInstruction(1, "invoke-static {}, $SETTINGS->markAccountSwitcherPatchApplied()V")

        // The stock class has no attachBaseContext. It is the only point that runs before
        // the Firebase start-up provider opens the login.
        val application = onCreate.classDef
        if (application.methods.any { it.name == "attachBaseContext" }) {
            throw PatchException("Account switcher: LocketApplication already overrides attachBaseContext.")
        }
        application.methods.add(ImmutableMethod(
            application.type,
            "attachBaseContext",
            listOf(ImmutableMethodParameter("Landroid/content/Context;", null, null)),
            "V",
            AccessFlags.PROTECTED.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(0, """
                invoke-super {p0, p1}, Landroid/app/Application;->attachBaseContext(Landroid/content/Context;)V
                invoke-static {p1}, $ACCOUNTS->onAttach(Landroid/content/Context;)V
                return-void
            """.trimIndent())
        })

        val dangerZone = LocketDangerZoneSectionFingerprint.matchSingle()
        mutableClassDefBy(dangerZone.classDef.type).methods.add(injectAccountRow(dangerZone.method))

        // p1..p9 are the constructor's arguments: config, pager, pager state, images, set-up only,
        // set-up action, busy, create-account action, sign-in action.
        LocketWelcomeContentInitFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static/range {p1 .. p9}, $WELCOME->onWelcome(Ljava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/util/List;ZLkotlin/jvm/functions/Function0;Z" +
                "Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V",
        )
    }
}

/** Draws "Switch account" above "Delete account"; its own method keeps the stock registers intact. */
internal fun injectAccountRow(section: MutableMethod): MutableMethod {
    val insns = section.instructions.toList()
    val deleteRow = insns.indices.singleOrNull { index ->
        insns[index].opcode == Opcode.SGET_OBJECT &&
            (insns[index] as? ReferenceInstruction)?.reference?.toString() == "Lc9g;->S0:Lc9g;"
    } ?: throw PatchException("Expected one Delete account row in the Danger Zone.")
    val composer = (deleteRow - 1 downTo 0).map(insns::get).firstOrNull {
        (it as? ReferenceInstruction)?.reference?.toString() == "Lso6;->Y(IZ)Z"
    } as? FiveRegisterInstruction ?: throw PatchException("Danger Zone composer not found.")

    val helper = ImmutableMethod(
        section.definingClass, "morpheDrawAccountRow",
        listOf(ImmutableMethodParameter("Lso6;", null, null)), "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null,
        MutableMethodImplementation(15),
    ).toMutable()
    // The group lets the row come and go with its toggle without moving the rows below it.
    helper.addInstructions(
        0,
        """
            const v0, 0x4d6f7270
            invoke-virtual {p0, v0}, Lso6;->h0(I)V
            invoke-static {}, $ACCOUNTS->showMenuRow()Z
            move-result v0
            if-eqz v0, :hidden
            move-object v11, p0
            sget-object v0, Lc9g;->H0:Lc9g;
            const v1, 0x7f0701b3
            const v2, 0x41a347ae
            const v3, 0x41a347ae
            invoke-static {}, $ACCOUNTS->menuAction()Lkotlin/jvm/functions/Function1;
            move-result-object v4
            const/4 v5, 0x0
            invoke-static {}, $ACCOUNTS->menuTitle()Ljava/lang/String;
            move-result-object v6
            const-wide/16 v7, 0x0
            const/4 v9, 0x0
            const/4 v10, 0x0
            const/16 v12, 0xd86
            const/16 v13, 0x3a0
            invoke-static/range {v0 .. v13}, $SETTINGS_ROW_METHOD
            :hidden
            const/4 v0, 0x0
            invoke-virtual {p0, v0}, Lso6;->r(Z)V
            return-void
        """,
    )
    section.addInstruction(
        deleteRow,
        "invoke-static/range {v${composer.registerC} .. v${composer.registerC}}, " +
            "${helper.definingClass}->${helper.name}(Lso6;)V",
    )
    return helper
}
