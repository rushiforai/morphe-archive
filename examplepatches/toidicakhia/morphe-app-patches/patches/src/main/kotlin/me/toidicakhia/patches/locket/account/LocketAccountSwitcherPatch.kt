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
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val ACCOUNTS = "Lme/toidicakhia/extension/locket/account/LocketAccounts;"

@Suppress("unused")
val locketAccountSwitcherPatch = patch(
    name = "Account switcher",
    description = "Adds an Accounts screen to Locket Extra to add, switch and remove Locket accounts on one phone. " +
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
    }
}
