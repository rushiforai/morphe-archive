package app.voidhack.patches.applemusic.nowplaying

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.appearance.MusicContentViewCreated
import app.voidhack.patches.applemusic.lyrics.LYRICS_FRAGMENT
import app.voidhack.patches.applemusic.lyrics.enableLyricsFeature
import app.voidhack.patches.applemusic.lyrics.lyricsSettingsPatch
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension
import app.voidhack.patches.applemusic.shared.appleMusicTabletExtension
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val DIVIDER = "@id/artwork_guideline_end"
private const val SING_ANCHOR = "@id/voidhack_sing_anchor"
private const val LYRICS_FOOTER = "voidhack_split_lyrics_footer"
private const val TABLET_CONTROLS = "app.voidhack.extension.applemusic.tablet.SplitControls"
private const val SPLIT_LAYOUT = "layout-sw600dp-w720dp-land"
private const val SPLIT_DIMEN = "@dimen/voidhack_split_"
private const val ACTION_SIZE = "${SPLIT_DIMEN}action_button_size"
private const val EDGE_PADDING = "${SPLIT_DIMEN}edge_action_padding"
private const val ROW_MARGIN = "${SPLIT_DIMEN}controls_bottom_margin"
private const val NATIVE_LYRIC_TEXT = "com.apple.android.music.common.views.CustomTextView"
private const val TABLET_LYRIC_TEXT = "app.voidhack.extension.applemusic.tablet.TabletLyricTextView"
private const val PHONE_LAYOUT = "layout-land"
internal const val WINDOW_LAYOUT = "Lapp/voidhack/extension/applemusic/tablet/WindowLayout;"
private const val PHONE_LYRICS_CONTROLS = "@layout/voidhack_compact_lyrics_controls"
private const val TABLET_SONG_CONTROLS = "@layout/voidhack_tablet_song_controls"
private const val ADAPTIVE_COLLECTION_HEADER =
    "app.voidhack.extension.applemusic.tablet.AdaptiveCollectionHeader"

