/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.goodreads.shared.Constants.EXPRESSIVE
import app.fakh.patches.goodreads.shared.themeSwitchesPatch
import app.fakh.patches.shared.Variants
import app.fakh.patches.shared.featuresPatch
import app.fakh.patches.shared.register
import app.fakhradio.patches.shared.setElementAttributes
import app.fakhradio.patches.shared.setResourceValues
import app.fakhradio.patches.shared.setStyleItem
import app.fakhradio.patches.shared.writeResourceFile
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID = "xmlns:android=\"http://schemas.android.com/apk/res/android\""

/** Card fill: a color one step off the page in both of the app's themes. */
private const val CARD = "@color/colorBackgroundAlt"

/** A filled card without an outline, with [padding] (a `<padding>` element, or nothing) around its content. */
private fun card(padding: String) =
    """<shape $ANDROID><solid android:color="$CARD" /><corners android:radius="20dp" />$padding</shape>"""

/** The boxed feed card, whose outer layer only pads it from the screen edges. */
private fun boxedCard(top: String, bottom: String) =
    """<layer-list $ANDROID>
    <item><shape><padding android:left="@dimen/boxed_padding_outside" android:right="@dimen/boxed_padding_outside" /></shape></item>
    <item><shape><solid android:color="$CARD" /><corners android:radius="20dp" />
        <padding android:top="@dimen/$top" android:bottom="@dimen/$bottom" /></shape></item>
</layer-list>"""

/** A bottom sheet with the extra large top corners. */
private fun sheet(color: String) =
    """<shape $ANDROID><solid android:color="@color/$color" /><corners android:topLeftRadius="28dp" android:topRightRadius="28dp" /></shape>"""

private val drawables = mapOf(
    // The search bar: a filled pill.
    "search_bar_bg" to
        """<shape $ANDROID><solid android:color="@color/colorBackgroundSpoilerTooltipBase" /><corners android:radius="28dp" /></shape>""",
    "update_card_background" to
        """<layer-list $ANDROID>
    <item><shape><padding android:bottom="@dimen/spacing_small" /><solid android:color="@color/colorBackgroundBodyBase" /></shape></item>
    <item android:left="8dp" android:right="8dp"><shape><solid android:color="$CARD" /><corners android:radius="20dp" /></shape></item>
</layer-list>""",
    "card_background" to boxedCard("boxed_padding_inside_top", "boxed_padding_inside_left"),
    "card_background_new_updates" to boxedCard("boxed_padding_inside_top_small", "boxed_padding_inside_left_small"),
    "flat_card_background" to card(""),
    "rec_card_background" to card("""<padding android:top="@dimen/rec_card_padding" android:bottom="@dimen/rec_card_padding" />"""),
    // A tag with books, which My Books draws as selected: a filled chip without the outline.
    "shelf_chip_background_selected" to
        """<shape $ANDROID><solid android:color="@color/tag_chip_selected_background_color" /><corners android:radius="@dimen/rounded_corner_tag_radius" /></shape>""",
    // The neutral fill of a tag without books and of the buttons on My Books, apart from the accent of the tags.
    "shelf_chip_background" to
        """<shape $ANDROID><solid android:color="@color/colorBackgroundDivider" /><corners android:radius="@dimen/rounded_corner_tag_radius" /></shape>""",
    "bg_bottom_sheet_dialog" to sheet("colorBackgroundBodyBase"),
    "bg_buy_button_bottom_sheet" to sheet("bottom_sheet_color"),
    "bg_pre_release_bottom_sheet" to sheet("bottom_sheet_color"),
)

/** The look of a tonal button: the filled chip, with the press ripple on top. */
private val tonal = mapOf(
    "android:background" to "@drawable/shelf_chip_background",
    "android:foreground" to "?android:selectableItemBackground",
    "android:textAllCaps" to "false",
    "android:textSize" to "14sp",
)

/** The element of the document with the id [name], which the update must still have. */
private fun Document.byId(name: String): Element {
    val nodes = getElementsByTagName("*")
    return (0 until nodes.length).map { nodes.item(it) as Element }
        .singleOrNull { it.getAttribute("android:id") == "@id/$name" }
        ?: throw PatchException("Goodreads: no view with the id $name.")
}

