package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val THEME_COLOURS =
    "Lapp/morphe/extension/syncforreddit/ui/theme/ThemeColours;"

/** The preview's one-pane and two-pane drawing. */
internal const val PANE_PREVIEW =
    "Lapp/morphe/extension/syncforreddit/ui/theme/PanePreview;"

/** The navigation rail, which takes the bar colour from one call. */
private const val RAIL = "Lcom/laurencedawson/reddit_sync/ui/views/main/SyncNavigationRailView;"

/** Theme management's preview row, which binds the mock screens and the buttons below them. */
private const val PREVIEW_ROW =
    "Lcom/laurencedawson/reddit_sync/ui/preferences/custom/ThemePreviewPreference;"

/**
 * The parts of the theme, by the method of Sync's palette that works each out, in the order the
 * extension numbers them. `ThemeColours.ROLES` is the other half of this list.
 */
internal val THEME_ROLES = listOf("Q", "g", "i", "y", "G", "N")

/**
 * Parts of the palette only the Glass style colors, by their place in `ThemeColours.ROLES`:
 * primary text, secondary text, and the highlight. Stock leaves them to Sync's own overrides,
 * so the extension answers nothing for them there.
 */
internal val GLASS_ROLES = mapOf("E" to 11, "L" to 12, "r" to 13)

