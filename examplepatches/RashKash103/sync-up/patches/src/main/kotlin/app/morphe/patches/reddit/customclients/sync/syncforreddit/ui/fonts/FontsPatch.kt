package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.fonts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

private const val FONTS = "Lapp/morphe/extension/syncforreddit/ui/fonts/Fonts;"
private const val EVERYWHERE = "Lapp/morphe/extension/syncforreddit/ui/fonts/Everywhere;"

/** Where the fonts are kept in the bundle, and where they go in the app. Matches the extension. */
private const val BUNDLED = "sync_up_fonts"
private const val ASSETS = "assets/sync_up_fonts"
private val FILES = listOf(
    "inter", "geist", "figtree", "manrope", "plusjakartasans", "nunito", "lora",
    "atkinsonhyperlegiblenext", "spacegrotesk", "lexend", "shantellsans", "fredoka", "caveat",
    "pixelifysans", "playpensans", "patrickhand", "googlesansflex",
)

private const val PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences"
private const val CATEGORY_HEADER = "$PREFERENCES.defaults.CategoryHeaderPreference"
private const val LIST = "$PREFERENCES.defaults.SyncListPreference"
private const val ROW = "$PREFERENCES.defaults.SyncPreference"
private const val CHECK_BOX = "$PREFERENCES.defaults.SyncCheckBoxPreference"
private const val KEY = "sync_up_font"
private const val EVERYWHERE_KEY = "sync_up_font_everywhere"

/**
 * Every family, in the order of its number. A family's place here is part of what a reader's
 * choice is kept as, so this list only ever grows at the end, and must match `Fonts.FAMILIES` in
 * the extension exactly. `test/check_fonts.py` checks that it does.
 */
private val IDS = listOf(
    "system", "roboto", "google_sans", "inter", "geist", "figtree", "manrope", "plusjakartasans",
    "nunito", "lora", "atkinsonhyperlegiblenext", "spacegrotesk", "lexend", "shantellsans",
    "fredoka", "caveat", "pixelifysans", "playpensans", "patrickhand", "roboto_slab",
    "roboto_condensed", "roboto_mono", "googlesansflex",
)

/**
 * The families as each view's font list shows them, in whatever order reads best. Moving one here
 * changes nothing a reader has chosen, since each entry's value is its place in [IDS]. The app
 * font's own picker, `FontPicker`, keeps its order the same way.
 */
private val ORDER = listOf(
    "system" to "System",
    "roboto" to "Roboto",
    "google_sans" to "Google Sans",
    "googlesansflex" to "Google Sans Flex",
    "inter" to "Inter",
    "geist" to "Geist",
    "figtree" to "Figtree",
    "manrope" to "Manrope",
    "plusjakartasans" to "Plus Jakarta Sans",
    "nunito" to "Nunito",
    "lora" to "Lora",
    "atkinsonhyperlegiblenext" to "Atkinson Hyperlegible Next",
    "spacegrotesk" to "Space Grotesk",
    "lexend" to "Lexend",
    "shantellsans" to "Shantell Sans",
    "fredoka" to "Fredoka",
    "caveat" to "Caveat",
    "pixelifysans" to "Pixelify Sans",
    "playpensans" to "Playpen Sans",
    "patrickhand" to "Patrick Hand",
    "roboto_slab" to "Roboto Slab",
    "roboto_condensed" to "Roboto Condensed",
    "roboto_mono" to "Roboto Mono",
)


/** Matches the extension: "App font" in a view's list, and where a picked family starts. */
private const val APP_FONT = 299
private const val PICKED = 300

/** `t7.r0.d(I)`, which hands out the typeface for one of Sync's font numbers. */
private val typefaceForNumberFingerprint = Fingerprint(
    definingClass = "Lt7/r0;",
    name = "d",
    parameters = listOf("I"),
    returnType = "Landroid/graphics/Typeface;",
)

/**
 * Sync's font list for a part of a view, `ea/b`. Its size list, `ea/a`, is headed with the same
 * words by mistake, so it is told apart by drawing each entry in its font, which the size list
 * does not: hooking that one instead would rewrite sizes as though they were fonts.
 */
private val fontListFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Select typeface"),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.implementation?.instructions?.any {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Lt7/r0;->d(I)Landroid/graphics/Typeface;"
            } == true
        }
    },
)

/** Sync's "Select property" sheet for a part of a view, `ea/c`, offering its font and its size. */
private val propertySheetFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Select property"),
)