private fun Element.set(attributes: Map<String, String>) = attributes.forEach { (name, value) -> setAttribute(name, value) }

/** The icons of the More sheet, each drawn on its own circle. The reading challenge draws its two parts apart. */
private val moreIcons = listOf(
    "best_books", "friends", "giveaways", "groups", "help", "profile", "scan_books", "settings", "top_picks",
).map { "ic_more_tab_$it" }

/** A square with 20 unit corners, [size] units wide and tall from [left], [top]. */
private fun tile(left: Int, top: Int, size: Int): String {
    val side = size - 40
    return "M${left + 20},${top}h${side}a20,20 0,0 1,20 20v${side}a20,20 0,0 1,-20 20h-${side}" +
        "a20,20 0,0 1,-20 -20v-${side}a20,20 0,0 1,20 -20z"
}

/** Hides the dividing lines of a layout, keeping their space. */
private fun Document.clearDividers() {
    val views = getElementsByTagName("View")
    (0 until views.length).map { views.item(it) as Element }
        .filter { it.getAttribute("style") == "@style/divider" }
        .forEach { it.setAttribute("android:background", "@android:color/transparent") }
}

/** Fills the three covers of a shelf on My Books. */
private object ShelfPreviewFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/PreviewImageView;",
    name = "loadImage",
    returnType = "V",
)

/** The setup of the cover widget the lists, shelves and feed use. */
private object CoverWidgetInitFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/ProgressImageView;",
    name = "init",
    returnType = "V",
)

/** The setup of the book cover widget, which replaces the plain widget's setup. */
private object BookCoverWidgetInitFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/BookProgressView;",
    name = "init",
    returnType = "V",
)

/** Loads the large cover at the top of a book page, which is a plain ImageView. */
private object BookPageCoverFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/sections/BookHeaderSection;",
    name = "setupBookImage",
    returnType = "V",
)

/** Styles the link of an award on the book page. */
private object AwardLinkFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/sections/ChoiceAwardFormatter\$createClickableSpan\$1;",
    name = "updateDrawState",
)

/** Builds the reading progress dialog. */
private object ProgressDialogViewFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/AddUpdateDialog;",
    name = "onCreateView",
)

/**
 * Every edit is made in the app's own resources, then moved into folders for the `mnc999` configuration, which the app
 * sets on its own contexts only while the Material 3 Expressive switch is on, so the switch turns all of it on and off.
 */