@Suppress("unused")
val themeColoursPatch = bytecodePatch(
    name = "More theme colors",
    description = "Adds link, background, card, chip, icon, bar, selected tab, rail, pane " +
            "divider, and navigation pill colors to Theme management, set separately for dark " +
            "and light mode, and lets its preview show two panes and the navigation pill.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch, themeColoursSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$THEME_COLOURS->colour(IZ)I",
            "$THEME_COLOURS->forget()V",
            "$THEME_COLOURS->isOurs(Ljava/lang/String;)Z",
            "$THEME_COLOURS->read(Ljava/lang/String;)I",
            "$THEME_COLOURS->wrote(Ljava/lang/String;I)V",
            "$THEME_COLOURS->automatic(Ljava/lang/String;)I",
            "$THEME_COLOURS->link()I",
            "$THEME_COLOURS->hash(I)I",
            "$THEME_COLOURS->linkFor(Z)I",
            "$THEME_COLOURS->share(Lorg/json/JSONObject;)V",
            "$THEME_COLOURS->loaded(Lorg/json/JSONObject;)V",
            "$THEME_COLOURS->rail(I)I",
            "$THEME_COLOURS->pill(Z)I",
            "$THEME_COLOURS->readTitle(I)I",
            "$THEME_COLOURS->panes(Landroid/view/View;)V",
            "$PANE_PREVIEW->dress(Landroid/view/View;Z)V",
            "$PANE_PREVIEW->bind(Ljava/lang/Object;Landroid/view/View;)V",
            "$PANE_PREVIEW->begin(Landroid/view/View;)V",
        )

        // Each part of the theme: asked of the reader's choice first, and worked out by Sync
        // only where there is none. Index 0 is reached by every call, and nothing before it can
        // be in use, so the first register is free there.
        val palette = mutableClassDefBy(paletteFingerprint.originalClassDef.type)
        (THEME_ROLES.withIndex().associate { it.value to it.index } + GLASS_ROLES).forEach { (name, index) ->
            val method = palette.methods.singleOrNull { method ->
                method.name == name &&
                        method.returnType == "I" &&
                        method.parameterTypes.map { it.toString() } == listOf("Z") &&
                        AccessFlags.STATIC.isSet(method.accessFlags)
            } ?: throw PatchException("The palette has no part of the theme called $name")

            method.addInstructionsWithLabels(
                0,
                """
                    const/16 v0, $index
                    invoke-static { v0, p0 }, $THEME_COLOURS->colour(IZ)I
                    move-result v0
                    if-eqz v0, :as_sync
                    return v0
                """,
                ExternalLabel("as_sync", method.getInstruction(0)),
            )
        }

        // The parts asked of the palette by name rather than hooked in it: the pill's two, which
        // are what its callout card is drawn in. A row showing "automatic" for either asks the
        // palette by reflection, so a palette without them is a patch failure, not a dead row.
        listOf("n", "A").forEach { name ->
            palette.methods.singleOrNull { method ->
                method.name == name && method.returnType == "I" &&
                        method.parameterTypes.map { it.toString() } == listOf("Z") &&
                        AccessFlags.STATIC.isSet(method.accessFlags)
            } ?: throw PatchException("The palette has no part of the theme called $name")
        }

        // Sync's summary of its theme, which decides whether a screen is redrawn when the theme
        // changes and whether one further back is redrawn when it comes into view. The colours
        // chosen here are folded in just before it is handed back; it ends in a single return
        // that nothing branches to, so the call is on the only path there is.
        val summary = palette.methods.singleOrNull { method ->
            method.returnType == "I" && method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any {
                        (it as? ReferenceInstruction)?.reference?.toString() ==
                                "Ljava/lang/String;->hashCode()I"
                    } == true
        } ?: throw PatchException("The palette has no summary of the theme")
        summary.implementation!!.instructions.let { instructions ->
            val returned = instructions.indexOfLast { it.opcode == Opcode.RETURN }
            if (returned < 0 || instructions.count { it.opcode == Opcode.RETURN } != 1) {
                throw PatchException("The theme's summary does not end in one return")
            }
            val register = (instructions[returned] as OneRegisterInstruction).registerA
            summary.addInstructions(
                returned,
                """
                    invoke-static { v$register }, $THEME_COLOURS->hash(I)I
                    move-result v$register
                """,
            )
        }

        // What was read is thrown away whenever Sync works its palette out again, which it does
        // after any colour of the theme is changed, and whenever it reads its settings in afresh,
        // which a restore and a change of account both do.
        paletteReloadFingerprint.method.addInstruction(0, "invoke-static { }, $THEME_COLOURS->forget()V")
        settingsLoadFingerprint.method.addInstruction(0, "invoke-static { }, $THEME_COLOURS->forget()V")

        // Sync's colour row, used for ours as well. It knows its six keys and throws for any
        // other, so ours are answered before it is asked.
        colourRowDefaultFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $THEME_COLOURS->isOurs(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :theirs
                invoke-static { p1 }, $THEME_COLOURS->automatic(Ljava/lang/String;)I
                move-result v0
                return v0
            """,
            ExternalLabel("theirs", colourRowDefaultFingerprint.method.getInstruction(0)),
        )

        // The row reads and writes its colour through a field of Sync's settings named after
        // the key, found by reflection, and a key of ours has no such field.
        settingReadFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $THEME_COLOURS->isOurs(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :theirs
                invoke-static { p1 }, $THEME_COLOURS->read(Ljava/lang/String;)I
                move-result v0
                return v0
            """,
            ExternalLabel("theirs", settingReadFingerprint.method.getInstruction(0)),
        )
        settingWriteFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $THEME_COLOURS->isOurs(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :theirs
                invoke-static { p1, p2 }, $THEME_COLOURS->wrote(Ljava/lang/String;I)V
                return-void
            """,
            ExternalLabel("theirs", settingWriteFingerprint.method.getInstruction(0)),
        )
        // Links. Every text view takes its link colour from one private method of its own,
        // which answers with the highlight colour; the reader's link colour is asked first.
        textViewDressedFingerprint.method.let { dressing ->
            val linked = dressing.implementation!!.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString()
                    ?.endsWith("->setLinkTextColor(I)V") == true
            }
            val asked = (linked - 1 downTo 0).map { dressing.getInstruction(it) }
                .firstOrNull { it.opcode == Opcode.INVOKE_DIRECT }
                ?.let { (it as ReferenceInstruction).reference as MethodReference }
                ?.takeIf { it.returnType == "I" && it.parameterTypes.isEmpty() }
                ?: throw PatchException("A text view's link color is not asked of itself")
            val colouring = mutableClassDefBy(asked.definingClass).methods.single {
                it.name == asked.name && it.returnType == "I" && it.parameterTypes.isEmpty()
            }
            colouring.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $THEME_COLOURS->link()I
                    move-result v0
                    if-eqz v0, :highlight
                    return v0
                """,
                ExternalLabel("highlight", colouring.getInstruction(0)),
            )
        }

        // The theme's preview draws its link example in the highlight colour, asked for once and
        // directly, so the call is swapped for one of the same shape that answers with the link
        // colour where one is chosen. Nothing about the registers changes.
        themePreviewFingerprint.method.let { preview ->
            val asked = preview.implementation!!.instructions.withIndex().filter { (_, it) ->
                (it as? ReferenceInstruction)?.reference?.toString() == "Lgb/i;->r(Z)I"
            }
            if (asked.size != 1) {
                throw PatchException("The theme preview asks for the highlight ${asked.size} times")
            }
            val (index, call) = asked.single()
            val dark = (call as FiveRegisterInstruction).registerC
            preview.replaceInstruction(
                index,
                "invoke-static { v$dark }, $THEME_COLOURS->linkFor(Z)I",
            )
        }

        // *Share theme* writes only Sync's own keys, so ours are added to what it is about to
        // share, just before it notes whether the system's colours are in use.
        shareThemeFingerprint.method.let { sharing ->
            val noted = sharing.implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as StringReference).string ==
                        "monet_system"
            }
            val put = sharing.implementation!!.instructions.drop(noted).firstOrNull {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;"
            } as? FiveRegisterInstruction
                ?: throw PatchException("Share theme does not write the theme where expected")
            // After the string rather than in front of it: the loop that writes Sync's own keys
            // ends by jumping to that string, and code put in front of a jump's target is
            // jumped over. The string's register is not the theme's, which the call below
            // checks by reading the register the theme is put into.
            if (put.registerC == (sharing.getInstruction(noted) as OneRegisterInstruction).registerA) {
                throw PatchException("Share theme writes its note over the theme")
            }
            sharing.addInstruction(
                noted + 1,
                "invoke-static { v${put.registerC} }, $THEME_COLOURS->share(Lorg/json/JSONObject;)V",
            )
        }

        // *Load theme* reads only Sync's own keys back, so ours are read from the same theme
        // once it has finished, just before it says the theme was loaded.
        loadThemeFingerprint.method.let { loading ->
            val instructions = loading.implementation!!.instructions
            val made = instructions.firstOrNull {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V"
            } as? FiveRegisterInstruction
                ?: throw PatchException("Load theme does not read the theme where expected")
            val said = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as StringReference).string ==
                        "Theme loaded"
            }
            // What follows the theme being read stays in that register until the theme is
            // loaded: nothing between writes to it, which is checked rather than trusted.
            val theme = made.registerC
            val overwritten = instructions.subList(instructions.indexOfFirst { it === made } + 1, said)
                .any { (it as? OneRegisterInstruction)?.registerA == theme && it.opcode.setsRegister() }
            if (overwritten) throw PatchException("Load theme reuses the register the theme is in")
            loading.addInstruction(
                said,
                "invoke-static { v$theme }, $THEME_COLOURS->loaded(Lorg/json/JSONObject;)V",
            )
        }

        // The rail asks Sync's bar colour once, as it is dressed, which is when the tablet layout
        // is built and whenever the theme changes. Its answer is handed to the rail colour, which
        // keeps it where none is chosen, and the line between the panes is coloured then too.
        mutableClassDefBy(RAIL).methods.filter { it.implementation != null }.let { methods ->
            var answered = 0
            methods.forEach { method ->
                val instructions = method.implementation!!.instructions.toList()
                val at = instructions.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() == "Lgb/i;->F()I"
                }
                if (at < 0) return@forEach
                if (AccessFlags.STATIC.isSet(method.accessFlags)) {
                    throw PatchException("The rail asks its color from a static method")
                }
                val result = instructions[at + 1] as? OneRegisterInstruction
                    ?: throw PatchException("The rail does not keep the color it asks for")
                method.addInstructions(
                    at + 2,
                    """
                    invoke-static { v${result.registerA} }, $THEME_COLOURS->rail(I)I
                    move-result v${result.registerA}
                    invoke-static { p0 }, $THEME_COLOURS->panes(Landroid/view/View;)V
                    """,
                )
                answered++
            }
            if (answered != 1) throw PatchException("The rail asks its color $answered times")
        }

        // A read post's title: StyleSingleton's (Context, read, dark) answer, at the one call
        // giving the read color. Its three registers are its parameters, so the color is
        // answered where it lands rather than at the top.
        Fingerprint(
            definingClass = "Lj9/g;",
            parameters = listOf("Landroid/content/Context;", "Z", "Z"),
            returnType = "I",
        ).method.apply {
            val read = implementation!!.instructions.withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_STATIC &&
                    (it as ReferenceInstruction).reference.toString() == "Lgb/i;->K()I"
            }.map { it.index }
            if (read.size != 1) throw PatchException("A read title is colored ${read.size} times")
            val result = getInstruction<OneRegisterInstruction>(read.single() + 1).registerA
            addInstructions(read.single() + 2, """
                invoke-static { v$result }, $THEME_COLOURS->readTitle(I)I
                move-result v$result
            """)
        }

        // The preview's mock screens, redrawn in two panes where that is chosen, once Sync has
        // coloured them. The flag the method opens by reading says which is the dark one.
        themePreviewFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val dark = instructions.first() as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            if (instructions.first().opcode != Opcode.IGET_BOOLEAN || dark == null) {
                throw PatchException("The preview does not begin by asking which mode it shows")
            }
            val field = (instructions.first() as ReferenceInstruction).reference.toString()
            if (instructions.last().opcode != Opcode.RETURN_VOID ||
                instructions.count { it.opcode == Opcode.RETURN_VOID } != 1
            ) {
                throw PatchException("The preview has more than one way out")
            }
            addInstructions(
                instructions.size - 1,
                """
                iget-boolean v0, p0, $field
                invoke-static { p0, v0 }, $PANE_PREVIEW->dress(Landroid/view/View;Z)V
                """,
            )
            // And before Sync colors it, which style's colors it is to be colored in.
            addInstruction(0, "invoke-static { p0 }, $PANE_PREVIEW->begin(Landroid/view/View;)V")
        }

        // And the row holding them, which binds Sync's Automatic and Manual selection buttons and
        // now the One pane and Two panes pair beneath them.
        mutableClassDefBy(PREVIEW_ROW).methods.single { method ->
            method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf("Landroidx/preference/h;")
        }.apply {
            val instructions = implementation!!.instructions.toList()
            val kept = instructions.firstOrNull {
                it.opcode == Opcode.IPUT_OBJECT &&
                        (it as ReferenceInstruction).reference.toString().endsWith(":Landroid/view/View;")
            }?.let { (it as ReferenceInstruction).reference.toString() }
                ?: throw PatchException("The preview row does not keep its view")
            if (instructions.last().opcode != Opcode.RETURN_VOID) {
                throw PatchException("The preview row does not end where expected")
            }
            addInstructions(
                instructions.size - 1,
                """
                iget-object v0, p0, $kept
                invoke-static { p0, v0 }, $PANE_PREVIEW->bind(Ljava/lang/Object;Landroid/view/View;)V
                """,
            )
        }
    }
}
