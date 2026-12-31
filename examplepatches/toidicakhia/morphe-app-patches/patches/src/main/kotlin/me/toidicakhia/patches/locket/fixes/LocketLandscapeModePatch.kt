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
package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketHistoryViewerLayoutFingerprint
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val LANDSCAPE = "Lme/toidicakhia/extension/locket/ui/LocketLandscapeMode;"
private const val MAIN_ACTIVITY = "com.locket.app.MainActivity"

private object HomeNavigationFingerprint : Fingerprint(
    definingClass = "Lcg;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val locketLandscapeModePatch = patch(
    name = "Landscape Mode Unlock",
    description = "Lets the History viewer and the Crop & rotate photo editor follow system Auto-Rotate. " +
        "Restores the previous orientation when you leave them. Applied at APK build time.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.SYSTEM)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::keepMainActivityOnRotation)
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static/range {p0 .. p0}, $LANDSCAPE->install(Landroid/app/Activity;)V",
        )
        hookHistoryRoute(HomeNavigationFingerprint.matchSingle().method)
        hookHistoryCardSize(LocketHistoryViewerLayoutFingerprint.matchSingle().method)
    }
}

internal fun keepMainActivityOnRotation(manifest: Document) {
    val activities = manifest.getElementsByTagName("activity")
    val main = (0 until activities.length).map { activities.item(it) as Element }
        .singleOrNull { it.getAttribute("android:name") == MAIN_ACTIVITY }
        ?: throw PatchException("Could not find $MAIN_ACTIVITY in AndroidManifest.xml.")
    val flags = main.getAttribute("android:configChanges").split('|').map(String::trim)
        .filter(String::isNotEmpty).toMutableSet()
    flags.addAll(listOf("orientation", "screenSize", "screenLayout", "smallestScreenSize"))
    main.setAttribute("android:configChanges", flags.joinToString("|"))
}

internal fun hookHistoryRoute(method: MutableMethod) {
    // Read the top route, before stock falls back to a pager route for destinations shown over it.
    val instructions = method.instructions.toList()
    val routeCall = instructions.indices.singleOrNull { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            (instruction as? ReferenceInstruction)?.reference?.toString() == "Lnk;->c()Le7;" &&
            (instructions.getOrNull(index + 2) as? ReferenceInstruction)?.reference?.toString() ==
                "Lnk;->a:Ljava/util/ArrayList;"
    } ?: throw PatchException("Could not find the current Home navigation route.")
    val result = instructions.getOrNull(routeCall + 1)
    if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected the Home navigation route result.")
    }
    val route = (result as OneRegisterInstruction).registerA
    method.addInstruction(
        routeCall + 2, "invoke-static/range {v$route .. v$route}, $LANDSCAPE->onHomeRoute(Ljava/lang/Object;)V",
    )
}

private fun hookHistoryCardSize(method: MutableMethod) {
    val card = method.instructions.toList().indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT_RANGE &&
            (instruction as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lro7;-><init>(") == true
    }
    if (card < 0) throw PatchException("Could not find the History viewer card constructor.")

    // v26..v29 hold the square side, status inset, header and navigation inset.
    // v5 is dead here and backs up v25 so height and the card arguments fit one invoke/range.
    method.addInstructions(card, """
        move/from16 v5, v25
        invoke-virtual {v6}, Leq1;->c()F
        move-result v25
        invoke-static/range {v25 .. v29}, $LANDSCAPE->fitHistoryCard(FFFFF)F
        move-result v26
        move/from16 v25, v5
    """.trimIndent())
}