private val expressiveResourcePatch = resourcePatch {
    execute {
        val variants = Variants({ decode(it) }, "mnc999")
        variants.snapshot(
            "res/layout*/*.xml", "res/drawable*/*.xml", "res/values/*.xml", "res/values*/styles.xml",
            "res/values*/dimens.xml", "res/values*/arrays.xml", "res/values-en*/strings.xml",
        )

        drawables.forEach { (name, xml) ->
            decode("res/drawable/$name.xml")
            writeResourceFile("drawable/$name.xml", """<?xml version="1.0" encoding="utf-8"?>$xml""")
        }

        // The search bar has a night copy with a white outline.
        decode("res/drawable-night/search_bar_bg.xml")
        writeResourceFile("drawable-night/search_bar_bg.xml", """<?xml version="1.0" encoding="utf-8"?>${drawables.getValue("search_bar_bg")}""")

        document("res/values/dimens.xml").use {
            setResourceValues(
                it,
                "dimen",
                mapOf(
                    "rounded_corner_radius" to "20dp",
                    "outline_button_radius" to "24dp",
                    "genre_rounded_corner_radius" to "20dp",
                    "card_view_radius" to "16dp",
                    // The short Material 3 Expressive navigation bar, which still fits the pill and the label.
                    "design_bottom_navigation_height" to "64dp",
                ),
            )
        }

        // The app's 14sp tab labels do not fit under the pill in the short bar.
        document("res/values/styles.xml").use {
            setStyleItem(it, "BottomNavigationView.Active", "android:textSize", "12sp")
            setStyleItem(it, "BottomNavigationView.InActive", "android:textSize", "12sp")
            // The strip of shadow beside each stacked cover is square, which the rounded covers show.
            setStyleItem(it, "dropshadow_book", "android:background", "@android:color/transparent")
        }

        decode("res/layout/*.xml")

        // The list and section dividers are bitmaps with a white line that glares on a dark page.
        val bitmapDivider = Regex("@drawable/bg_section_quiet_(top|bottom)_divider")
        val divided = get("res/layout").listFiles().orEmpty().filter { bitmapDivider.containsMatchIn(it.readText()) }
        if (divided.isEmpty()) throw PatchException("Goodreads: no section dividers found in the layouts.")
        divided.forEach { it.writeText(it.readText().replace(bitmapDivider, "@android:color/transparent")) }

        document("res/values/styles.xml").use {
            setStyleItem(it, "Gr.List", "android:divider", "@android:color/transparent")
            setStyleItem(it, "bottom_divider", "android:background", "@android:color/transparent")
            setStyleItem(it, "Widget.Material3.BottomNavigationView.ActiveIndicator", "android:color", "@color/colorBackgroundTagSelectorBase")
        }

        decode("res/layout/searchbar.xml")
        document("res/layout/searchbar.xml").use {
            setElementAttributes(it, "LinearLayout", mapOf("android:minHeight" to "48dp"))
        }

        // The Home banners are painted by code on a child, so their rounded corners come from clipping the root.
        decode("res/layout/cta_banner_item_view.xml")
        document("res/layout/cta_banner_item_view.xml").use {
            setElementAttributes(
                it,
                "androidx.constraintlayout.widget.ConstraintLayout",
                mapOf(
                    "android:background" to "@drawable/flat_card_background",
                    "android:clipToOutline" to "true",
                    "android:padding" to "0dp",
                ),
            )
        }

        // My Books: every shelf is a card, spaced apart instead of divided.
        decode("res/layout/legacy_shelves_item.xml")
        document("res/layout/legacy_shelves_item.xml").use {
            setElementAttributes(
                it,
                "androidx.constraintlayout.widget.ConstraintLayout",
                mapOf(
                    "android:background" to "@drawable/flat_card_background",
                    "android:clipToOutline" to "true",
                    "android:paddingLeft" to "12dp",
                    "android:paddingTop" to "12dp",
                    "android:paddingRight" to "12dp",
                    "android:paddingBottom" to "11dp",
                    "android:layout_marginStart" to "12dp",
                    "android:layout_marginEnd" to "12dp",
                    "android:layout_marginBottom" to "8dp",
                ),
            )
            setElementAttributes(it, "View", mapOf("android:background" to "@android:color/transparent"))
        }

        // The progress button above them: a tonal fill as wide as the cards, instead of a narrow outline.
        // The list ignores the button's own margins, so a padded frame lines it up with the cards.
        decode("res/layout/update_reading_progress.xml")
        writeResourceFile(
            "layout/update_reading_progress.xml",
            """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout $ANDROID android:layout_width="match_parent" android:layout_height="wrap_content"
    android:paddingStart="12dp" android:paddingTop="12dp" android:paddingEnd="12dp" android:paddingBottom="8dp">
    <Button android:id="@id/update_reading_progress_button" style="@style/update_reading_progress_button"
        android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_margin="0dp"
        android:minHeight="56dp" android:background="@drawable/shelf_chip_background"
        android:foreground="?android:selectableItemBackground" android:text="@string/update_reading_progress"
        android:contentDescription="@string/update_reading_progress_accessibility" />
</FrameLayout>""",
        )

        // The covers of an empty shelf are beige blocks in both themes, so they take surface colors.
        val placeholders = listOf("colorBackgroundSpoilerTooltipBase", "colorBackgroundDivider", "colorBackgroundSpoilerTooltipBase")
        decode("res/values/arrays.xml")
        document("res/values/arrays.xml").use { xml ->
            val arrays = xml.getElementsByTagName("array")
            val preview = (0 until arrays.length).map { arrays.item(it) as Element }
                .singleOrNull { it.getAttribute("name") == "preview_default" }
                ?: throw PatchException("Goodreads: no empty shelf covers in arrays.xml.")
            val items = preview.getElementsByTagName("item")
            if (items.length != placeholders.size) throw PatchException("Goodreads: expected ${placeholders.size} empty shelf covers.")
            placeholders.forEachIndexed { index, color -> items.item(index).textContent = "@color/$color" }
        }
        // Its plus sign is white, which would vanish on the light theme's surface.
        decode("res/layout/book_preview.xml")
        val preview = get("res/layout/book_preview.xml")
        val add = "android:id=\"@id/add_image\""
        if (add !in preview.readText()) throw PatchException("Goodreads: no add sign on the shelf preview.")
        preview.writeText(preview.readText().replace(add, "$add android:tint=\"@color/colorTextDefault\""))

        // The reading progress dialog's buttons, in sentence case.
        decode("res/layout/add_update_dialog.xml")
        document("res/layout/add_update_dialog.xml").use {
            setElementAttributes(it, "Button", mapOf("android:textAllCaps" to "false"))
        }

        // The See all links become text buttons, and the create button a tonal one instead of an outline.
        val link = tonal - "android:background" + mapOf(
            "android:gravity" to "center",
            "android:minHeight" to "40dp",
            "android:paddingStart" to "24dp",
            "android:paddingEnd" to "24dp",
            "android:paddingTop" to "8dp",
            "android:paddingBottom" to "8dp",
            "android:layout_marginTop" to "12dp",
        )
        listOf("header_link" to "header_text", "view_tags_section" to "see_all_tags").forEach { (layout, id) ->
            decode("res/layout/$layout.xml")
            document("res/layout/$layout.xml").use { it.byId(id).set(link) }
        }
        decode("res/layout/sentence_case_button_adapter.xml")
        document("res/layout/sentence_case_button_adapter.xml").use {
            it.byId("button").set(tonal + mapOf("android:paddingStart" to "24dp", "android:paddingEnd" to "24dp"))
        }

        // Reading activity: its rows move into one card, spaced instead of divided.
        decode("res/layout/reading_activity_section.xml")
        document("res/layout/reading_activity_section.xml").use { xml ->
            val rows = listOf("notes_and_highlights", "reading_challenge", "year_in_books", "edit_genres", "add_amazon_books")
                .map { xml.byId(it) }
            val card = xml.createElement("LinearLayout")
            card.set(
                mapOf(
                    "android:orientation" to "vertical",
                    "android:layout_width" to "match_parent",
                    "android:layout_height" to "wrap_content",
                    "android:layout_marginStart" to "12dp",
                    "android:layout_marginEnd" to "12dp",
                    "android:paddingTop" to "8dp",
                    "android:paddingBottom" to "8dp",
                    "android:background" to "@drawable/flat_card_background",
                    "android:clipToOutline" to "true",
                ),
            )
            xml.documentElement.insertBefore(card, rows.first())
            rows.forEach { row ->
                row.removeAttribute("android:layout_marginLeft")
                row.removeAttribute("android:layout_marginRight")
                row.set(
                    mapOf(
                        "android:layout_marginStart" to "0dp",
                        "android:layout_marginEnd" to "0dp",
                        "android:paddingStart" to "16dp",
                        "android:paddingEnd" to "16dp",
                    ),
                )
                card.appendChild(row)
            }
            xml.clearDividers()
        }

        // Discover: the news card rounded and filled, and its two buttons in sentence case without the outline.
        decode("res/layout/featured_content_section.xml")
        document("res/layout/featured_content_section.xml").use {
            it.byId("goodreads_blog_card").set(
                mapOf(
                    "app:cardCornerRadius" to "20dp",
                    "app:cardBackgroundColor" to CARD,
                    "app:cardElevation" to "0dp",
                    "android:elevation" to "0dp",
                ),
            )
            // The card's content paints its own background over the card's.
            val content = it.byId("goodreads_blog_card").getElementsByTagName("LinearLayout").item(0) as Element
            content.setAttribute("android:background", CARD)
            it.byId("goodreads_blog_link").set(mapOf("android:textAllCaps" to "false", "android:textSize" to "14sp"))
        }
        listOf("featured_lists_entrypoint_section", "book_list_entrypoint_section").forEach { layout ->
            decode("res/layout/$layout.xml")
            document("res/layout/$layout.xml").use { it.byId("see_all_lists").set(tonal) }
        }
        // The English label is written in capitals, in the default strings and in each English variant.
        decode("res/values*/strings.xml")
        get("res").listFiles().orEmpty()
            .filter { it.name.startsWith("values-en") && it.resolve("strings.xml").exists() }
            .forEach { directory ->
                val file = directory.resolve("strings.xml")
                file.writeText(file.readText().replace(">SHOW MORE LISTS<", ">Show more lists<"))
            }

        // Keep exploring: its row is a card like the ones elsewhere.
        decode("res/layout/keep_exploring_section.xml")
        document("res/layout/keep_exploring_section.xml").use {
            it.byId("giveaways").set(
                mapOf(
                    "android:background" to "@drawable/flat_card_background",
                    "android:foreground" to "?android:selectableItemBackground",
                    "android:clipToOutline" to "true",
                    "android:paddingEnd" to "12dp",
                    "android:layout_marginStart" to "12dp",
                    "android:layout_marginEnd" to "12dp",
                ),
            )
            setElementAttributes(it, "View", mapOf("android:layout_marginTop" to "0dp"))
            val divider = it.byId("giveaways").getElementsByTagName("View").item(0) as Element
            divider.setAttribute("android:background", "@android:color/transparent")
        }

        // Search: the genre tiles are bitmaps, so a card around each one rounds it.
        decode("res/layout/featured_genre_gridview.xml")
        document("res/layout/featured_genre_gridview.xml").use { xml ->
            listOf("adventure", "historical", "inspirational", "literature", "reference", "short_stories").forEach { name ->
                val tile = xml.byId(name)
                val card = xml.createElement("androidx.cardview.widget.CardView")
                val moved = (0 until tile.attributes.length).map { tile.attributes.item(it) }
                    .filter { it.nodeName.startsWith("app:layout_") || it.nodeName.startsWith("android:layout_") }
                    .map { it.nodeName to it.nodeValue }
                moved.forEach { (attribute, value) ->
                    card.setAttribute(attribute, value)
                    tile.removeAttribute(attribute)
                }
                tile.set(mapOf("android:layout_width" to "match_parent", "android:layout_height" to "match_parent"))
                card.set(mapOf("app:cardCornerRadius" to "16dp", "app:cardElevation" to "0dp"))
                tile.parentNode.replaceChild(card, tile)
                card.appendChild(tile)
            }
        }
        // The genre list below them: spaced cards instead of divided rows.
        decode("res/layout/explore_genre_item.xml")
        document("res/layout/explore_genre_item.xml").use {
            it.documentElement.set(
                mapOf(
                    "android:background" to "@drawable/flat_card_background",
                    "android:clipToOutline" to "true",
                    "android:paddingLeft" to "16dp",
                    "android:paddingTop" to "14dp",
                    "android:paddingRight" to "8dp",
                    "android:paddingBottom" to "14dp",
                    "android:layout_marginStart" to "12dp",
                    "android:layout_marginEnd" to "12dp",
                    "android:layout_marginBottom" to "4dp",
                ),
            )
            it.byId("bar").setAttribute("android:visibility", "gone")
        }

        // More: smaller icons, on filled squares instead of outlined circles.
        val circleFill = "@color/bottom_navigation_icon_bg_fill_color"
        fun icon(name: String, size: String, square: String?) {
            decode("res/drawable/$name.xml")
            document("res/drawable/$name.xml").use { xml ->
                xml.documentElement.set(mapOf("android:width" to size, "android:height" to size))
                if (square == null) return@use
                val nodes = xml.getElementsByTagName("path")
                val circle = (0 until nodes.length).map { nodes.item(it) as Element }
                    .singleOrNull { it.getAttribute("android:fillColor") == circleFill }
                    ?: throw PatchException("Goodreads: no circle behind the icon $name.")
                circle.set(mapOf("android:pathData" to square, "android:fillColor" to "@color/colorBackgroundDivider"))
                listOf("android:strokeColor", "android:strokeWidth").forEach { circle.removeAttribute(it) }
            }
        }
        moreIcons.forEach { icon(it, "64dp", tile(1, 0, 80)) }
        icon("ic_more_tab_reading_challenge_background", "62.4dp", tile(0, 0, 80))
        icon("ic_more_tab_reading_challenge_book", "38dp", null)

        document("res/values/dimens.xml").use {
            setResourceValues(it, "dimen", mapOf("profile_image_width" to "64dp", "profile_image_height" to "64dp"))
        }
        document("res/values/styles.xml").use {
            setStyleItem(it, "more_menu_item_style", "android:textStyle", "normal")
        }
        listOf("more_menu_my_profile", "more_menu_reading_challenge_container").forEach { layout ->
            document("res/layout/$layout.xml").use { xml ->
                val texts = xml.getElementsByTagName("TextView")
                val label = (0 until texts.length).map { texts.item(it) as Element }
                    .singleOrNull { it.getAttribute("android:textColor") == "@color/more_menu_item_label_color" }
                    ?: throw PatchException("Goodreads: no label in $layout.")
                label.setAttribute("android:textStyle", "normal")
            }
        }
        // The content paints a square over the sheet's rounded corners.
        document("res/layout/more_menu_sheet_dialog.xml").use {
            it.byId("more_menu_constraintLayout").removeAttribute("android:background")
        }

        // Book page: its parts are cards instead of stretches between dividing lines.
        val cardMargins = mapOf(
            "android:background" to "@drawable/flat_card_background",
            "android:layout_marginStart" to "12dp",
            "android:layout_marginEnd" to "12dp",
        )
        listOf("review_summary_ideal", "header_divider", "more_reviews_button", "view_genres_section").forEach { layout ->
            document("res/layout/$layout.xml").use { it.clearDividers() }
        }
        // The first review card starts clear of its section title.
        document("res/layout/header_divider.xml").use { it.documentElement.setAttribute("android:paddingBottom", "12dp") }
        document("res/layout/bookpage_header.xml").use { xml ->
            val views = xml.getElementsByTagName("View")
            val line = (0 until views.length).map { views.item(it) as Element }
                .singleOrNull { it.getAttribute("android:background") == "@color/divider_color" }
                ?: throw PatchException("Goodreads: no line under the book page header.")
            line.setAttribute("android:background", "@android:color/transparent")
            // The cover sits on the page, without the blurred backdrop, which keeps the space.
            xml.byId("bookpage_viewpager_background").setAttribute("android:alpha", "0")
            // The share sign is white, which would vanish on the light theme's page.
            xml.byId("share_button").setAttribute("android:tint", "@color/colorTextDefault")
            xml.byId("choice_award_container").set(
                mapOf("android:background" to "@drawable/flat_card_background", "android:padding" to "12dp"),
            )
        }
        document("res/layout/book_fragment_three_layout.xml").use { xml ->
            xml.clearDividers()
            // The actions under the status button are tonal buttons instead of captioned circles.
            listOf("preview_btn", "details_button", "store_btn", "share_book_button_row").forEach { id ->
                val button = xml.byId(id)
                button.removeAttribute("app:drawableTopCompat")
                button.set(
                    tonal + mapOf(
                        "android:minHeight" to "48dp",
                        "android:layout_marginStart" to "4dp",
                        "android:layout_marginEnd" to "4dp",
                    ),
                )
            }
            listOf("divider1", "divider2").forEach { xml.byId(it).setAttribute("android:background", "@android:color/transparent") }
            listOf("bookpage_description_container", "book_details_container").forEach { id ->
                xml.byId(id).set(
                    cardMargins + mapOf(
                        "android:layout_width" to "0dp",
                        "android:layout_marginTop" to "8dp",
                        "android:paddingBottom" to "8dp",
                        "app:layout_constraintStart_toStartOf" to "parent",
                        "app:layout_constraintEnd_toEndOf" to "parent",
                    ),
                )
            }
        }
        document("res/layout/ratings_histogram.xml").use {
            it.documentElement.set(cardMargins + mapOf("android:layout_marginTop" to "8dp", "android:paddingBottom" to "12dp"))
        }
        // A review is inflated without a parent, which drops its margins, so a padded frame spaces the cards.
        document("res/layout/list_item_review.xml").use { xml ->
            xml.clearDividers()
            val review = xml.documentElement
            val frame = xml.createElement("FrameLayout")
            (0 until review.attributes.length).map { review.attributes.item(it) }
                .filter { it.nodeName.startsWith("xmlns:") }
                .forEach { frame.setAttribute(it.nodeName, it.nodeValue) }
            frame.set(
                mapOf(
                    "android:layout_width" to "match_parent",
                    "android:layout_height" to "wrap_content",
                    "android:paddingStart" to "12dp",
                    "android:paddingEnd" to "12dp",
                    "android:paddingBottom" to "8dp",
                ),
            )
            review.set(mapOf("android:background" to "@drawable/flat_card_background", "android:clipToOutline" to "true"))
            xml.replaceChild(frame, review)
            frame.appendChild(review)
        }

        // The genre chips lose the night theme's outline.
        decode("res/drawable/genre_chip_background.xml")
        decode("res/drawable-night/genre_chip_background.xml")
        writeResourceFile("drawable-night/genre_chip_background.xml", get("res/drawable/genre_chip_background.xml").readText())

        // Ratings: every star and bar in the one amber of the histogram, with round bar ends.
        val amber = "@color/gr_chrome"
        listOf("small", "medium").forEach { size ->
            decode("res/drawable/ratingbar_average_$size.xml")
            val stars = get("res/drawable/ratingbar_average_$size.xml")
            val filled = "android:drawable=\"@drawable/ic_star_${size}_filled_red\""
            val text = stars.readText()
            if (filled !in text) throw PatchException("Goodreads: no filled star in ratingbar_average_$size.")
            stars.writeText(
                text.replace(
                    "$filled />",
                    "><bitmap android:src=\"@drawable/ic_star_${size}_filled_red\" android:tint=\"$amber\" /></item>",
                ),
            )
        }
        listOf("filled_vector", "half_filled", "quarter_filled", "three_quarter_filled").forEach { star ->
            listOf("drawable", "drawable-night").forEach { directory ->
                decode("res/$directory/ic_star_small_$star.xml")
                val file = get("res/$directory/ic_star_small_$star.xml")
                file.writeText(file.readText().replace("#ff2600", amber).replace("@color/colorBackgroundRatingStarBase", amber))
            }
        }
        decode("res/drawable/histogram_progress_rating_horizontal.xml")
        val bar = get("res/drawable/histogram_progress_rating_horizontal.xml")
        bar.writeText(bar.readText().replace(Regex("android:radius=\"[^\"]+\""), "android:radius=\"8dp\""))

        // Profile: tonal buttons instead of links and outlines, and its updates are cards like Home's.
        val pill = tonal + mapOf("android:paddingStart" to "20dp", "android:paddingEnd" to "20dp")
        document("res/layout/profile_info_section.xml").use { xml ->
            xml.clearDividers()
            listOf("settings_button", "edit_profile_button").forEach {
                val button = xml.byId(it)
                // A padding on all sides, from the layout or its style, would win over the sides set here.
                button.removeAttribute("android:padding")
                button.setAttribute("style", "@style/common_button")
                button.set(pill + mapOf("android:drawablePadding" to "8dp"))
            }
        }
        document("res/layout/year_in_books.xml").use { xml ->
            xml.clearDividers()
            xml.byId("year_in_books").set(
                cardMargins + mapOf(
                    "android:foreground" to "?android:selectableItemBackground",
                    "android:clipToOutline" to "true",
                    "android:minHeight" to "64dp",
                ),
            )
        }
        document("res/layout/urc_friend_challenge.xml").use { xml ->
            xml.clearDividers()
            xml.byId("urc_friend_challenge").set(
                cardMargins + mapOf(
                    "android:layout_marginTop" to "8dp",
                    "android:foreground" to "?android:selectableItemBackground",
                    "android:clipToOutline" to "true",
                    "android:minHeight" to "64dp",
                ),
            )
        }
        document("res/layout/profile_books.xml").use { it.byId("profile_books_heading_amazon").set(pill) }
        document("res/layout/widget_feed_button_header.xml").use {
            it.byId("feed_button").set(pill)
            // The button stands clear of the first update card.
            it.documentElement.setAttribute("android:paddingBottom", "12dp")
        }
        // No groups: the message in a card, without the dashed placeholder picture.
        document("res/layout/empty_groups_section.xml").use { xml ->
            val picture = xml.getElementsByTagName("ImageView").item(0) as? Element
                ?: throw PatchException("Goodreads: no picture in the empty groups section.")
            picture.setAttribute("android:visibility", "gone")
            xml.byId("empty_group_message").set(
                mapOf(
                    "android:background" to "@drawable/flat_card_background",
                    "android:layout_width" to "match_parent",
                    "android:layout_marginTop" to "12dp",
                    "android:gravity" to "center",
                    "android:paddingTop" to "20dp",
                    "android:paddingBottom" to "20dp",
                ),
            )
        }
        document("res/layout/generic_update_transparent.xml").use { xml ->
            xml.clearDividers()
            // The card's background pads the root by the gap between cards, so the room under Like
            // and Comment goes on the content, as on Home's cards.
            xml.documentElement.removeAttribute("android:paddingBottom")
            val content = xml.getElementsByTagName("include").let { includes ->
                (0 until includes.length).map { includes.item(it) as Element }
                    .singleOrNull { it.getAttribute("layout") == "@layout/generic_update_content" }
                    ?: throw PatchException("Goodreads: no content in the profile's updates.")
            }.parentNode as Element
            content.setAttribute("android:paddingBottom", "@dimen/spacing_small")
            xml.documentElement.setAttribute("android:background", "@drawable/update_card_background")
        }

        decode("res/layout/main_activity.xml")
        document("res/layout/main_activity.xml").use {
            setElementAttributes(
                it,
                "com.google.android.material.bottomnavigation.BottomNavigationView",
                mapOf(
                    "app:itemActiveIndicatorStyle" to "@style/Widget.Material3.BottomNavigationView.ActiveIndicator",
                    "app:itemBackground" to "@null",
                    "app:itemPaddingTop" to "6dp",
                    "app:itemPaddingBottom" to "6dp",
                ),
            )
        }

        // The default strings are English, which would hide the translations while the switch is on, so only the
        // English variants carry the sentence case label.
        val moved = variants.move(
            skip = setOf("values/strings.xml"),
            also = setOf("profile_info_section.xml"),
            both = "mcc999-mnc999",
        )
        if (moved < 30) throw PatchException("Goodreads: only $moved resource files changed for Material 3 Expressive.")
    }
}