private fun Element.android(name: String, value: String) = setAttribute("android:$name", value)
private fun Element.constraint(name: String, value: String) = setAttribute("app:layout_constraint$name", value)
private fun Element.children() = (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
private fun Element.id() = getAttribute("android:id").substringAfter('/')
private fun Element.width(value: String) = android("layout_width", value)
private fun Element.height(value: String) = android("layout_height", value)

private fun Element.divider() {
    val guide = ownerDocument.createElement("androidx.constraintlayout.widget.Guideline")
    guide.android("id", DIVIDER)
    guide.android("orientation", "vertical")
    guide.width("wrap_content")
    guide.height("wrap_content")
    guide.constraint("Guide_percent", "0.5")
    appendChild(guide)
}

private fun Element.rightColumn() {
    width("0dp")
    removeAttribute("app:layout_constraintStart_toStartOf")
    constraint("Start_toEndOf", DIVIDER)
    constraint("End_toEndOf", "parent")
}

private fun Element.addTranslationsButton(
    startTo: String,
    endAttr: String,
    endTo: String,
    bottomTo: String,
    marginBottom: String,
    bias: String,
    size: String = "48dp",
    padding: String = "6dp",
    scaleType: String = "centerInside",
) {
    val btn = ownerDocument.createElement("ImageView")
    btn.android("id", "@+id/voidhack_translations_button")
    btn.width(size)
    btn.height(size)
    btn.android("padding", padding)
    btn.android("scaleType", scaleType)
    btn.android("src", "@drawable/selector_nowplaying_translations")
    btn.android("tint", "@color/player_page_launcher_button_selector_light")
    btn.android("tintMode", "src_in")
    btn.android("enabled", "false")
    btn.android("layout_marginBottom", marginBottom)
    btn.constraint("Start_toStartOf", startTo)
    btn.constraint(endAttr, endTo)
    btn.constraint("Bottom_toBottomOf", bottomTo)
    btn.constraint("Horizontal_bias", bias)
    appendChild(btn)
}

// Resolve the mirrored bias against the resting button, even when the slider expands.
private fun Element.addSingAnchor(
    startTo: String,
    endAttr: String,
    endTo: String,
    bottomTo: String,
    marginBottom: String,
    bias: String,
    size: String,
) {
    val anchor = ownerDocument.createElement("Space")
    anchor.android("id", "@+id/voidhack_sing_anchor")
    anchor.android("importantForAccessibility", "no")
    anchor.width(size)
    anchor.height(size)
    anchor.android("layout_marginBottom", marginBottom)
    anchor.constraint("Start_toStartOf", startTo)
    anchor.constraint(endAttr, endTo)
    anchor.constraint("Bottom_toBottomOf", bottomTo)
    anchor.constraint("Horizontal_bias", bias)
    appendChild(anchor)
}

private fun Element.addSingSlot(
    controlsId: String,
    marginBottom: String,
    bias: String,
    size: String = "48dp",
    padding: String = "6dp",
) {
    addSingAnchor(controlsId, "End_toEndOf", controlsId, controlsId, marginBottom, bias, size)
    val slot = ownerDocument.createElement("FrameLayout")
    slot.android("id", "@+id/voidhack_sing_slot")
    slot.width(size)
    slot.height(size)
    slot.android("padding", padding)
    slot.constraint("End_toEndOf", SING_ANCHOR)
    slot.constraint("Bottom_toBottomOf", SING_ANCHOR)
    appendChild(slot)
}

private fun Element.trackHeader(compact: Boolean) {
    val (cover, details) = children().partition { it.id().endsWith("_thumbnail_container") }
    val card = cover.single()
    android("orientation", "vertical")
    val gutter = if (compact) "16dp" else "52dp"
    android("paddingStart", gutter)
    android("paddingEnd", gutter)
    val artwork = ownerDocument.createElement("app.voidhack.extension.applemusic.tablet.SplitArtwork")
    artwork.width("match_parent")
    artwork.height("0dp")
    artwork.android("layout_weight", "1")
    appendChild(artwork)
    artwork.appendChild(card)
    card.width("wrap_content")
    card.height("wrap_content")
    card.android("layout_gravity", "center")
    val row = ownerDocument.createElement("LinearLayout")
    row.width("match_parent")
    row.height("wrap_content")
    row.android("gravity", "center_vertical")
    row.android("paddingTop", if (compact) "2dp" else "16dp")
    appendChild(row)
    details.forEach { row.appendChild(it) }
}

private fun Element.splitSheet(lyrics: Boolean, compact: Boolean) {
    val actionSize = if (compact) "48dp" else ACTION_SIZE
    val actionPadding = if (compact) "6dp" else EDGE_PADDING
    val actionMargin = if (compact) "4dp" else ROW_MARGIN
    val translationScale = if (compact) "centerInside" else "fitCenter"
    val header = children().single { it.id() == "current_player_item" }
    val rootMarginTop = getAttribute("android:layout_marginTop")
    if (!compact && rootMarginTop.isNotEmpty()) {
        header.android("layout_marginTop", rootMarginTop)
    }
    removeAttribute("android:layout_marginTop")
    if (lyrics) {
        val footer = ownerDocument.createElement("FrameLayout")
        footer.android("id", "@+id/$LYRICS_FOOTER")
        footer.rightColumn()
        footer.height("wrap_content")
        footer.constraint("Bottom_toBottomOf", "parent")
        footer.android("layout_marginBottom", if (compact) "4dp" else "12dp")
        footer.android("elevation", "4dp")
        appendChild(footer)
    }
    for (view in children()) {
        when (view.id()) {
            "current_player_item" -> {
                view.width("0dp")
                view.constraint("Start_toStartOf", "parent")
                view.constraint("End_toStartOf", DIVIDER)
                view.height("0dp")
                view.constraint("Bottom_toTopOf", "@id/controls")
                view.android("layout_marginBottom", "0dp")
                if (compact) {
                    view.android("layout_marginTop", "2dp")
                }
                if (view.tagName != "include") view.trackHeader(compact)
            }
            "controls" -> {
                ownerDocument.renameNode(view, null, TABLET_CONTROLS)
                val controlsLayout = if (compact) PHONE_LYRICS_CONTROLS else "@layout/voidhack_split_media_controls"
                view.children().single().setAttribute("layout", controlsLayout)
                view.width("0dp")
                view.constraint("Start_toStartOf", "parent")
                view.constraint("End_toStartOf", DIVIDER)
                if (compact) {
                    view.height("wrap_content")
                    view.removeAttribute("app:layout_constraintHeight_default")
                    view.removeAttribute("app:layout_constraintHeight_percent")
                    view.children().single().apply {
                        width("match_parent")
                        height("wrap_content")
                    }
                }
            }
            "player_action_buttons" -> {
                view.rightColumn()
                view.removeAttribute("app:layout_constraintTop_toBottomOf")
                view.removeAttribute("app:layout_constraintBottom_toTopOf")
                view.constraint("Top_toTopOf", "parent")
                if (!compact) view.android("layout_marginTop", "12dp")
            }
            "sticky_header_clip_container" -> {
                view.rightColumn()
                view.removeAttribute("app:layout_constraintBottom_toTopOf")
            }
            "recycler_view_gradients", "loading_progress", "no_lyrics_available_message" -> {
                view.rightColumn()
                if (view.getAttribute("app:layout_constraintTop_toBottomOf") == "@id/current_player_item") {
                    view.removeAttribute("app:layout_constraintTop_toBottomOf")
                    view.constraint("Top_toTopOf", "parent")
                }
                if (lyrics) {
                    view.removeAttribute("app:layout_constraintBottom_toTopOf")
                    view.constraint("Bottom_toBottomOf", "parent")
                    if (view.id() == "recycler_view_gradients") {
                        view.setAttribute("app:gradient_edge", "0")
                        val list = view.children().single { it.id() == "lyrics_main_content" }
                        check(list.tagName == "androidx.recyclerview.widget.RecyclerView")
                        ownerDocument.renameNode(list, null, "app.voidhack.extension.applemusic.tablet.SplitLyricsRecyclerView")
                        list.android("requiresFadingEdge", "vertical")
                        list.android("fadingEdgeLength", if (compact) "12dp" else "48dp")
                        if (!compact) {
                            list.android("paddingStart", "16dp")
                            list.android("paddingEnd", "16dp")
                            list.android("scrollbarStyle", "outsideOverlay")
                        }
                    }
                } else {
                    view.removeAttribute("app:layout_constraintBottom_toTopOf")
                    view.constraint("Bottom_toBottomOf", "parent")
                    if (view.id() == "recycler_view_gradients") {
                        view.setAttribute("app:gradient_edge", "0")
                        view.children().firstOrNull { it.id().endsWith("_main_content") }?.apply {
                            android("requiresFadingEdge", "vertical")
                            android("fadingEdgeLength", if (compact) "12dp" else "24dp")
                        }
                    }
                }
            }
            "controls_tap_target" -> view.android("visibility", "gone")
            "translations_button", "vocal_ctrl", "va_bubble_tip", "translations_bubble_tip" -> {
                view.removeAttribute("app:layout_constraintEnd_toEndOf")
                view.constraint("End_toStartOf", DIVIDER)
                if (view.id() == "translations_button" || view.id() == "vocal_ctrl") {
                    view.removeAttribute("app:layout_constraintTop_toTopOf")
                    view.removeAttribute("app:layout_constraintBottom_toTopOf")
                    view.constraint("Bottom_toBottomOf", "@id/controls")
                    view.android("layout_marginBottom", actionMargin)
                    val bias = when {
                        compact && view.id() == "vocal_ctrl" -> "0.96"
                        compact -> "0.04"
                        view.id() == "vocal_ctrl" -> "0.94"
                        else -> "0.06"
                    }
                    view.constraint("Horizontal_bias", bias)
                    if (view.id() == "translations_button") {
                        view.width(actionSize)
                        view.height(actionSize)
                        view.android("scaleType", translationScale)
                        view.android("visibility", "visible")
                        view.android("enabled", "false")
                    } else {
                        view.android("minHeight", actionSize)
                        view.android("minWidth", actionSize)
                    }
                    for (edge in listOf("Start", "End", "Top", "Bottom")) view.android("padding$edge", actionPadding)
                }
            }
        }
    }
    if (!lyrics) {
        addTranslationsButton(
            startTo = "parent",
            endAttr = "End_toStartOf",
            endTo = DIVIDER,
            bottomTo = "@id/controls",
            marginBottom = actionMargin,
            bias = if (compact) "0.04" else "0.06",
            size = actionSize,
            padding = actionPadding,
            scaleType = translationScale,
        )
    }
    addSingAnchor(
        startTo = "parent",
        endAttr = "End_toStartOf",
        endTo = DIVIDER,
        bottomTo = "@id/controls",
        marginBottom = actionMargin,
        bias = if (compact) "0.96" else "0.94",
        size = actionSize,
    )
    divider()
}

private fun Element.phonePlayer() {
    removeAttribute("android:layout_marginTop")
    for (view in children()) {
        when (view.id()) {
            "artwork_guideline_start" -> view.constraint("Guide_begin", "4dp")
            "artwork_guideline_end", "metadata_guideline_start" -> {
                view.removeAttribute("app:layout_constraintGuide_begin")
                view.removeAttribute("app:layout_constraintGuide_end")
                view.constraint("Guide_percent", "0.5")
            }
            "artwork_container" -> {
                view.constraint("Bottom_toBottomOf", "parent")
                for (edge in listOf("Top", "Bottom", "End")) view.android("layout_margin$edge", "4dp")
            }
            "title", "subtitle" -> {
                view.android("layout_marginStart", "20dp")
                if (view.id() == "subtitle") view.android("layout_marginBottom", "8dp")
            }
            "metadata_barrier_top" -> {
                view.setAttribute("app:barrierMargin", "0dp")
                view.setAttribute("app:constraint_referenced_ids", "title,collaborator_pill")
                view.setAttribute("app:barrierAllowsGoneWidgets", "false")
            }
            "player_controls" -> {
                view.rightColumn()
                view.height("wrap_content")
                view.android("layout_marginStart", "16dp")
                view.android("layout_marginEnd", "16dp")
                view.removeAttribute("app:layout_constraintHeight_default")
                view.removeAttribute("app:layout_constraintHeight_percent")
                view.constraint("Top_toBottomOf", "@id/subtitle")
                view.setAttribute("layout", PHONE_LYRICS_CONTROLS)
            }
            "collaborator_pill" -> view.constraint("Vertical_bias", "1.0")
        }
    }
    val preview = ownerDocument.createElement("FrameLayout")
    preview.android("id", "@+id/voidhack_landscape_lyrics")
    preview.android("tag", "voidhack_landscape_lyrics")
    preview.rightColumn()
    preview.height("0dp")
    preview.constraint("Top_toTopOf", "parent")
    preview.constraint("Bottom_toTopOf", "@id/metadata_barrier_top")
    preview.android("layout_marginStart", "0dp")
    preview.android("layout_marginEnd", "4dp")
    preview.android("layout_marginBottom", "10dp")
    preview.android("clipChildren", "true")
    preview.android("clipToPadding", "true")
    appendChild(preview)
    addTranslationsButton(
        startTo = "@id/player_controls",
        endAttr = "End_toEndOf",
        endTo = "@id/player_controls",
        bottomTo = "@id/player_controls",
        marginBottom = "4dp",
        bias = "0.04",
    )
    addSingSlot("@id/player_controls", "4dp", "0.96")
}

private fun Element.tabletSongPlayer() {
    for (view in children()) {
        if (view.id() == "player_controls") {
            view.setAttribute("layout", TABLET_SONG_CONTROLS)
        }
    }
    addTranslationsButton(
        startTo = "@id/player_controls",
        endAttr = "End_toEndOf",
        endTo = "@id/player_controls",
        bottomTo = "@id/player_controls",
        marginBottom = "@dimen/action_button_space_margin_bottom",
        bias = "0.0",
        size = "44dp",
        padding = "5dp",
    )
    addSingSlot(
        controlsId = "@id/player_controls",
        marginBottom = "@dimen/action_button_space_margin_bottom",
        bias = "1.0",
        size = "44dp",
        padding = "5dp",
    )
}

private fun Element.tabletSongControls() {
    for (view in children()) {
        when (view.id()) {
            "player_lyrics", "player_queue" -> {
                view.width("44dp")
                view.height("44dp")
                view.android("padding", "6dp")
                view.removeAttribute("app:layout_constraintEnd_toStartOf")
                view.removeAttribute("app:layout_constraintStart_toEndOf")
                view.removeAttribute("android:layout_marginStart")
                view.removeAttribute("android:layout_marginEnd")
                view.constraint("Start_toStartOf", "parent")
                view.constraint("End_toEndOf", "parent")
                view.constraint("Horizontal_bias", if (view.id() == "player_lyrics") "0.25" else "0.75")
            }
        }
    }
}

private fun Element.phoneControls(lyricTools: Boolean) {
    height("wrap_content")
    android("paddingBottom", "4dp")
    val timeline = ownerDocument.createElement("androidx.constraintlayout.widget.Barrier")
    timeline.android("id", "@+id/voidhack_timeline_bottom")
    timeline.width("wrap_content")
    timeline.height("wrap_content")
    timeline.setAttribute("app:barrierDirection", "bottom")
    timeline.setAttribute("app:constraint_referenced_ids", "seek_bar_controls,live_radio_container")
    appendChild(timeline)
    for (view in children()) {
        when (view.id()) {
            "play_pause", "previous_rewind", "next_fast_forward",
            "player_lyrics", "media_route_button", "player_queue" -> {
                view.width("48dp")
                view.height("48dp")
                view.android("padding", "9dp")
                when (view.id()) {
                    "player_lyrics", "previous_rewind" -> view.android("layout_marginEnd", "12dp")
                    "player_queue", "next_fast_forward" -> view.android("layout_marginStart", "12dp")
                }
                when (view.id()) {
                    "previous_rewind", "play_pause", "next_fast_forward" -> {
                        view.removeAttribute("app:layout_constraintBottom_toTopOf")
                        view.constraint("Top_toBottomOf", "@id/voidhack_timeline_bottom")
                    }
                    "player_lyrics", "player_queue" -> {
                        view.removeAttribute("app:layout_constraintBottom_toBottomOf")
                        view.removeAttribute("android:layout_marginBottom")
                        view.constraint("Top_toBottomOf", "@id/play_pause")
                        if (lyricTools) {
                            view.removeAttribute("app:layout_constraintEnd_toStartOf")
                            view.removeAttribute("app:layout_constraintStart_toEndOf")
                            view.removeAttribute("android:layout_marginStart")
                            view.removeAttribute("android:layout_marginEnd")
                            view.constraint("Start_toStartOf", "parent")
                            view.constraint("End_toEndOf", "parent")
                            view.constraint("Horizontal_bias", if (view.id() == "player_lyrics") "0.27" else "0.73")
                            view.width("0dp")
                            view.constraint("Width_percent", "0.2")
                            view.constraint("Width_max", "48dp")
                        }
                    }
                }
            }
        }
    }
}

private fun Element.splitControls() {
    for (view in children()) {
        when (view.id()) {
            "play_pause", "previous_rewind", "next_fast_forward" -> {
                val play = view.id() == "play_pause"
                view.width(if (play) "${SPLIT_DIMEN}play_button_size" else "${SPLIT_DIMEN}skip_button_width")
                view.height(if (play) "${SPLIT_DIMEN}play_button_size" else "${SPLIT_DIMEN}skip_button_height")
                view.android("padding", "${SPLIT_DIMEN}transport_padding")
                view.android("scaleType", "fitCenter")
                view.constraint("Vertical_bias", "0.33")
                // Stock skip constraints use physical left/right edges in both layout directions.
                if (!play) {
                    view.removeAttribute("android:layout_marginEnd")
                    view.removeAttribute("android:layout_marginStart")
                    val side = if (view.id() == "previous_rewind") "Right" else "Left"
                    view.android("layout_margin$side", "${SPLIT_DIMEN}transport_spacing")
                }
            }
            "media_route_button" -> {
                // MediaRouteButton draws at intrinsic size. Scale both axes equally about its center.
                view.width(ACTION_SIZE)
                view.height(ACTION_SIZE)
                view.android("scaleX", "1.06")
                view.android("scaleY", "1.06")
                view.android("padding", "${SPLIT_DIMEN}action_button_padding")
            }
            "player_lyrics", "player_queue" -> {
                view.width(ACTION_SIZE)
                view.height(ACTION_SIZE)
                view.android("padding", "${SPLIT_DIMEN}action_button_padding")
                view.android("scaleType", "fitCenter")
                view.android("layout_marginBottom", ROW_MARGIN)
                view.removeAttribute("app:layout_constraintEnd_toStartOf")
                view.removeAttribute("app:layout_constraintStart_toEndOf")
                view.removeAttribute("android:layout_marginStart")
                view.removeAttribute("android:layout_marginEnd")
                view.constraint("Start_toStartOf", "parent")
                view.constraint("End_toEndOf", "parent")
                view.constraint("Horizontal_bias", if (view.id() == "player_lyrics") "0.27" else "0.73")
            }
        }
    }
}

private fun Element.resizableLyricText() {
    check(tagName == NATIVE_LYRIC_TEXT) { "Unexpected lyric text view: $tagName" }
    ownerDocument.renameNode(this, null, TABLET_LYRIC_TEXT)
}

// Transform the Compose row, its blur and the optional Liquid Glass touch overlay together.
// The page behind them must keep filling the window, even during a resize.
private fun Element.groupTopNavigation() {
    val blur = children().single { it.id() == "top_nav_blur" }
    val tabs = children().single { it.id() == "top_nav_tabs" }
    val row = ownerDocument.createElement("androidx.constraintlayout.widget.ConstraintLayout")
    // Measure all tabs before fitting the row between the separate floating actions.
    row.width("0dp")
    row.height("wrap_content")
    row.constraint("Width_min", "600dp")
    row.constraint("Start_toStartOf", "parent")
    row.constraint("End_toEndOf", "parent")
    row.constraint("Top_toTopOf", "parent")
    row.android("clipChildren", "false")
    insertBefore(row, tabs)
    row.appendChild(blur)
    row.appendChild(tabs)
}

private fun org.w3c.dom.Document.adaptiveCollectionHeader() {
    renameNode(documentElement, null, ADAPTIVE_COLLECTION_HEADER)
    documentElement.android("clipChildren", "false")
    documentElement.android("clipToPadding", "false")
}

// Keep Apple's complete 830dp binding. The five transport buttons share 40% of the
// available width, with another 8% each for More, Lyrics and Up Next.
private fun Element.compactMiniPlayer() {
    val content = children().single { it.id() == "mini_player_content" }
    content.android("paddingStart", "8dp")
    content.android("paddingEnd", "8dp")
    val views = content.children().associateBy { it.id() }
    views.getValue("buttons_container").apply {
        width("0dp")
        constraint("Width_percent", "0.4")
        android("layout_marginEnd", "4dp")
        children().forEach { it.width("0dp") }
    }
    views.getValue("miniplayer_text_container").android("layout_marginStart", "4dp")
    views.getValue("lyrics_button").removeAttribute("android:layout_marginHorizontal")
    for (id in listOf("overflow_button", "lyrics_button", "queue_button")) {
        views.getValue(id).apply {
            width("0dp")
            constraint("Width_percent", "0.08")
        }
    }
}

private val tabletNowPlayingResources = resourcePatch {
    execute {
        fun variant(source: String, destination: String, transform: Element.() -> Unit) {
            val path = "res/$destination.xml"
            val file = get(path, false)
            file.parentFile.mkdirs()
            get("res/layout/$source.xml").copyTo(file)
            document(path).use { it.documentElement.transform() }
        }
        for (sheet in listOf("fragment_player_lyrics_sheet", "fragment_player_queue_sheet", "new_fragment_player_queue_view")) {
            variant(sheet, "$SPLIT_LAYOUT/$sheet") { splitSheet(lyrics = sheet == "fragment_player_lyrics_sheet", compact = false) }
            variant(sheet, "$PHONE_LAYOUT/$sheet") { splitSheet(lyrics = sheet == "fragment_player_lyrics_sheet", compact = true) }
        }
        variant("layout_currently_playing_header", "$SPLIT_LAYOUT/layout_currently_playing_header") { trackHeader(false) }
        variant("layout_currently_playing_header", "$PHONE_LAYOUT/layout_currently_playing_header") { trackHeader(true) }
        variant("constraint_player_media_controls", "layout/voidhack_split_media_controls", Element::splitControls)
        variant("constraint_player_media_controls", "layout/voidhack_compact_lyrics_controls") { phoneControls(true) }
        variant("constraint_player_media_controls", "layout/voidhack_tablet_song_controls", Element::tabletSongControls)
        variant("music_player", "$PHONE_LAYOUT/music_player", Element::phonePlayer)
        // The tablet album header is selected by width. A narrow landscape window can lose
        // the w600dp variant, so provide that same header in layout-land and fit it to the
        // available window. Keep the full-bleed uber header on Apple's own layout path.
        // Apple renamed this binding between 7.0.x and 7.1.x. Resolve the actual
        // w600dp resource instead of assuming the 7.1 filename.
        val headerNames = setOf("epoxy_layout_collection_page_header.xml", "ep_collection_page_header.xml")
        val tabletHeaderPath = decode("res/layout-w600dp*/*collection_page_header.xml")
            .singleOrNull { it.substringAfterLast('/') in headerNames }
            ?: error("Expected one w600dp collection header for Apple Music")
        val collectionHeader = tabletHeaderPath.substringAfterLast('/')
        val tabletHeader = get(tabletHeaderPath, false)
        document(tabletHeaderPath).use { it.adaptiveCollectionHeader() }
        val landscapeHeaderPath = "res/layout-land/$collectionHeader"
        val landscapeHeader = get(landscapeHeaderPath, false)
        landscapeHeader.parentFile.mkdirs()
        tabletHeader.copyTo(landscapeHeader, overwrite = true)
        document(landscapeHeaderPath).use { it.adaptiveCollectionHeader() }

        // layout-land now hosts the tablet collection header even below 600dp. Preserve the
        // tablet cover and header spacing after the w600dp resource qualifier stops matching.
        val landscapeDimens = get("res/values-land/dimens.xml", false)
        landscapeDimens.parentFile.mkdirs()
        if (!landscapeDimens.isFile) landscapeDimens.writeText("<resources/>")
        document("res/values-land/dimens.xml").use { dimens ->
            for ((name, value) in mapOf(
                "header_bottom_margin" to "48dp",
                "header_non_uber_cover_art_margin_top" to "14dp",
                "header_non_uber_cover_art_size" to "300dp",
            )) {
                dimens.documentElement.children()
                    .filter { it.getAttribute("name") == name }
                    .forEach { dimens.documentElement.removeChild(it) }
                val dimen = dimens.createElement("dimen")
                dimen.setAttribute("name", name)
                dimen.textContent = value
                dimens.documentElement.appendChild(dimen)
            }
        }
        variant("fragment_player_main", "layout-land/fragment_player_main") {
            val host = children().single { it.id() == "player_root" }.children().single { it.id() == "player_fragments_host" }
            host.children().firstOrNull { it.id() == "nav_bar_divider" }?.android("background", "@android:color/transparent")
            ownerDocument.renameNode(host, null, "app.voidhack.extension.applemusic.tablet.LandscapePlayerHost")
        }
        // Place On-device vocal separation's Sing button in the controls row alongside playback buttons.
        for (dir in listOf(PHONE_LAYOUT, SPLIT_LAYOUT)) {
            val compact = dir == PHONE_LAYOUT
            val size = if (compact) "48dp" else ACTION_SIZE
            val slot = get("res/$dir/voidhack_sing_slot.xml", false)
            slot.parentFile.mkdirs()
            slot.writeText("""
                <FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
                    xmlns:app="http://schemas.android.com/apk/res-auto"
                    android:id="@+id/voidhack_sing_slot"
                    android:layout_width="$size"
                    android:layout_height="$size"
                    android:padding="${if (compact) "6dp" else EDGE_PADDING}"
                    app:layout_constraintEnd_toEndOf="$SING_ANCHOR"
                    app:layout_constraintBottom_toBottomOf="$SING_ANCHOR" />
            """.trimIndent())
        }
        // Stock pronunciation and translation views inherit a fixed 20sp title style.
        val secondarySize = "@dimen/lyrics_line_secondary_text_size"
        variant("lyrics_line_instrumental", "layout-land/lyrics_line_instrumental") {
            for (id in listOf("dot1", "dot2", "dot3")) {
                val dot = children().single { it.id() == id }
                dot.android("scaleType", "fitXY")
                ownerDocument.renameNode(dot, null, "app.voidhack.extension.applemusic.tablet.TabletInterludeDot")
            }
        }
        for (layout in listOf(
            "lyrics_word_karaoke", "lyrics_word_karaoke_bg", "lyrics_word_pronunciation",
            "lyrics_word_pronunciation_bg", "lyrics_translation_line_karaoke",
            "lyrics_bg_translation_line_karaoke", "lyrics_line_static",
        )) {
            variant(layout, "layout-land/$layout", Element::resizableLyricText)
        }
        for (layout in listOf("lyrics_word_pronunciation", "lyrics_translation_line_karaoke")) {
            variant(layout, "$SPLIT_LAYOUT/$layout") {
                android("textSize", secondarySize)
                resizableLyricText()
            }
        }
        for (directory in listOf("layout-land", SPLIT_LAYOUT)) {
            variant("lyrics_line", "$directory/lyrics_line") {
                for (id in listOf("song_lyrics_line", "lyrics_pronunciation_line", "lyrics_translation_line")) {
                    val text = children().single { it.id() == id }
                    if (directory == SPLIT_LAYOUT && id != "song_lyrics_line") text.android("textSize", secondarySize)
                    text.resizableLyricText()
                }
            }
        }
        for ((directory, title) in mapOf(
            "values" to "Landscape lyric size",
            "values-ja" to "横向きの歌詞サイズ",
        )) {
            document("res/$directory/strings.xml").use { strings ->
                val label = strings.createElement("string")
                label.setAttribute("name", "voidhack_tablet_lyric_size")
                label.textContent = title
                strings.documentElement.appendChild(label)
            }
        }
        val phoneText = get("res/values-w480dp-land/dimens.xml", false)
        phoneText.parentFile.mkdirs()
        phoneText.writeText("""
            <resources>
                <dimen name="lyrics_line_text_size">22sp</dimen>
                <dimen name="lyrics_line_secondary_text_size">16sp</dimen>
            </resources>
        """.trimIndent())
        // Values by available window height: compact, at least 720dp, and at least 900dp.
        val splitDimens = mapOf(
            "controls_bottom_margin" to listOf(20, 28, 44),
            "action_button_size" to listOf(52, 54, 56),
            "action_button_padding" to listOf(9, 10, 10),
            "edge_action_padding" to listOf(7, 7, 8),
            "play_button_size" to listOf(72, 80, 84),
            "skip_button_width" to listOf(74, 82, 90),
            "skip_button_height" to listOf(66, 72, 80),
            "transport_padding" to listOf(12, 11, 17),
            "transport_spacing" to listOf(46, 50, 54),
        )
        fun splitDimensXml(tier: Int) = splitDimens.entries.joinToString("\n") { (name, sizes) ->
            """<dimen name="voidhack_split_$name">${sizes[tier]}dp</dimen>"""
        }
        document("res/values/dimens.xml").use { dimens ->
            for ((name, sizes) in splitDimens) {
                val value = dimens.createElement("dimen")
                value.setAttribute("name", "voidhack_split_$name")
                value.textContent = "${sizes[0]}dp"
                dimens.documentElement.appendChild(value)
            }
        }
        // Match the width qualifier of the split layout at every height tier.
        for ((directory, tier) in mapOf(
            "values-sw600dp-w720dp-h720dp-land" to 1,
            "values-sw600dp-w720dp-h900dp-land" to 2,
        )) {
            val file = get("res/$directory/dimens.xml", false)
            file.parentFile.mkdirs()
            file.writeText("<resources>\n${splitDimensXml(tier)}\n</resources>")
        }
        // Apple Music's stock sw600dp dimens shrink lyrics to 24sp/17sp; restore iPadOS-scale sizing and side gutters on landscape tablets.
        val compactTabletText = get("res/values-sw600dp-w720dp-land/dimens.xml", false)
        compactTabletText.parentFile.mkdirs()
        compactTabletText.writeText("""
            <resources>
                <dimen name="lyrics_line_text_size">40sp</dimen>
                <dimen name="lyrics_line_secondary_text_size">24sp</dimen>
                <dimen name="lyrics_line_between_line_spacing">36dp</dimen>
                ${splitDimensXml(0)}
            </resources>
        """.trimIndent())
        val largeTabletText = get("res/values-sw600dp-w900dp-land/dimens.xml", false)
        largeTabletText.parentFile.mkdirs()
        largeTabletText.writeText("""
            <resources>
                <dimen name="lyrics_line_text_size">48sp</dimen>
                <dimen name="lyrics_line_secondary_text_size">28sp</dimen>
                <dimen name="lyrics_line_between_line_spacing">42dp</dimen>
                <dimen name="lyrics_line_margin_horiz">32dp</dimen>
            </resources>
        """.trimIndent())
        // Keep the roomy song controls on large landscape windows.
        val tabletPlayerPath = "res/layout-sw600dp-land/music_player.xml"
        val tabletPlayer = get(tabletPlayerPath, false)
        tabletPlayer.parentFile.mkdirs()
        get("res/layout-w600dp/music_player.xml").copyTo(tabletPlayer)
        document(tabletPlayerPath).use { it.documentElement.tabletSongPlayer() }
    }

    // Liquid Glass edits the original drawer during execution. Move it afterwards, retaining
    // the original data-binding tags so Apple Music still selects the correct binding class.
    finalize {
        fun moveLayout(name: String, from: String, to: String) {
            val source = "res/layout-$from/$name.xml"
            get(source).copyTo(get("res/layout-$to/$name.xml", false))
            delete(source)
        }
        moveLayout("activity_main", "w600dp", "land")
        moveLayout("fragment_music_content", "w600dp", "land")
        document("res/layout-land/fragment_music_content.xml").use { it.documentElement.groupTopNavigation() }
        delete("res/layout-w600dp/music_player.xml")

        // Mini-player previous button has already finished reading the 675dp layout.
        // Neither of the narrower native variants includes lyrics or the queue.
        delete("res/layout-w675dp/mini_player.xml")
        delete("res/layout-w735dp/mini_player.xml")
        moveLayout("mini_player", "w830dp", "w675dp-land")
        get("res/layout-w675dp-land/mini_player.xml").copyTo(get("res/layout-land/mini_player.xml", false))
        document("res/layout-land/mini_player.xml").use { it.documentElement.compactMiniPlayer() }
        for (width in listOf("w600dp", "w675dp", "w735dp")) {
            // Reserve the stock 90dp margins for windows that fit the full row.
            val target = if (width == "w600dp") "w830dp" else width
            val destination = "res/values-$target-land/dimens.xml"
            val file = get(destination, false)
            file.parentFile.mkdirs()
            if (!file.isFile) file.writeText("<resources/>")
            document("res/values-$width/dimens.xml").use { source ->
                document(destination).use { landscape ->
                    for (dimen in source.documentElement.children()) {
                        val name = dimen.getAttribute("name")
                        // The bottom tabs disappear in every landscape layout, even below 830dp.
                        if (name == "miniplayer_to_navtabs_spacing") {
                            document("res/values-land/dimens.xml").use { values ->
                                values.documentElement.appendChild(values.importNode(dimen, true))
                            }
                            source.documentElement.removeChild(dimen)
                        } else if (name.startsWith("mini_player_") || name == "miniplayer_height") {
                            if (width != "w600dp" || name != "mini_player_max_width") {
                                landscape.documentElement.appendChild(landscape.importNode(dimen, true))
                            }
                            source.documentElement.removeChild(dimen)
                        }
                    }
                }
            }
        }
        val drawerPill = get("res/drawable-w600dp/bg_drawer_item_pill.xml", false)
        if (drawerPill.isFile) {
            drawerPill.copyTo(get("res/drawable-land/bg_drawer_item_pill.xml", false))
        }
        val switches = setOf("is_tablet", "useNavigationDrawer")
        for (qualifier in listOf("w600dp", "sw600dp")) {
            document("res/values-$qualifier/bools.xml").use { values ->
                val root = values.documentElement
                root.children().filter { it.getAttribute("name") in switches }
                    .forEach { root.removeChild(it) }
            }
        }
        document("res/values-land/bools.xml").use { values ->
            for (name in switches) {
                val flag = values.createElement("bool")
                flag.setAttribute("name", name)
                flag.textContent = "true"
                values.documentElement.appendChild(flag)
            }
        }
    }
}

// The coordinate getter also drives Library's New Playlist action. Follow the toolbar's
// remembered state through its full-row constructor to the option-position callback.
private fun BytecodePatchContext.keepTopNavActions() {
    val navModel = "Lcom/apple/android/music/common/NavTabsViewModel;"
    val getter = classDefBy(navModel).methods.single {
        it.name == "getTopNavTabsCoordinates" && it.parameterTypes.isEmpty()
    }
    val coordinates = getter.returnType
    fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
    fun MethodReference.isLambda(arity: Int) = name == "invoke" && returnType == "Ljava/lang/Object;" &&
        parameterTypes.size == arity && parameterTypes.all { it == "Ljava/lang/Object;" }

    val readers = mutableListOf<String>()
    classDefForEach { owner ->
        if (owner.fields.any { it.type == navModel } && owner.methods.any { method ->
                method.isLambda(2) && method.implementation?.instructions?.any { it.call() == getter } == true
            }) readers += owner.type
    }
    val reader = mutableClassDefBy(readers.single()).methods.single { it.isLambda(2) }
    val code = reader.instructions.toList()
    val start = code.indexOfFirst { it.call() == getter }
    val reads = (start + 1 until code.size - 4).filter { i ->
        code[i].call()?.name == "getValue" && code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            code[i + 2].opcode == Opcode.CHECK_CAST &&
            (code[i + 2] as ReferenceInstruction).reference.toString() == "Ljava/lang/Boolean;" &&
            code[i + 3].call()?.name == "booleanValue" && code[i + 4].opcode == Opcode.MOVE_RESULT
    }
    // Compose reads hasOverlap both for remember's key and to select full row vs More.
    check(reads.size == 2 && reads.map { (code[it] as FiveRegisterInstruction).registerC }.distinct().size == 1)
    val fullRow = code.drop(reads.last() + 5).mapNotNull { it.call() }.single {
        it.name == "<init>" && it.parameterTypes.firstOrNull() == "Ljava/util/List;" &&
            it.parameterTypes.dropLast(1).lastOrNull() == coordinates
    }
    val state = fullRow.parameterTypes.last().toString()
    val row = classDefBy(fullRow.definingClass).methods.single { it.isLambda(3) }
    val callback = checkNotNull(row.implementation).instructions.mapNotNull { it.call() }.single {
        it.name == "<init>" && it.parameterTypes.takeLast(3) == listOf("I", coordinates, state)
    }
    val writer = mutableClassDefBy(callback.definingClass).methods.single { it.isLambda(1) }
    val body = writer.instructions.toList()
    // 7.0.1–7.0.3 merge an unrelated popup callback into this lambda. Match inside
    // the index-zero branch, where two LayoutCoordinates become intersecting Rects.
    val attached = body.indexOfFirst {
        val method = it.call()
        method?.definingClass == coordinates && method.parameterTypes.isEmpty() && method.returnType == "Z"
    }
    check(attached > 0 && body.take(attached).any { it.opcode == Opcode.IF_NEZ })
    val box = (attached + 2 until body.size - 1).single { i ->
        val overlaps = body[i - 2].call()
        overlaps?.returnType == "Z" && overlaps.parameterTypes == listOf(overlaps.definingClass) &&
            body[i - 1].opcode == Opcode.MOVE_RESULT &&
            body[i].call()?.toString() == "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;" &&
            body[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val rect = checkNotNull(body[box - 2].call()).definingClass
    check(body.subList(attached, box).count {
        val method = it.call()
        method?.returnType == rect && method.parameterTypes == listOf("J", "J")
    } == 2)
    val boxed = (body[box + 1] as OneRegisterInstruction).registerA
    check(body.drop(box + 2).take(3).any {
        val method = it.call()
        method?.definingClass == state && method.name == "setValue" &&
            method.parameterTypes == listOf("Ljava/lang/Object;") && (it as FiveRegisterInstruction).registerD == boxed
    })
    writer.addInstructions(box + 2, """
        invoke-static/range {v$boxed .. v$boxed}, $WINDOW_LAYOUT->filterTopNavOverlap(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$boxed
    """)
    for (i in reads.asReversed()) {
        val reg = (code[i + 4] as OneRegisterInstruction).registerA
        reader.addInstructions(i + 5, """
            invoke-static/range {v$reg .. v$reg}, $WINDOW_LAYOUT->filterTopNavOverlapState(Z)Z
            move-result v$reg
        """)
    }
}

@Suppress("unused")
val tabletNowPlayingPatch = appleMusicBytecodePatch(
    name = "Tablet split-view Now Playing",
    description = "Switches navigation and Now Playing with the window shape. Wide windows use tablet navigation and two columns for Now Playing, lyrics and Up Next. Square and tall windows use the phone layout.",
) {
    dependsOn(appleMusicLyricsExtension)

    category("Now Playing")
    dependsOn(appleMusicTabletExtension)

    dependsOn(tabletNowPlayingResources, lyricsSettingsPatch)
    compatibleWith(appleMusicCompatibility)
    execute {
        enableLyricsFeature("landscapeLyricSize")
        keepTopNavActions()
        fitTopNavPadding()
        fitCollectionHeader()
        val activity = mutableClassDefBy("Lcom/apple/android/music/common/MainActivity;")
        val activityCreate = activity.methods.single {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        // AppCompat's attachBaseContext is final. Only adjust the MainActivity instance.
        val attach = generateSequence(activity) { mutableClassDefBy(checkNotNull(it.superclass)) }
            .mapNotNull { owner -> owner.methods.singleOrNull {
                it.name == "attachBaseContext" && it.parameterTypes == listOf("Landroid/content/Context;")
            } }.first()
        check(checkNotNull(attach.implementation).registerCount in 3..16)
        attach.addInstructionsWithLabels(0, """
            instance-of v0, p0, ${activity.type}
            if-eqz v0, :native
            invoke-static/range {p1 .. p1}, $WINDOW_LAYOUT->forWindow(Landroid/content/Context;)Landroid/content/Context;
            move-result-object p1
        """, ExternalLabel("native", attach.getInstruction(0)))
        val created = activityCreate.instructions.withIndex().single { (_, instruction) ->
            (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                ((instruction as ReferenceInstruction).reference as MethodReference).name == "onCreate"
        }
        activityCreate.addInstruction(created.index + 1,
            "invoke-static/range {p0 .. p0}, $WINDOW_LAYOUT->watch(Landroid/app/Activity;)V")
        MusicContentViewCreated.method.addInstruction(0,
            "invoke-static/range {p1 .. p1}, $WINDOW_LAYOUT->fitNavigation(Landroid/view/View;)V")
        val orientation = activityCreate.instructions.withIndex().single { (_, instruction) ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "setRequestedOrientation" && ref.parameterTypes == listOf("I")
        }
        // Use the same unspecified orientation as stock tablets so Android honors the user's rotation setting.
        val call = orientation.value as FiveRegisterInstruction
        val target = (orientation.value as ReferenceInstruction).reference
        activityCreate.replaceInstruction(orientation.index, "const/16 v${call.registerD}, -0x1")
        activityCreate.addInstruction(orientation.index + 1, "invoke-virtual {v${call.registerC}, v${call.registerD}}, $target")

        val lyrics = mutableClassDefBy(LYRICS_FRAGMENT)
        // The timed-lyrics spacing calculation uses 8% of the player height above the first line.
        val spacing = lyrics.methods.single { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z" && method.instructions.any {
                (it as? NarrowLiteralInstruction)?.narrowLiteral == 0.2775f.toRawBits()
            }
        }
        val inset = spacing.instructions.withIndex().single { (_, instruction) ->
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0.08f.toRawBits()
        }
        val reg = (inset.value as OneRegisterInstruction).registerA
        spacing.addInstructionsWithLabels(inset.index, """
            invoke-virtual/range {p0 .. p0}, $LYRICS_FRAGMENT->getView()Landroid/view/View;
            move-result-object v$reg
            invoke-static/range {v$reg .. v$reg}, Lapp/voidhack/extension/applemusic/tablet/SplitControls;->lyricsTopInsetFraction(Landroid/view/View;)F
            move-result v$reg
            goto :apply_inset
        """, ExternalLabel("apply_inset", spacing.getInstruction(inset.index + 1)))

        bindLandscapeLyricsPreview(spacing)
        useOriginalForMissingPronunciation()
        bindTabletLyricSize()
        bindTabletLyricReflow()

        val base = mutableClassDefBy(checkNotNull(lyrics.superclass))
        val create = base.methods.single { it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;") }
        val sizeRead = create.instructions.withIndex().single { (_, instruction) ->
            val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            method?.definingClass == "Landroid/content/res/Resources;" && method.name == "getDimensionPixelSize"
        }
        val regs = sizeRead.value as FiveRegisterInstruction
        val nativeDimension = create.getInstruction<NarrowLiteralInstruction>(sizeRead.index - 1).narrowLiteral
        val splitSize = "Lapp/voidhack/extension/applemusic/tablet/SplitArtwork;->size(Landroid/content/res/Resources;I)I"
        create.replaceInstruction(sizeRead.index,
            "invoke-static {v${regs.registerC}, v${regs.registerD}}, $splitSize",
        )
        val grandBase = mutableClassDefBy(checkNotNull(base.superclass))
        // Both the still image and the native video aspect calculation read this cached square.
        val sizeField = base.fields.single { it.type == "Landroid/util/Size;" }
        val sizeReaders = listOf(emptyList(), listOf("F")).map { parameters ->
            base.methods.single { it.returnType == "Landroid/util/Size;" && it.parameterTypes == parameters }
        }
        val fittedSize = base.addHelper(
            name = "voidhackCurrentArtworkSize",
            parameters = emptyList(),
            returnType = "Landroid/util/Size;",
            registers = 4,
            body = """
                invoke-virtual {p0}, ${base.type}->getView()Landroid/view/View;
                move-result-object v0
                iget-object v1, p0, $sizeField
                const v2, $nativeDimension
                invoke-static {v0, v1, v2}, Lapp/voidhack/extension/applemusic/tablet/SplitArtwork;->currentSize(Landroid/view/View;Landroid/util/Size;I)Landroid/util/Size;
                move-result-object v0
                return-object v0
            """,
        )
        for (method in sizeReaders) {
            val (index, read) = method.instructions.withIndex().single { (_, insn) ->
                insn.opcode == Opcode.IGET_OBJECT && (insn as ReferenceInstruction).reference == sizeField
            }
            val fieldRead = read as TwoRegisterInstruction
            method.replaceInstruction(index, "invoke-direct {v${fieldRead.registerB}}, $fittedSize")
            method.addInstruction(index + 1, "move-result-object v${fieldRead.registerA}")
        }
        // Locate AbstractC3918m.h1(int state) -> boolean (BottomSheetBehavior state check).
        val isSheetStateMethod = grandBase.methods.single {
            it.parameterTypes == listOf("I") && it.returnType == "Z"
        }
        val fade = base.methods.single { it.returnType == "V" && it.parameterTypes == listOf("I", "[I") }
        check((fade.implementation?.registerCount ?: 0) >= 6) {
            "Expected at least 3 local registers in ${base.type}->${fade.name}"
        }
        fade.addInstructionsWithLabels(0, """
            invoke-virtual {p0}, ${base.type}->getView()Landroid/view/View;
            move-result-object v0
            const/4 v1, 0x0
            instance-of v2, p0, $LYRICS_FRAGMENT
            if-eqz v2, :check_fade
            invoke-virtual {p0}, ${base.type}->isHidden()Z
            move-result v2
            if-nez v2, :check_fade
            invoke-virtual {p0}, ${base.type}->isResumed()Z
            move-result v2
            if-eqz v2, :check_fade
            const/4 v2, 0x3
            invoke-virtual {p0, v2}, ${grandBase.type}->${isSheetStateMethod.name}(I)Z
            move-result v1
            :check_fade
            invoke-static {v0, p1, v1}, Lapp/voidhack/extension/applemusic/tablet/SplitControls;->handleFade(Landroid/view/View;IZ)Z
            move-result v0
            if-eqz v0, :native_fade
            return-void
        """, ExternalLabel("native_fade", fade.getInstruction(0)))

        patchSplitMotionArtwork(base, grandBase, isSheetStateMethod)
    }
}

private fun BytecodePatchContext.patchSplitMotionArtwork(
    base: MutableClass,
    grandBase: MutableClass,
    isSheetStateMethod: MethodReference,
) {
    // Locate reduced-motion check (C5143u0.e()) right after PlayerCoverArtViewModel.isThermalThrottled().
    val songFragment = mutableClassDefBy("Lcom/apple/android/music/player/fragment/PlayerSongViewFragment;")
    val reducedMotionRef = songFragment.methods.flatMap { method ->
        val insns = method.instructions.toList()
        insns.indices.mapNotNull { i ->
            val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == "Lcom/apple/android/music/player/viewmodel/PlayerCoverArtViewModel;" &&
                ref.name == "isThermalThrottled"
            ) {
                insns.drop(i + 1).take(6).firstNotNullOfOrNull { next ->
                    if (next.opcode == Opcode.INVOKE_STATIC) {
                        val m = (next as? ReferenceInstruction)?.reference as? MethodReference
                        if (m != null && m.parameterTypes.isEmpty() && m.returnType == "Z") m else null
                    } else null
                }
            } else null
        }
    }.distinct().single()

    // Hook AbstractC3902e$d.onMediaMetadataChanged(y) to drive square animated artwork on SplitArtwork.
    val listenerClass = base.fields.mapNotNull { field ->
        classDefByOrNull(field.type)?.takeIf { cls ->
            cls.methods.any { it.name == "onMediaMetadataChanged" && it.parameterTypes.size == 1 && it.returnType == "V" }
        }
    }.distinctBy { it.type }.single().let { mutableClassDefBy(it.type) }
    val onMetadata = listenerClass.methods.single {
        it.name == "onMediaMetadataChanged" && it.parameterTypes.size == 1 && it.returnType == "V"
    }
    val outerField = listenerClass.fields.single { it.type == base.type }
    val toPlaybackItem = onMetadata.instructions.mapNotNull { insn ->
        if (insn.opcode == Opcode.INVOKE_STATIC) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (ref != null && ref.parameterTypes == onMetadata.parameterTypes &&
                ref.returnType == "Lcom/apple/android/music/model/PlaybackItem;"
            ) ref else null
        } else null
    }.distinct().single()

    check((onMetadata.implementation?.registerCount ?: 0) >= 6) {
        "Expected at least 4 local registers in ${listenerClass.type}->onMediaMetadataChanged"
    }
    onMetadata.addInstructionsWithLabels(0, """
        iget-object v0, p0, ${outerField.definingClass}->${outerField.name}:${outerField.type}
        invoke-virtual {v0}, ${base.type}->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :voidhack_motion_skip
        invoke-static {p1}, $toPlaybackItem
        move-result-object v2
        const/4 v3, 0x3
        invoke-virtual {v0, v3}, ${grandBase.type}->${isSheetStateMethod.name}(I)Z
        move-result v0
        invoke-static {}, $reducedMotionRef
        move-result v3
        invoke-static {v1, v2, v0, v3}, Lapp/voidhack/extension/applemusic/tablet/SplitArtwork;->onTrack(Landroid/view/View;Ljava/lang/Object;ZZ)V
    """, ExternalLabel("voidhack_motion_skip", onMetadata.getInstruction(0)))

    // Hook AbstractC3918m collapse/expand callbacks via their EventBus listener inner classes.
    fun hookSheetEvent(eventType: String, helper: String) {
        val subscriber = grandBase.fields.mapNotNull { field ->
            classDefByOrNull(field.type)?.takeIf { cls ->
                cls.methods.any { it.parameterTypes == listOf(eventType) && it.returnType == "V" }
            }
        }.distinctBy { it.type }.single()
        val handler = subscriber.methods.single { it.parameterTypes == listOf(eventType) && it.returnType == "V" }
        val targetMethodName = handler.instructions.mapNotNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == grandBase.type && ref.parameterTypes == listOf("I") && ref.returnType == "V") {
                ref.name
            } else null
        }.distinct().single()
        val method = grandBase.methods.single {
            it.name == targetMethodName && it.parameterTypes == listOf("I") && it.returnType == "V"
        }
        val getParentFragment = method.instructions.firstNotNullOf { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (ref != null && ref.parameterTypes.isEmpty() && ref.returnType.startsWith("Landroidx/fragment/app/")) {
                ref
            } else null
        }
        check((method.implementation?.registerCount ?: 0) >= 3) {
            "Expected at least 1 local register in ${grandBase.type}->$targetMethodName"
        }
        method.addInstructionsWithLabels(0, """
            invoke-virtual {p0}, $getParentFragment
            move-result-object v0
            if-eqz v0, :voidhack_sheet_skip
            invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I
            move-result v0
            if-ne v0, p1, :voidhack_sheet_skip
            invoke-virtual {p0}, ${grandBase.type}->getView()Landroid/view/View;
            move-result-object v0
            invoke-static {v0}, Lapp/voidhack/extension/applemusic/tablet/SplitArtwork;->$helper(Landroid/view/View;)V
        """, ExternalLabel("voidhack_sheet_skip", method.getInstruction(0)))
    }

    hookSheetEvent("Lcom/apple/android/music/events/PlayerFragmentCollapsedEvent;", "onSheetCollapsed")
    hookSheetEvent("Lcom/apple/android/music/events/PlayerFragmentExpandedEvent;", "onSheetExpanded")

    // Hook C3890e.D(MediaMetadata) so library tracks whose editorialVideos are resolved asynchronously
    // after initial metadata delivery also start animated square artwork on SplitArtwork.
    val onStopMethod = base.methods.single { it.name == "onStop" && it.parameterTypes.isEmpty() }
    val hubClassType = onStopMethod.instructions.mapNotNull { insn ->
        if (insn.opcode == Opcode.INVOKE_STATIC) {
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass
        } else null
    }.distinct().single()
    val hubClass = mutableClassDefBy(hubClassType)
    val publishMetadata = hubClass.methods.single { method ->
        method.parameterTypes == onMetadata.parameterTypes &&
            method.returnType == "V" &&
            method.name != "onMediaMetadataChanged" &&
            method.name != "onPlaylistMetadataChanged" &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.name == "onMediaMetadataChanged" && ref.parameterTypes == onMetadata.parameterTypes
            } == true
    }
    check((publishMetadata.implementation?.registerCount ?: 0) >= 4) {
        "Expected at least 2 local registers in $hubClassType->${publishMetadata.name}"
    }
    publishMetadata.addInstructionsWithLabels(0, """
        if-eqz p1, :voidhack_enriched_skip
        invoke-static {p1}, $toPlaybackItem
        move-result-object v0
        invoke-static {}, $reducedMotionRef
        move-result v1
        invoke-static {v0, v1}, Lapp/voidhack/extension/applemusic/tablet/SplitArtwork;->onEnrichedTrack(Ljava/lang/Object;Z)V
    """, ExternalLabel("voidhack_enriched_skip", publishMetadata.getInstruction(0)))
}