private const val SELECTION_ENTRY =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/AbstractSelectionDialogBottomSheet\$h;"
private const val WEIGHTS = "Lapp/morphe/extension/syncforreddit/ui/fonts/Weights;"
private const val PICKER = "Lapp/morphe/extension/syncforreddit/ui/fonts/FontPicker;"

private fun bundled(name: String): ByteArray =
    object {}.javaClass.classLoader.getResourceAsStream("$BUNDLED/$name")?.use { it.readBytes() }
        ?: throw PatchException("$name is not in the bundle")

/** Writes the fonts and their licenses into the app, the font lists, and the settings rows. */
private val fontsResourcePatch = resourcePatch(
    description = "Adds the fonts, the font lists, and the app font's rows to General.",
) {
    execute {
        FILES.forEach { family ->
            get("$ASSETS/$family.ttf").apply { parentFile.mkdirs() }.writeBytes(bundled("$family.ttf"))
            get("$ASSETS/$family-OFL.txt").writeBytes(bundled("$family-OFL.txt"))
        }

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val arrays = document.getElementsByTagName("string-array")
            fun named(name: String) = (0 until arrays.length).map { arrays.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == name }
                ?: throw PatchException("Sync's font list $name is not there")
            fun fill(array: Element, items: List<String>) {
                while (array.firstChild != null) array.removeChild(array.firstChild)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
            }
            // Each view's list: the app font, then every family, which keeps the weight the
            // part already had. What was kept before is shown as the entry it now falls under.
            if (ORDER.map { it.first }.sorted() != IDS.sorted()) {
                throw PatchException("The font list's order does not name every family once")
            }
            fill(named("typeface"), listOf("App font") + ORDER.map { it.second })
            fill(named("typeface_values"), listOf(APP_FONT.toString()) +
                ORDER.map { (PICKED + IDS.indexOf(it.first)).toString() })

            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                fill(array, items)
                resources.appendChild(array)
            }
        }

        GatheredSettings.gather("Fonts", ours = listOf(KEY, EVERYWHERE_KEY),
            theirs = listOf("fontsize_preference"))
        document("res/xml/cat_general.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val gestures = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Gestures" }
                ?.parentNode as? Element
                ?: throw PatchException("No Gestures category to put the app font's rows after")
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Font")
                category.appendChild(header)
            }
            // Opens a picker showing each family in itself, wired as the screen loads. It keeps
            // the family as text under the same key a list would, so a backup is unchanged.
            document.createElement(ROW).let { row ->
                row.setAttribute("android:key", KEY)
                row.setAttribute("android:title", "App font")
                row.setAttribute("android:summary", " ")
                category.appendChild(row)
            }
            // Sync's own base size, moved here from further down the same screen: the size and
            // the font are chosen together. Its key is Sync's and unchanged.
            val rows = document.getElementsByTagName(LIST)
            val size = (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "fontsize_preference" }
                ?: throw PatchException("Sync's base font size row is not on General")
            size.parentNode.removeChild(size)
            category.appendChild(size)
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", EVERYWHERE_KEY)
                row.setAttribute("android:title", "Use the font everywhere")
                row.setAttribute("android:summary",
                    "Menus, sheets, dialogs, and settings too, as well as posts and comments")
                row.setAttribute("android:defaultValue", "true")
                category.appendChild(row)
            }
            gestures.parentNode.insertBefore(category, gestures.nextSibling)
        }
    }
}

