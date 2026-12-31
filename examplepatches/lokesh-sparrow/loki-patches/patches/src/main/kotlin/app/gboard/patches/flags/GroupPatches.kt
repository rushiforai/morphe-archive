/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gboard.patches.flags

import app.gboard.patches.shared.Constants
import app.loki.patches.universal.lokiGlyphPatch
import app.gboard.patches.voice.autoBluetoothMic
import app.gboard.patches.voice.silentVoiceTone
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/**
 * Google turns some features on per phone model on its side, and Gboard sends the model with those requests. This
 * makes Gboard's own process report a Pixel 9 Pro; the rest of the phone keeps its real model. Part of Pixel
 * features, with its own switch on the Loki Patches screen.
 */
private val pixelDevice = bytecodePatch {
    dependsOn(gboardFlagHook)
    execute {
        // The flag getter runs before Gboard's first request to Google, in every Gboard screen and the keyboard.
        flagGetter.method.addInstructions(0, "invoke-static {}, Lapp/loki/extension/GboardDevice;->apply()V")
    }
}

/** Copied passwords leave the clipboard after an hour: hooked where Gboard works out how long to keep clips. */
private val sensitiveClips = bytecodePatch {
    execute {
        var found = 0
        classDefForEach { def ->
            val hits = def.methods.filter { method ->
                method.parameterTypes == listOf("Landroid/content/Context;") && method.returnType == "J" &&
                    method.implementation?.instructions?.any {
                        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string ==
                            "Failed to parse retention hours"
                    } == true
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            for (hit in hits) {
                mutable.methods.first { it.name == hit.name && it.parameterTypes == hit.parameterTypes && it.returnType == "J" }
                    .addInstructions(0, "invoke-static {p0}, Lapp/loki/extension/GboardClipboard;->purgeSensitive(Landroid/content/Context;)V")
                found++
            }
        }
        if (found != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard keep time not found ($found)")
    }
}

/** Asked by the Settings row below; only a Loki build of Gboard answers it, so no chooser ever appears. */
private const val OPEN_MENU = "app.loki.gboard.OPEN_MENU"

/**
 * A "Loki Patches" row in Gboard's own Settings list, under Languages, Preferences and Theme. Gboard builds that
 * list from res/xml/settings.xml (and settings_legacy.xml on older Android); each row is a HeaderPreference, and a
 * row that carries an intent instead of a fragment opens that intent when tapped.
 */
private val settingsRow = resourcePatch {
    dependsOn(menuPatch, lokiGlyphPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            for (index in 0 until activities.length) {
                val activity = activities.item(index) as org.w3c.dom.Element
                if (!activity.getAttribute("android:name").endsWith(".MenuActivity")) continue
                val filter = document.createElement("intent-filter")
                filter.appendChild(document.createElement("action").also { it.setAttribute("android:name", OPEN_MENU) })
                filter.appendChild(
                    document.createElement("category").also { it.setAttribute("android:name", "android.intent.category.DEFAULT") },
                )
                activity.appendChild(filter)
            }
        }
        var added = 0
        for (file in listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")) {
            document(file).use { document ->
                val headers = document.getElementsByTagName(HEADER)
                if (headers.length == 0) return@use
                // After the first group's last row (Theme), or the third row on the flat legacy list.
                val first = headers.item(0) as org.w3c.dom.Element
                val group = first.parentNode
                val anchor = if (group.nodeName == "PreferenceScreen") headers.item(2) else group.lastChild
                val row = document.createElement(HEADER)
                row.setAttribute("android:icon", "@drawable/loki_glyph")
                row.setAttribute("android:persistent", "false")
                row.setAttribute("android:title", "Loki Patches")
                row.setAttribute("android:key", "loki_patches")
                row.appendChild(document.createElement("intent").also { it.setAttribute("android:action", OPEN_MENU) })
                anchor.parentNode.insertBefore(row, anchor.nextSibling)
                added++
            }
        }
        if (added == 0) throw app.morphe.patcher.patch.PatchException("Gboard: no Settings list to add the Loki Patches row to")
    }
}

private const val HEADER = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"

/**
 * Gboard's LauncherIconVisibilityModule switches every launcher entry of the package on at startup, which undid the
 * "Show in the app drawer" switch after each restart (issue #42). Its calls go through Loki instead.
 */
private val keepDrawerChoice = bytecodePatch {
    execute {
        val log = "updateLauncherIconVisibility"
        var replaced = 0
        classDefByStrings(log, app.morphe.patcher.StringComparisonType.EQUALS).forEach { def ->
            mutableClassDefBy(def).methods.filter { it.loadsString(log) }.forEach { method ->
                val calls = method.implementation!!.instructions.withIndex().filter { (_, insn) ->
                    val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                        as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                    insn.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC && ref?.returnType == "V" &&
                        ref.parameterTypes.map(CharSequence::toString) ==
                        listOf("Landroid/content/Context;", "Landroid/content/ComponentName;", "Z")
                }.map { it.index to (it.value as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction) }
                calls.forEach { (index, call) ->
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                            "Lapp/loki/extension/GboardDrawer;->apply(Landroid/content/Context;Landroid/content/ComponentName;Z)V",
                    )
                    replaced++
                }
            }
        }
        if (replaced == 0) throw app.morphe.patcher.patch.PatchException("Gboard: the launcher icon routine was not found")
    }
}