private fun BytecodePatchContext.bindTabletLyricSize() {
    val nativeText = "L${NATIVE_LYRIC_TEXT.replace('.', '/')};"
    val tabletText = mutableClassDefBy("L${TABLET_LYRIC_TEXT.replace('.', '/')};")
    val constructor = tabletText.methods.single { it.name == "<init>" }
    val superCall = constructor.instructions.indexOfFirst { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == "Landroid/widget/TextView;" && call.name == "<init>"
    }
    check(superCall >= 0)
    tabletText.setSuperClass(nativeText)
    constructor.replaceInstruction(superCall, "invoke-direct {p0, p1, p2}, $nativeText-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V")

    val settings = mutableClassDefBy("Lcom/apple/android/music/settings2/fragment/ListPreferenceFragment;")
    val parent = mutableClassDefBy(checkNotNull(settings.superclass))
    val create = parent.methods.single { it.name == "onCreateView" }
    check(settings.methods.none { it.name == create.name })
    settings.addHelper(
        name = create.name,
        parameters = create.parameterTypes.map(CharSequence::toString),
        returnType = create.returnType,
        registers = 6,
        accessFlags = AccessFlags.PUBLIC.value,
        body = """
            invoke-super {p0, p1, p2, p3}, $create
            move-result-object v0
            invoke-virtual {p0}, ${settings.type}->getArguments()Landroid/os/Bundle;
            move-result-object v1
            invoke-static {v0, v1}, ${tabletText.type}->withSizeSlider(Landroid/view/View;Landroid/os/Bundle;)Landroid/view/View;
            move-result-object v0
            return-object v0
        """,
    )
}