@Suppress("unused")
val fontsPatch = bytecodePatch(
    name = "Fonts",
    description = "Adds an app font, chosen under Settings > General, and families to pick for " +
            "each view's titles, descriptions, and text, each drawn at the weight that part " +
            "already had. Adds Inter, Geist, Figtree, Manrope, and Plus Jakarta Sans.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, fontsResourcePatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$FONTS->typeface(I)Landroid/graphics/Typeface;",
            "$FONTS->shown(I)I",
            "$FONTS->saved(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            "$EVERYWHERE->watch(Landroid/app/Application;)V",
            "$EVERYWHERE->dialog(Landroid/app/Dialog;)V",
            "$EVERYWHERE->view(Landroid/view/View;)V",
            "$WEIGHTS->add(Ljava/lang/Object;)V",
            "$PICKER->settle(Lpa/d;)V",
            "$WEIGHTS->tapped(Ljava/lang/Object;Ljava/lang/Object;)Z",
        )

        // Every font Sync asks for, answered first: a family of ours, or one of Sync's sans fonts
        // drawn in the app font. Nothing is set at index 0 yet, so v0 is free.
        typefaceForNumberFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                invoke-static { p0 }, $FONTS->typeface(I)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :sync_answers_it
                return-object v0
                """,
                ExternalLabel("sync_answers_it", getInstruction(0)),
            )
        }

        // The font list: what it shows as chosen, and what it keeps for a choice.
        val list = fontListFingerprint.originalClassDef.type
        var reads = 0
        var saves = 0
        mutableClassDefBy(list).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            // Reading the kept number, by key, for the list to find among its entries.
            instructions.withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_VIRTUAL && (it as ReferenceInstruction).reference.toString() ==
                    "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;->e(Ljava/lang/String;)I"
            }.reversed().forEach { (at, _) ->
                val result = method.getInstruction(at + 1) as? OneRegisterInstruction
                    ?: throw PatchException("$list does not keep the font it reads")
                method.addInstructions(at + 2, """
                    invoke-static { v${result.registerA} }, $FONTS->shown(I)I
                    move-result v${result.registerA}
                """)
                reads++
            }
            // Keeping a choice: the value handed to Sync's setter, by key.
            method.implementation!!.instructions.toList().withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_VIRTUAL && (it as ReferenceInstruction).reference.toString() ==
                    "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;->C(Ljava/lang/String;Ljava/lang/String;)V"
            }.reversed().forEach { (at, call) ->
                val registers = call as FiveRegisterInstruction
                val key = registers.registerD
                val value = registers.registerE
                method.addInstructions(at, """
                    invoke-static { v$key, v$value }, $FONTS->saved(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$value
                """)
                saves++
            }
        }
        // The list throws for a kept number it cannot find, so both have to be in place.
        if (reads != 1 || saves != 1) {
            throw PatchException("The font list $list reads its font $reads times and keeps it $saves times")
        }

        // A Weight entry on the "Select property" sheet, beside the font and the size: added as
        // the sheet builds its entries, and a tap on it answered before Sync's own.
        mutableClassDefBy(propertySheetFingerprint.originalClassDef.type).methods.apply {
            val builds = single { method ->
                method.returnType == "V" && method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.CONST_STRING &&
                            (it as ReferenceInstruction).reference.toString() == "Typeface"
                    } == true
            }
            val returns = builds.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            if (returns.size != 1) throw PatchException("The property sheet builds its entries oddly")
            builds.addInstruction(returns.single(), "invoke-static { p0 }, $WEIGHTS->add(Ljava/lang/Object;)V")

            val taps = single { method ->
                method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf(SELECTION_ENTRY)
            }
            taps.addInstructionsWithLabels(
                0,
                """
                invoke-static { p0, p1 }, $WEIGHTS->tapped(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sync_answers_it
                return-void
                """,
                ExternalLabel("sync_answers_it", taps.getInstruction(0)),
            )
        }

        // As a settings screen finishes loading its rows, to wire up the app font's row.
        Fingerprint(
            definingClass = "Lpa/d;",
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(instructions.count() - 1, "invoke-static { p0 }, $PICKER->settle(Lpa/d;)V")
        }

        // The app font everywhere else: every screen, every one of Sync's sheets as it is given
        // its view, and every dialog Sync's builders make.
        applicationStartsFingerprint.method.addInstruction(
            0, "invoke-static { p0 }, $EVERYWHERE->watch(Landroid/app/Application;)V",
        )
        listOf("Ls9/f;", "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/EditFragment;").forEach {
            Fingerprint(
                definingClass = it,
                name = "o2",
                parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
                returnType = "V",
            ).method.addInstruction(0, "invoke-static { p1 }, $EVERYWHERE->view(Landroid/view/View;)V")
        }
        listOf(
            "Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;",
            "Landroidx/appcompat/app/b\$a;",
        ).forEach { builder ->
            Fingerprint(
                definingClass = builder,
                name = "a",
                parameters = listOf(),
                returnType = "Landroidx/appcompat/app/b;",
            ).method.apply {
                instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index to (it.value as OneRegisterInstruction).registerA }
                    .reversed()
                    .forEach { (index, register) ->
                        addInstruction(index,
                            "invoke-static { v$register }, $EVERYWHERE->dialog(Landroid/app/Dialog;)V")
                    }
            }
        }
    }
}
