package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.answerTheScreenLookupWith
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.settingsSearchPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme.themeColoursSettingsPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

/** Every style asks the extension's dispatcher, which hands each call to the style chosen. */
private const val STYLES = "Lapp/morphe/extension/syncforreddit/ui/style/Styles;"
private const val SCREEN = "Lapp/morphe/extension/syncforreddit/ui/style/StyleScreen;"

/** Sync's coordinator, which draws a band under the status bar as the page scrolls under it. */
private const val COORDINATOR =
    "Lcom/laurencedawson/reddit_sync/ui/views/transparent_status/CustomCoordinatorLayout;"

internal const val STYLE_KEY = "sync_up_style"
internal const val STYLE_XML = "cat_sync_up_style"
internal const val STYLE_REFERENCE = "SYNC_UP_STYLE"
private const val STYLE_SCREEN_ID = "8601"
private const val STYLE_TITLE = "Style"
private const val ICON = "outline_color_lens_24"

private const val PREVIEW_KEY = "sync_up_style_preview"
private const val PREVIEW_LAYOUT = "sync_up_style_preview"
private const val PREVIEW_VIEW = "app.morphe.extension.syncforreddit.ui.style.StylePreviewView"
/** The rounded panel Sync's onboarding draws its pictures in. */
private const val PANEL = "com.laurencedawson.reddit_sync.ui.views.onboarding.OnboardingFrameLayout"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"
private const val ROOT_ROW = "com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference"
private const val HEADER = "com.laurencedawson.reddit_sync.ui.preferences.HeaderPreference"

/**
 * The styles in this build. Each style's own patch says it is here as it runs, and the Style
 * page is written from what was said once every patch has run, so a style that is not applied
 * is never offered, and none of them has to depend on another.
 */
internal object Styles {
    /**
     * @param value     What `sync_up_style` holds while it is chosen.
     * @param title     Its name in the choice and in *Customize*.
     * @param summary   What its row in *Customize* says underneath.
     * @param reference The integer naming its own page, which its row leads to.
     * @param files     Its pages' files, led to from the Style page rather than copied.
     * @param order     Where it is listed; Stock is first.
     */
    data class Style(
        val value: String,
        val title: String,
        val summary: String,
        val reference: String,
        val files: List<String>,
        val order: Int,
        val icon: String = "@drawable/$ICON",
    )

    private val styles = linkedMapOf<String, Style>()

    fun add(style: Style) {
        styles[style.value] = style
        // Declared again with every style added: the screen gathered from these is built once
        // every patch has run, and by then this holds every style there is.
        val listed = sorted()
        GatheredSettings.page(
            STYLE_TITLE,
            summary(listed),
            ICON,
            reference = STYLE_REFERENCE,
            files = listOf("res/xml/$STYLE_XML.xml") + listed.flatMap { it.files },
        )
    }

    fun sorted(): List<Style> = styles.values.sortedBy { it.order }

    /** "Sync's own look, glass, or Expressive, and each one's settings", for what is here. */
    fun summary(listed: List<Style>): String {
        val names = listed.map { if (it.value == "stock") "Sync's own look" else
            if (it.value == "glass") "glass" else it.title }
        val joined = when (names.size) {
            1 -> names[0]
            2 -> "${names[0]} or ${names[1]}"
            else -> names.dropLast(1).joinToString(", ") + ", or " + names.last()
        }
        return "$joined, and each one's settings"
    }
}

/**
 * Where Sync colors its floating button: `MonetFab`'s one method that hands Material a
 * background tint, along with the icon's color and the ripple's.
 */
internal val fabIsColoredFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/monet/MonetFab;",
    parameters = listOf(),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString()?.contains("->setBackgroundTintList(") == true
        } == true
    },
)

/** Adds a call to the extension before every return of a method that returns nothing. */
internal fun MutableMethod.callBeforeEachReturn(call: String) {
    val returns = instructions
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .reversed()
    returns.forEach { addInstruction(it, call) }
}