/**
 * Gboard has no app icon in the launcher (a keyboard does not need one), so the Loki Patches screen would only be
 * reachable by long-pressing the app's own entry. This turns the screen's launcher entry on, so it sits in the app
 * list under "Loki Patches" like every other patched app.
 */
internal val gboardMenuEntryPatch = bytecodePatch {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(gboardFlagHook, menuPatch, settingsRow, silentVoiceTone, autoBluetoothMic, keepDrawerChoice)
    execute { }
}


/** Strings and types used to find Gboard's Writing Tools and voice code by what it does, not by obfuscated names. */
private fun com.android.tools.smali.dexlib2.iface.Method.loadsString(text: String) =
    implementation?.instructions?.any {
        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == text
    } == true

/**
 * Writing Tools on every phone. Gboard's on-phone engines (Gemini Nano through AICore) replace its server engine as
 * soon as their module starts; without AICore they cannot bind and Writing Tools reports it is unavailable. Both the
 * registration and the engine announcement ask Loki first, which keeps the server engine unless AICore is usable.
 */
private val writingToolsEngine = bytecodePatch {
    execute {
        var registry = 0
        var announce = 0
        var current = 0
        classDefForEach { def ->
            val isRegistry = def.methods.any { it.loadsString("ServerSideGenAi") }
            val announcer = def.methods.filter {
                it.parameterTypes == listOf("I") && it.returnType == "V" &&
                    it.loadsString("ProofreadModelTag.notifyHandlerStart->NotificationCenter.notify")
            }
            if (!isRegistry && announcer.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            if (isRegistry) {
                val setters = mutable.methods.filter { m ->
                    m.parameterTypes.size == 1 && m.returnType == "V" && m.parameterTypes[0].toString() in def.interfaces
                }
                for (setter in setters) {
                    // No spare register here: the engine is swapped for null (Gboard's server engine) in place.
                    setter.addInstructions(
                        0,
                        """
                            invoke-static {p1}, Lapp/loki/extension/GboardGenAi;->engine(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object p1
                            check-cast p1, ${setter.parameterTypes[0]}
                        """.trimIndent(),
                    )
                    registry++
                }
            }
            for (hit in announcer) {
                val method = mutable.methods.first { it.name == hit.name && it.parameterTypes == hit.parameterTypes }
                if (method.implementation!!.registerCount - 1 < 1) throw app.morphe.patcher.patch.PatchException("Gboard: engine notice has no free register")
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0}, Lapp/loki/extension/GboardGenAi;->announce(I)Z
                        move-result v0
                        if-nez v0, :loki_go
                        return-void
                    """.trimIndent(),
                    app.morphe.patcher.util.smali.ExternalLabel("loki_go", method.getInstruction(0)),
                )
                announce++
            }
            // The same class answers which engine is current. Without an announcement that is "none" once Writing
            // Tools is on, so with the server engine kept it has to say so (2).
            if (announcer.isNotEmpty()) {
                val getters = mutable.methods.filter {
                    it.parameterTypes.isEmpty() && it.returnType == "I" &&
                        com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags)
                }
                for (getter in getters) {
                    if (getter.implementation!!.registerCount < 1) throw app.morphe.patcher.patch.PatchException("Gboard: current engine has no free register")
                    getter.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, Lapp/loki/extension/GboardGenAi;->current()Z
                            move-result v0
                            if-eqz v0, :loki_go
                            const/4 v0, 0x2
                            return v0
                        """.trimIndent(),
                        app.morphe.patcher.util.smali.ExternalLabel("loki_go", getter.getInstruction(0)),
                    )
                    current++
                }
            }
        }
        if (registry != 1 || announce != 1 || current != 1) {
            throw app.morphe.patcher.patch.PatchException("Gboard: Writing Tools engine not found ($registry, $announce, $current)")
        }
    }
}

