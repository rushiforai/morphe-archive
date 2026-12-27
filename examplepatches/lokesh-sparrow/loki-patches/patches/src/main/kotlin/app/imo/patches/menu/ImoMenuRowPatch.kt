/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.imo.patches.menu

import app.loki.patches.universal.lokiGlyphPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ROWS = "Lapp/loki/extension/LokiRows;"

/** `Home` is IMO's main screen (it holds the chat tabs and the Me page) and keeps its name because the manifest names it. */
private val homeOnResume = Fingerprint(
    definingClass = "Lcom/imo/android/imoim/home/Home;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

/**
 * A "Loki Patches" row on IMO's Me page, right under Settings.
 *
 * The Me page is a normal layout of item rows that IMO inflates when you open it, not something drawn at startup, so the
 * row cannot be added where the page is built without naming obfuscated classes. Instead `Home.onResume` hands the screen
 * to the extension, which waits for IMO's own Settings row to appear and adds a copy of it with our title. The Home
 * screen is named in the manifest, so this hook does not move between IMO versions.
 *
 * From 2026.11 IMO gives some accounts a second Me page, drawn with Compose, which has no views to copy. Its rows are
 * objects ("MeMenuRow") in lists, and one method draws such a list; the list passes through the extension first.
 */
internal val imoMenuRowPatch = bytecodePatch {
    dependsOn(menuPatch, lokiGlyphPatch)

    execute {
        // /range: the plain form silently assembles to nothing in a method with many registers.
        homeOnResume.method.addInstructions(0, "invoke-static/range {p0 .. p0}, $ROWS->imoAttachMe(Landroid/app/Activity;)V")

        var row: String? = null
        classDefForEach { def ->
            if (row == null && def.methods.any { method ->
                    method.name == "toString" && method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("MeMenuRow(key=") == true
                    } == true
                }
            ) row = def.type
        }
        val rowType = row ?: return@execute // up to 2026.10 there is only the older page

        val lists = mutableListOf<Pair<String, String>>()
        classDefForEach { def ->
            // The class that makes rows and draws one row also draws the list of them.
            if (def.methods.none { it.returnType == rowType } ||
                def.methods.none { it.returnType == "V" && it.parameterTypes.firstOrNull()?.toString() == rowType }
            ) return@classDefForEach
            def.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.size == 3 &&
                    it.parameterTypes[0].toString() == "Ljava/util/List;" && it.parameterTypes[2].toString() == "I"
            }.forEach { lists += def.type to it.name }
        }
        if (lists.size != 1) throw PatchException("IMO: the new Me page's row list not found (${lists.size})")
        val (owner, name) = lists.single()
        mutableClassDefBy(owner).methods.single {
            it.name == name && it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == "Ljava/util/List;"
        }.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $ROWS->imoMeRows(Ljava/util/List;)Ljava/util/List;
                move-result-object p0
            """.trimIndent(),
        )
    }
}
