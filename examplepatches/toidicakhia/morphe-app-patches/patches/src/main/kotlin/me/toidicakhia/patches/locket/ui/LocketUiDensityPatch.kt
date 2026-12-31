/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val DENSITY = "Lme/toidicakhia/extension/locket/ui/LocketUiDensity;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val CONTEXT = "Landroid/content/Context;"

@Suppress("unused")
val locketUiDensityPatch = patch(
    name = "Compact UI Density / DPI Override",
    description = "Sets the density of Locket's main UI. Choose System, Compact (85% of system density), " +
        "or a custom value from 120 to 640 DPI in Locket Extra → Gold & Appearance. " +
        "Defaults to System and applies after restart.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        installDensityHook(LocketMainActivityOnCreateFingerprint.matchSingle().classDef)
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markUiDensityPatchApplied()V",
        )
    }
}

internal fun installDensityHook(activity: MutableClass) {
    val superclass = activity.superclass ?: throw PatchException("MainActivity has no superclass.")
    if (activity.methods.any {
            it.name == "attachBaseContext" && it.parameterTypes.singleOrNull()?.toString() == CONTEXT
        }
    ) {
        throw PatchException("MainActivity already overrides attachBaseContext(Context).")
    }

    activity.methods.add(ImmutableMethod(
        activity.type,
        "attachBaseContext",
        listOf(ImmutableMethodParameter(CONTEXT, null, null)),
        "V",
        AccessFlags.PROTECTED.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable().apply {
        addInstructions(0, """
            invoke-static {p0, p1}, $DENSITY->applyToActivity(Landroid/app/Activity;$CONTEXT)V
            invoke-super {p0, p1}, $superclass->attachBaseContext($CONTEXT)V
            return-void
        """.trimIndent())
    })
}