/**
 * The Pixel-only features, unlocked. Google sends these to the build it signed for a Pixel phone: grammar check,
 * Scan Text (camera OCR), Writing Tools (Proofread and the rewrite styles) and Rambler voice typing. Loki answers
 * the same flag names from the phone instead, so they arrive without the server.
 *
 * The switches on the Loki Patches screen turn the whole group off, which restores every flag to the value Gboard
 * shipped with.
 */
val gboardPixelFeaturesPatch = bytecodePatch(
    name = "Pixel features (Gboard)",
    description = "Grammar check, Scan Text, Writing Tools and Rambler voice typing, as on a Pixel. Gboard " +
        "reports a Pixel 9 Pro to Google (a switch turns this off).",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(
        gboardFlagHook, menuPatch, gboardMenuEntryPatch, pixelDevice, writingToolsEngine,
        menuFlagPatch("app.loki.menu.gboardfeatures"),
    )
    execute { }
}

/** Rounded keys, the Google Sans type face and bigger emoji: what a Pixel's keyboard looks like. */
val gboardPixelLookPatch = bytecodePatch(
    name = "Pixel look (Gboard)",
    description = "Rounded keys, the Google Sans type face and bigger emoji in the candidate strip, as on a Pixel. " +
        "Only how the keyboard draws itself changes.",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(gboardFlagHook, menuPatch, gboardMenuEntryPatch, menuFlagPatch("app.loki.menu.gboardlook"))
    execute { }
}

/** The hours Gboard's slider offers once Loki has added the longer choices: 7 days, 30 days and forever. */
private val CLIPBOARD_HOURS = listOf("1", "2", "3", "6", "12", "24", "168", "720", "876000")
private val STOCK_HOURS = listOf("1", "2", "3", "6", "12", "18", "24")