/**
 * The Style page, which takes Theme management's place on the root of the settings: which style
 * Sync is drawn in, and a row under *Customize* leading to each style's own page. Stock is always
 * here, and its page is Sync's own Theme management, untouched.
 */
internal val stylePagePatch = resourcePatch(
    description = "Adds the Style page, listing every style in the build.",
) {
    // After the theme's rows, so that the Style page can take over Theme management's place
    // on the Sync Up screen rather than sit beside it.
    dependsOn(settingsSearchPatch, themeColoursSettingsPatch)

    execute {
        GatheredSettings.withoutPage("Theme management")
        GatheredSettings.notGathered(STYLE_KEY)
        GatheredSettings.searchOn(STYLE_XML, STYLE_TITLE, ICON, reference = STYLE_REFERENCE)

        document("res/values/integers.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            val style = document.createElement("integer")
            style.setAttribute("name", STYLE_REFERENCE)
            style.appendChild(document.createTextNode(STYLE_SCREEN_ID))
            resources.appendChild(style)
        }

        // Sync's Theme management row on the root becomes the Style row, in the same place
        // and with the same icon: Theme management is Stock's settings now, reached from it.
        val stockIcon = document("res/xml/cat_root.xml").use { document ->
            val rows = document.getElementsByTagName(ROOT_ROW)
            val theme = (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("app:preference_ref") == "@integer/MONET_ADVANCED" }
                ?: throw PatchException("The root has no Theme management row to make the Style row")
            theme.setAttribute("android:title", STYLE_TITLE)
            theme.setAttribute("app:preference_ref", "@integer/$STYLE_REFERENCE")
            theme.getAttribute("app:custom_icon")
        }
        // The pictures of each style, and the row on the Style page that shows the one chosen.
        StylePreviews.write(this)
        get("res/layout/$PREVIEW_LAYOUT.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:layout_width=\"match_parent\" android:layout_height=\"wrap_content\"\n" +
                "    android:paddingLeft=\"16dp\" android:paddingRight=\"16dp\"\n" +
                "    android:paddingTop=\"8dp\" android:paddingBottom=\"8dp\">\n" +
                "    <$PANEL android:layout_width=\"match_parent\"\n" +
                "        android:layout_height=\"wrap_content\">\n" +
                "        <$PREVIEW_VIEW android:layout_width=\"match_parent\"\n" +
                "            android:layout_height=\"160dp\" android:layout_margin=\"32dp\" />\n" +
                "    </$PANEL>\n" +
                "</FrameLayout>\n",
        )

        // Written now with Stock's row, since the settings search reads it as the patches
        // finish; each other style's row is added once every patch has run. Built line by line:
        // an indented template is trimmed after what goes into it, which would put spaces in
        // front of the declaration.
        get("res/xml/$STYLE_XML.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n" +
                "    <$HEADER app:title=\"$STYLE_TITLE\" />\n" +
                // A picture of the style chosen, above the choice, as the onboarding shows it.
                "    <Preference android:key=\"$PREVIEW_KEY\" android:selectable=\"false\"\n" +
                "        android:layout=\"@layout/$PREVIEW_LAYOUT\" />\n" +
                "    <PreferenceCategory>\n" +
                "        <$CATEGORY_HEADER app:categoryTitle=\"Style\" />\n" +
                // With the same icon as the page's own row, so its words line up with the rows
                // under it, which all carry one.
                "        <$LIST android:key=\"$STYLE_KEY\" android:title=\"Style\"\n" +
                "            app:icon=\"@drawable/$ICON\"\n" +
                "            android:summary=\"%s\"\n" +
                "            android:entries=\"@array/${STYLE_KEY}_entries\"\n" +
                "            android:entryValues=\"@array/${STYLE_KEY}_values\" />\n" +
                "    </PreferenceCategory>\n" +
                "    <PreferenceCategory>\n" +
                "        <$CATEGORY_HEADER app:categoryTitle=\"Customize\" />\n" +
                "        <$ROOT_ROW android:title=\"Stock\" app:custom_icon=\"$stockIcon\"\n" +
                "            android:summary=\"Sync's own theme: its colors, Monet, and dark mode\"\n" +
                "            app:preference_ref=\"@integer/MONET_ADVANCED\" />\n" +
                "    </PreferenceCategory>\n" +
                "</PreferenceScreen>\n",
        )
        Styles.add(Styles.Style(
            "stock", "Stock", "Sync's own theme: its colors, Monet, and dark mode",
            "MONET_ADVANCED", listOf("res/xml/cat_monet_advanced.xml"), 0, stockIcon,
        ))
    }

    // Once every style's patch has said it is here.
    finalize {
        val listed = Styles.sorted()
        document("res/xml/cat_root.xml").use { document ->
            val rows = document.getElementsByTagName(ROOT_ROW)
            (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("app:preference_ref") == "@integer/$STYLE_REFERENCE" }
                ?.setAttribute("android:summary", Styles.summary(listed))
        }
        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }
            array("${STYLE_KEY}_entries", listed.map { it.title })
            array("${STYLE_KEY}_values", listed.map { it.value })
        }
        // The other styles' rows under Customize, after Stock's.
        document("res/xml/$STYLE_XML.xml").use { document ->
            val rows = document.getElementsByTagName(ROOT_ROW)
            val stock = (0 until rows.length).map { rows.item(it) as Element }.firstOrNull()
                ?: throw PatchException("The Style page has no Customize row for Stock")
            listed.filter { it.value != "stock" }.forEach { style ->
                document.createElement(ROOT_ROW).let { row ->
                    row.setAttribute("android:title", style.title)
                    row.setAttribute("android:summary", style.summary)
                    row.setAttribute("app:custom_icon", style.icon)
                    row.setAttribute("app:preference_ref", "@integer/${style.reference}")
                    stock.parentNode.appendChild(row)
                }
            }
        }
    }
}