@Suppress("unused")
val expressiveDesignPatch = patch(
    name = "Material 3 Expressive",
    description = "Rounds cards, covers, buttons and sheets, fills the search bar, marks the open tab with a pill and turns shelves, reading activity, genres, the book page and profiles into cards and the More menu into filled tiles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Theme")
    dependsOn(expressiveResourcePatch, themeSwitchesPatch, featuresPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(EXPRESSIVE)

        listOf(CoverWidgetInitFingerprint, BookCoverWidgetInitFingerprint).forEach { fingerprint ->
            val init = fingerprint.method
            // The image view is rounded as the widget stores it, since the parameter registers are reused by then.
            val store = init.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }
            if (store < 0) throw PatchException("Goodreads: a cover widget no longer stores its image view.")
            val image = (init.implementation!!.instructions.elementAt(store) as OneRegisterInstruction).registerA
            init.addInstructions(
                store + 1,
                "invoke-static/range { v$image .. v$image }, Lapp/fakh/extension/goodreads/Covers;->round(Landroid/view/View;)V",
            )
        }
        val dialog = ProgressDialogViewFingerprint.method
        // The view is rounded as soon as it is inflated.
        val code = dialog.implementation!!.instructions.toList()
        val inflated = code.indexOfFirst { it.opcode == Opcode.MOVE_RESULT_OBJECT }
        if (inflated < 0) throw PatchException("Goodreads: the progress dialog no longer inflates its view.")
        val content = (code[inflated] as OneRegisterInstruction).registerA
        dialog.addInstructions(
            inflated + 1,
            "invoke-static/range { v$content .. v$content }, Lapp/fakh/extension/goodreads/Dialogs;->round(Landroid/view/View;)V",
        )
        ShelfPreviewFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/fakh/extension/goodreads/Covers;->round(Landroid/view/View;)V",
        )
        BookPageCoverFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, Lapp/fakh/extension/goodreads/Covers;->round(Landroid/view/View;)V",
        )
        // The award link loses its underline. The span is done with itself by then, so its register is free.
        val link = AwardLinkFingerprint.method
        link.addInstructions(
            link.implementation!!.instructions.count() - 1,
            "invoke-static { p1 }, Lapp/fakh/extension/goodreads/Covers;->plainLink(Landroid/text/TextPaint;)V",
        )
    }
}