/** Gboard's "keep clipboard history" choices live in one string array; this makes it longer. */
private val clipboardChoices = resourcePatch {
    execute {
        var changed = 0
        val seen = mutableListOf<String>()
        document("res/values/arrays.xml").use { document ->
            val root = document.documentElement
            val arrays = root.childNodes
            for (i in 0 until arrays.length) {
                val array = arrays.item(i) as? org.w3c.dom.Element ?: continue
                val items = array.getElementsByTagName("item")
                // Each item is a number string behind backslash escapes, and how many depends on the resource decoder
                // (Morphe patcher 2.9 writes more than older ones, issue #26). Compare the digits, and write the new
                // items with the same escape the decoder used, so they compile back to plain number strings.
                val raw = (0 until items.length).map { items.item(it).textContent.trim() }
                val values = raw.map { it.trim('"').trimStart('\\') }
                if (values.size == STOCK_HOURS.size && values.last().contains("24")) {
                    seen += "${array.tagName} ${array.getAttribute("name")} $raw"
                }
                if (values != STOCK_HOURS) continue
                val escape = raw.first().trim('"').takeWhile { it == '\\' }
                while (array.firstChild != null) array.removeChild(array.firstChild)
                for (hours in CLIPBOARD_HOURS) {
                    array.appendChild(document.createElement("item").also { it.textContent = escape + hours })
                }
                changed++
            }
        }
        if (changed != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard choices not found ($changed): $seen")
    }
}

/** The settings code that labels each choice "N hours"; Loki names 168, 720 and 876000 hours itself. */
private val clipboardLabels = bytecodePatch {
    dependsOn(clipboardChoices)
    execute {
        var changed = 0
        classDefForEach { def ->
            val hits = def.methods.filter { method ->
                method.implementation?.instructions?.any {
                    (it as? com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)?.wideLiteral ==
                        CLIPBOARD_PLURALS
                } == true
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            for (hit in hits) {
                val method = mutable.methods.first {
                    it.name == hit.name && it.parameterTypes == hit.parameterTypes && it.returnType == hit.returnType
                }
                method.implementation!!.instructions.withIndex().toList().forEach { (index, instruction) ->
                    if (instruction.opcode != com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL) return@forEach
                    val ref = (instruction as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
                    if (ref.definingClass != "Landroid/content/res/Resources;" || ref.name != "getQuantityString" ||
                        ref.parameterTypes.size != 3
                    ) return@forEach
                    val call = instruction as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                    method.replaceInstruction(
                        index,
                        "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}}, " +
                            "Lapp/loki/extension/GboardClipboard;->label(Landroid/content/res/Resources;II[Ljava/lang/Object;)Ljava/lang/String;",
                    )
                    changed++
                }
            }
        }
        if (changed == 0) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard choice labels not found")
    }
}

/**
 * Gboard's clipboard list: pinned clips (up to 100), then recent clips, but only the 5 newest separate copies.
 * The 5 is one register set before the list is built; Loki sets it to the count picked on the Loki Patches screen
 * (up to 500), and the room left for recent clips (100 minus pinned) to the same count.
 */
private val clipboardCount = bytecodePatch {
    execute {
        val hits = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.ClassDef, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            def.methods.forEach { method ->
                if (method.parameterTypes != listOf("Landroid/content/Context;", "Z")) return@forEach
                val strings = method.implementation?.instructions?.mapNotNull {
                    ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                        as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                }.orEmpty()
                if ("timestamp DESC" in strings && "(%s OR %s OR %s)" in strings) hits += def to method
            }
        }
        if (hits.size != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard list not found (${hits.size})")
        val (def, found) = hits.single()
        val method = mutableClassDefBy(def).methods.first {
            it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
        }
        val code = method.implementation!!.instructions.toList()
        // The room for recent clips: rsub-int vA, vB, 100.
        val room = code.indexOfFirst {
            (it.opcode == com.android.tools.smali.dexlib2.Opcode.RSUB_INT ||
                it.opcode == com.android.tools.smali.dexlib2.Opcode.RSUB_INT_LIT8) &&
                (it as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 100
        }
        if (room < 0) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard room not found")
        val sub = code[room] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        // The 5: the first const/4 5, which also sizes a format array right after (new-array vX, v5reg).
        val five = code.indexOfFirst {
            it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_4 &&
                (it as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 5
        }
        if (five < 0 || code[five + 1].opcode != com.android.tools.smali.dexlib2.Opcode.NEW_ARRAY) {
            throw app.morphe.patcher.patch.PatchException("Gboard: clipboard count not found")
        }
        val limit = (code[five] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        if (sub.registerA > 15 || sub.registerB > 15 || limit > 255) {
            throw app.morphe.patcher.patch.PatchException("Gboard: clipboard registers out of range")
        }
        // Later index first, so the earlier index stays valid.
        method.replaceInstruction(
            room,
            "invoke-static {v${sub.registerB}}, Lapp/loki/extension/GboardClipboard;->room(I)I",
        )
        method.addInstructions(room + 1, "move-result v${sub.registerA}")
        method.addInstructions(
            five + 2,
            """
                invoke-static {}, Lapp/loki/extension/GboardClipboard;->recent()I
                move-result v$limit
            """.trimIndent(),
        )
    }
}

/**
 * Clean links when copied: ClearURLs' rules (github.com/ClearURLs/Rules, LGPL-3.0) ship inside the app as
 * assets/loki/clearurls.json, so cleaning works offline from the first launch; the keyboard refreshes them daily.
 */
private val linkRules = resourcePatch {
    execute {
        val bytes = LinkRulesSource::class.java.getResourceAsStream("/gboard/clearurls.json")?.use { it.readBytes() }
            ?: throw app.morphe.patcher.patch.PatchException("gboard/clearurls.json is missing from the bundle")
        val dir = get("assets").resolve("loki")
        dir.mkdirs()
        dir.resolve("clearurls.json").writeBytes(bytes)
    }
}

/** Anchor for the class loader that reads the bundled rules. */
private object LinkRulesSource

/** Where Gboard reads a new clip for its paste suggestion and clip history (named by its trace label). */
private const val CLIP_UPDATE = "ClipDataUpdateNotification\$Companion.notify->NotificationCenter.notify"

/**
 * Starts the clipboard listener from the flag lookup, which runs in the keyboard as soon as it starts (that cleans
 * the clipboard for every other app), and routes Gboard's own read of a new clip through the cleaner, so its paste
 * suggestion and clip history only ever hold the clean link.
 */
private val linkCleaner = bytecodePatch {
    dependsOn(gboardFlagHook, linkRules)
    execute {
        flagGetter.method.addInstructions(0, "invoke-static {}, Lapp/loki/extension/GboardLinks;->start()V")
        var replaced = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            val hits = def.methods.filter { method ->
                method.implementation?.instructions?.any {
                    ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                        as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == CLIP_UPDATE
                } == true
            }
            if (hits.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            for (hit in hits) {
                val method = mutable.methods.first { it.name == hit.name && it.parameterTypes == hit.parameterTypes }
                val instructions = method.implementation!!.instructions.toList()
                for ((index, instruction) in instructions.withIndex()) {
                    val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference ?: continue
                    if (ref.definingClass != "Landroid/content/ClipboardManager;" || ref.name != "getPrimaryClip") continue
                    val register = (instruction as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerC
                    method.replaceInstruction(
                        index,
                        "invoke-static {v$register}, Lapp/loki/extension/GboardLinks;->primaryClip(" +
                            "Landroid/content/ClipboardManager;)Landroid/content/ClipData;",
                    )
                    replaced++
                }
            }
        }
        if (replaced != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clip update read not found ($replaced)")
    }
}

/**
 * One copy, one clip. Gboard looks for numbers, links, dates and addresses in a copied text and saves each as a clip of
 * its own next to the full text. Its clipboard listener hands that list to one method that saves it; only the full text
 * goes through. The clipboard screen can save a clip too and asks the same splitter, where "nothing found" is a normal
 * answer.
 */
private val wholeClips = bytecodePatch {
    execute {
        var listener: String? = null
        classDefForEach { def ->
            if ("Landroid/content/ClipboardManager\$OnPrimaryClipChangedListener;" in def.interfaces &&
                def.methods.any { it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/content/ClipData;", "Landroid/content/ClipDescription;", "Z") }
            ) listener = def.type
        }
        val type = listener ?: throw app.morphe.patcher.patch.PatchException("Gboard: clipboard listener not found")
        val save = mutableClassDefBy(type).methods.filter {
            it.parameterTypes == listOf("Ljava/util/List;") && it.returnType == "V"
        }
        if (save.size != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clip saving not found (${save.size})")
        save.single().addInstructions(
            0,
            """
                invoke-static { p1 }, Lapp/loki/extension/GboardClipboard;->whole(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        // The clipboard screen's way in: a method that only passes its two arguments on to the listener's splitter.
        val passes = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            if (def.type == type) return@classDefForEach
            def.methods.forEach { method ->
                if (method.parameterTypes.size != 2 || !method.returnType.startsWith("L")) return@forEach
                if (method.implementation?.instructions?.any {
                        val ref = (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                        ref != null && ref.definingClass == type && ref.returnType == method.returnType &&
                            ref.parameterTypes.map { p -> p.toString() } == method.parameterTypes.map { p -> p.toString() }
                    } == true
                ) passes += def.type to method
            }
        }
        if (passes.size != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clip splitter not found (${passes.size})")
        val (owner, found) = passes.single()
        val method = mutableClassDefBy(owner).methods.first {
            it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
        }
        // This method has no spare register, so its answer is filtered on the way out instead.
        val code = method.implementation!!.instructions.toList()
        val answer = code.indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT }
        if (answer < 0) throw app.morphe.patcher.patch.PatchException("Gboard: clip splitter's answer not found")
        val register = (code[answer] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        method.addInstructions(
            answer + 1,
            """
                invoke-static/range { v$register .. v$register }, Lapp/loki/extension/GboardClipboard;->pieces(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, ${method.returnType}
            """.trimIndent(),
        )
    }
}

/** The search panel; only Gboard itself opens it. */
private val clipSearchScreen = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            application.appendChild(
                document.createElement("activity").also {
                    it.setAttribute("android:name", "app.loki.extension.ClipSearchActivity")
                    it.setAttribute("android:exported", "false")
                    it.setAttribute("android:label", "Search clipboard")
                    it.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                    it.setAttribute("android:taskAffinity", "")
                    it.setAttribute("android:excludeFromRecents", "true")
                    it.setAttribute("android:launchMode", "singleTask")
                    it.setAttribute("android:windowSoftInputMode", "stateAlwaysVisible|adjustResize")
                },
            )
        }
    }
}

private const val CLIPBOARD_KEYBOARD = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;"

/**
 * Search in the clipboard. When the clipboard opens, Gboard fetches its two views with the same call, first the list
 * and then the top bar; the top bar is handed to Loki, which adds the search button to its row of icons.
 */
private val clipSearch = bytecodePatch {
    dependsOn(clipSearchScreen)
    execute {
        val open = mutableClassDefBy(CLIPBOARD_KEYBOARD).methods.filter {
            it.parameterTypes.map { p -> p.toString() } ==
                listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;") && it.returnType == "V"
        }
        if (open.size != 1) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard opening not found (${open.size})")
        val method = open.single()
        val code = method.implementation!!.instructions.toList()
        val views = code.indices.filter { index ->
            val ref = (code[index] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            code[index].opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL && ref != null &&
                ref.returnType == "Landroid/view/View;" && ref.name != "findViewById" && ref.parameterTypes.size == 1 &&
                code[index + 1].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT
        }
        if (views.size < 2) throw app.morphe.patcher.patch.PatchException("Gboard: clipboard top bar not found (${views.size})")
        val bar = views[1] + 1
        val register = (code[bar] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        method.addInstructions(
            bar + 1,
            "invoke-static/range { v$register .. v$register }, Lapp/loki/extension/ClipSearchActivity;->attach(Landroid/view/View;)V",
        )
    }
}

/** Gboard's "%d hours" text for the clipboard slider (plurals id in 18.6.10). */
private const val CLIPBOARD_PLURALS = 0x7f120007L

/**
 * Turns on Gboard's own retention slider and makes it longer: stock Gboard deletes unpinned clips after 1 hour,
 * Google's hidden slider stops at 24 hours, and Loki adds 7 days, 30 days and Forever.
 */
val gboardClipboardPatch = bytecodePatch(
    name = "Clipboard history (Gboard)",
    description = "Keeps clips up to 30 days or forever, shows and searches up to 500, and removes trackers from copied links. " +
        "Copied passwords still go after 1 hour.",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(
        gboardFlagHook, menuPatch, gboardMenuEntryPatch, clipboardLabels, clipboardCount, sensitiveClips, linkCleaner,
        wholeClips, clipSearch,
        menuFlagPatch("app.loki.menu.gboardclipboard"),
    )
    execute { }
}