/**
 * The hooks every style dresses Sync through: each of Sync's sheets as it is built, each dialog
 * as its builder makes it, the floating button as Sync colors it, and a vote arrow as Sync colors
 * it for a vote. Each hands over to `Styles` in the extension, which asks each style in turn.
 */
internal val styleHooksPatch = bytecodePatch(
    description = "Hands Sync's sheets, dialogs, floating button, and votes to the style chosen.",
) {
    dependsOn(sharedExtensionPatch, stylePagePatch)

    execute {
        requireExtensionMethods(
            "$STYLES->sheet(Ljava/lang/Object;Landroid/view/View;)V",
            "$STYLES->dialog(Landroid/app/Dialog;)V",
            "$STYLES->fab(Landroid/view/View;)V",
            "$STYLES->voteColored(Landroid/view/View;Z)V",
            "$STYLES->statusBand(Landroid/view/View;)V",
            "$STYLES->composer(Ljava/lang/Object;Landroid/view/View;)V",
            "$STYLES->accounts(Ljava/lang/Object;Landroid/view/View;)V",
            "$STYLES->commentFill()I",
            "$STYLES->commentBand(I)I",
            "$STYLES->commentHighlight(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;Landroid/view/View;)V",
            "$STYLES->commentDrawing(Landroid/graphics/Canvas;Landroid/view/View;)V",
            "$STYLES->peek(Landroid/app/Dialog;)V",
            "$STYLES->commentDrawn(Landroid/graphics/Canvas;)V",
            "$STYLES->commentPadded(Landroid/view/View;)V",
            "$SCREEN->screenFor(I)Lpa/d;",
            "$SCREEN->titleFor(I)Ljava/lang/String;",
        )

        // Built by the settings by name, so it has to be public with a public constructor.
        classDefByOrNull(SCREEN)?.takeIf { AccessFlags.PUBLIC.isSet(it.accessFlags) }
            ?: throw PatchException("$SCREEN is not public, so it cannot be built")
        answerTheScreenLookupWith(SCREEN)

        // Every one of Sync's sheets, as it is given its view. A sheet is a window of its own,
        // which the watching of screens does not reach.
        Fingerprint(
            definingClass = "Ls9/f;",
            name = "o2",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $STYLES->sheet(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // Every dialog of Sync's, as its builder makes it, after Material has given it its own
        // background: Material's builder, and the plain one Sync uses a few times.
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
                        addInstruction(
                            index,
                            "invoke-static { v$register }, $STYLES->dialog(Landroid/app/Dialog;)V",
                        )
                    }
            }
        }

        // The account switcher, a dialog of its own rather than one of Sync's sheets, as it
        // builds its view: before each return, handing over the fragment and the view returned.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/AccountPickerFragment;",
            name = "T1",
            returnType = "Landroid/view/View;",
        ).method.apply {
            instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (index, register) ->
                    addInstruction(
                        index,
                        "invoke-static { p0, v$register }, " +
                            "$STYLES->accounts(Ljava/lang/Object;Landroid/view/View;)V",
                    )
                }
        }


        // Sync's writing screens, a window of their own, as their view is made.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/EditFragment;",
            name = "o2",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
            returnType = "V",
        ).method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $STYLES->composer(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // The floating button, straight after Sync colors it.
        fabIsColoredFingerprint.method.callBeforeEachReturn(
            "invoke-static { p0 }, $STYLES->fab(Landroid/view/View;)V",
        )

        // The band Sync's coordinator draws under the status bar, and behind a settings page's
        // toolbar, once the page scrolls under it: as it is colored and as it is faded.
        listOf("n0" to emptyList(), "l0" to listOf("F")).forEach { (name, parameters) ->
            Fingerprint(
                definingClass = COORDINATOR,
                name = name,
                parameters = parameters,
                returnType = "V",
            ).method.callBeforeEachReturn(
                "invoke-static { p0 }, $STYLES->statusBand(Landroid/view/View;)V",
            )
        }

        // A comment's own fill and indent bands, which Sync paints opaque as it draws the
        // comment, so a style that draws its own shape behind the comments needs them clear. The
        // fill's call is swapped for one of the same shape, and each band's color is answered
        // where it lands: the bands are the color helper's answers before the loop that reads
        // whether comments are colorful, which draws the indent lines instead.
        val commentHelper = Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/comments/a;",
            parameters = listOf("Landroid/graphics/Canvas;"),
            returnType = "V",
        )
        commentHelper.method.apply {
            // What the helper draws, its indent lines above all, is kept inside the comment's
            // own shape where a style draws one: Expressive's rounded group had the first line
            // running out past its corner. The helper keeps its row in its one View field. At
            // index 0 nothing is held in v0 yet, and nothing can branch over that index.
            val rowField = commentHelper.classDef.fields.singleOrNull { it.type == "Landroid/view/View;" }
                ?: throw PatchException("A comment's drawing helper does not hold its row")
            callBeforeEachReturn("invoke-static { p1 }, $STYLES->commentDrawn(Landroid/graphics/Canvas;)V")
            addInstructions(0, """
                iget-object v0, p0, $rowField
                invoke-static { p1, v0 }, $STYLES->commentDrawing(Landroid/graphics/Canvas;Landroid/view/View;)V
            """)
            val fills = instructions.withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_STATIC &&
                    (it as ReferenceInstruction).reference.toString() == "Lgb/i;->f()I"
            }.map { it.index }
            if (fills.isEmpty()) throw PatchException("A comment is not drawn in the card color")
            fills.forEach {
                replaceInstruction(it, "invoke-static { }, $STYLES->commentFill()I")
            }
            val colorful = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_BOOLEAN &&
                    (it as ReferenceInstruction).reference.toString().endsWith("->colorfulComments:Z")
            }
            if (colorful < 0) throw PatchException("A comment's indent lines are not where expected")
            instructions.withIndex().filter { (at, it) ->
                at < colorful && it.opcode == Opcode.INVOKE_DIRECT &&
                    (it as ReferenceInstruction).reference.toString().endsWith(";->a(I)I")
            }.map { it.index }.reversed().forEach { at ->
                val result = instructions[at + 1] as? OneRegisterInstruction
                    ?: throw PatchException("A comment's band color is not kept")
                addInstructions(at + 2, """
                    invoke-static { v${result.registerA} }, $STYLES->commentBand(I)I
                    move-result v${result.registerA}
                """)
            }
        }

        // Where the helper pads its row: the depth times the indent, plus a side padding that
        // Sync's Padding style chooses (16dp, or 8dp and 10dp for the smallest two), on both
        // sides. A style drawing each comment as a card inset from the screen wants more room
        // than that inside it, so the row is handed over once Sync has padded it. The method
        // holds only its parameters, and the depth in p1 is used up by then.
        val rowOfHelper = commentHelper.classDef.fields.single { it.type == "Landroid/view/View;" }
        val padded = commentHelper.classDef.methods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("I", "I", "Z", "Z") &&
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.INVOKE_VIRTUAL &&
                        (it as ReferenceInstruction).reference.toString() == "Landroid/view/View;->setPadding(IIII)V"
                } == true
        } ?: throw PatchException("A comment's row is not padded where expected")
        padded.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .reversed().forEach { at ->
                    addInstructions(at, """
                        iget-object p1, p0, $rowOfHelper
                        invoke-static { p1 }, $STYLES->commentPadded(Landroid/view/View;)V
                    """)
                }
        }

        // The rectangle Sync draws over the whole of a highlighted comment, as one is while its
        // actions are open, after drawing the comment. Each is a range of the canvas, the four
        // edges, and the paint, and the row itself is the register straight after them, so the
        // row is handed over by widening the range by one.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/comments/CommentRow;",
            name = "draw",
            parameters = listOf("Landroid/graphics/Canvas;"),
            returnType = "V",
        ).method.apply {
            val self = implementation!!.registerCount - 2
            val rects = instructions.withIndex().filter { (_, it) ->
                it.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    (it as ReferenceInstruction).reference.toString() ==
                    "Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V"
            }
            if (rects.isEmpty()) throw PatchException("A comment's highlight is not drawn")
            rects.forEach { (at, it) ->
                val range = it as RegisterRangeInstruction
                if (range.startRegister + range.registerCount != self) {
                    throw PatchException("A comment's highlight is not drawn beside the row")
                }
                replaceInstruction(at, "invoke-static/range { v${range.startRegister} .. v$self }, " +
                    "$STYLES->commentHighlight(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;" +
                    "Landroid/view/View;)V")
            }
        }

        // The preview a picture opens when held in a feed, which none of the sheet or dialog
        // hooks reach: handed over as it is made, just before onCreateDialog returns it.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/ImagePeekDialogFragment;",
            name = "C3",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "Landroid/app/Dialog;",
        ).method.apply {
            // Straight after the builder hands the dialog over, which every path runs: a call
            // in front of the return was jumped over by the goto the ordinary path ends in.
            val built = instructions.withIndex().firstOrNull { (at, it) ->
                it.opcode == Opcode.MOVE_RESULT_OBJECT && at > 0 &&
                    instructions[at - 1].let { call ->
                        call is ReferenceInstruction &&
                            call.reference.toString().endsWith("->a()Landroidx/appcompat/app/b;")
                    }
            } ?: throw PatchException("The picture preview does not build its dialog where expected")
            val register = (built.value as OneRegisterInstruction).registerA
            addInstruction(built.index + 1,
                "invoke-static { v$register }, $STYLES->peek(Landroid/app/Dialog;)V")
        }

        // What Sync last colored each vote arrow for, so a style can show which way it went.
        listOf("UpvoteButton", "DownvoteButton").forEach { button ->
            Fingerprint(
                definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/buttons/$button;",
                name = "f",
                parameters = listOf("Z"),
                returnType = "V",
            ).method.addInstruction(
                0,
                "invoke-static { p0, p1 }, $STYLES->voteColored(Landroid/view/View;Z)V",
            )
        }
    }
}
