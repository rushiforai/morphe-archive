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
package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import org.w3c.dom.Element

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val WIDGET_TAP = "Lme/toidicakhia/extension/locket/widget/LocketWidgetTap;"
private const val TAP_ACTIVITY = "me.toidicakhia.extension.locket.widget.LocketWidgetTapActivity"

private val widgetTapActivityPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")
            val activities = manifest.getElementsByTagName("activity")
            if ((0 until activities.length).any {
                    (activities.item(it) as? Element)?.getAttribute("android:name") == TAP_ACTIVITY
                }
            ) return@use

            // Own empty affinity: the invisible screen never joins or shows up as Locket's task.
            application.appendChild(manifest.createElement("activity").apply {
                setAttribute("android:name", TAP_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:launchMode", "singleInstance")
                setAttribute("android:taskAffinity", "")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
        }
    }
}

@Suppress("unused")
val locketWidgetDoubleTapPatch = patch(
    name = "Double-tap widget to like",
    description = "Double-tap the photo on the home-screen widget to send a yellow heart without opening Locket. " +
        "A single tap opens Locket about 0.3 seconds later. A Locket Extra switch controls it.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch, widgetTapActivityPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markWidgetDoubleTapPatchApplied()V")

        LocketWidgetRenderFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 3, "widget renderer")
            addInstructions(0, """
                move-object/from16 v0, p0
                iget-object v0, v0, Lkug;->a:Landroid/content/Context;
                move-object/from16 v1, p2
                move-object/from16 v2, p4
                invoke-static {v0, v1, v2}, $WIDGET_TAP->wrap(Landroid/content/Context;Ljava/lang/Object;Landroid/app/PendingIntent;)Landroid/app/PendingIntent;
                move-result-object v2
                move-object/16 p4, v2
            """.trimIndent())
        }
    }
}
