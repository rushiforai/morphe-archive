/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-25
 */

package app.morphe.extension.music.patches.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.UserManager;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.ResourceUtils;

public final class MusicLightTheme {
    public static final int SURFACE = 0xFFF8F9FA;
    public static final int FOREGROUND = 0xFF0F0F0F;
    public static final int CONTROL_SURFACE = 0xFFF1F3F4;
    public static final int MUTED = 0xFF5F6368;
    private static final int COVER_GLYPH = 1;
    private static final int RATING_GLYPH = 2;
    private static final int CARD_GLYPH = 3;
    private static final String CARD_SHELF = "music_container_card_shelf.";
    private static final String ACTION_CARD_SHELF = "music_action_card_shelf.";
    private static final String HORIZONTAL_SHELF = "music_horizontal_shelf.";
    private static final String LIBRARY_CHIP_HEADER_TAG = "morphe_light_library_chip_header";
    static final String DETAIL_CHIP_HEADER_TAG = "morphe_light_detail_chip_header";
    static final String DETAIL_BODY_TAG = "morphe_light_detail_body";
    private static final String ACTIVITY_FEED_ROW = "activity_feed_item.";
    private static final String ROW_OVERLAY = "|music_overlay.";
    private static final String ROW_WRAPPER = "music_list_item_wrapper.";
    private static final int STOCK_BLACK = 0xFF000000;
    private static final int STOCK_BLACK4 = 0xFF030303;
    public static final String THEME_PREFERENCE_KEY = "morphe_dark_theme";

    static final String VALUE = "light";
    private static final int LIGHT_MCC = 816;

    // Application and Activity attach run on the main thread; renderers also read this on workers.
    private static volatile String startupTheme;

    private MusicLightTheme() {
    }

    /** Injection from the Music application and UI hosts before they attach the incoming context. */
    public static Context wrapBaseContext(Context base) {
        if (startupTheme == null) {
            startupTheme = readThemePreference(base);
        }
        if (!isEnabled()) {
            return base;
        }

        Configuration override = new Configuration();
        override.mcc = LIGHT_MCC;
        return base.createConfigurationContext(override);
    }

    private static String readThemePreference(Context base) {
        // The first attach can be for an Android Direct Boot service before credential storage opens.
        UserManager users = base.getSystemService(UserManager.class);
        if (users != null && !users.isUserUnlocked()) {
            return DrawableColorPatch.DEFAULT_DARK_THEME;
        }

        // Same file as Setting.preferences; neither Setting nor Utils can initialize before attach.
        try {
            return base.getSharedPreferences("revanced", Context.MODE_PRIVATE)
                    .getString(THEME_PREFERENCE_KEY, DrawableColorPatch.DEFAULT_DARK_THEME);
        } catch (ClassCastException ignored) {
            // A malformed value must not break startup. The normal settings loader will clean it up.
            return DrawableColorPatch.DEFAULT_DARK_THEME;
        }
    }

    public static boolean isEnabled() {
        return VALUE.equals(startupTheme);
    }

    public static int settingsBackColor(int stock) {
        return isEnabled() ? FOREGROUND : stock;
    }

    public static int listRowSecondaryResource(int stock) {
        return isEnabled() ? NativeColors.SECONDARY : stock;
    }

    /** The Explore sub-page header paints a stock black behind its title. Use the Light header surface instead. */
    public static int exploreHeaderColorResource(int stock) {
        return isEnabled() && NativeColors.HEADER_SURFACE != 0 ? NativeColors.HEADER_SURFACE : stock;
    }

    /** The sort/filter pill (Charts country, Library sort) binds a stock white chevron in code. */
    public static int sortFilterColor(int stock) {
        return isEnabled() ? FOREGROUND : stock;
    }

    /** The pill's title appearance is reapplied on each bind and carries a stock white. */
    public static void styleSortFilterTitle(TextView title) {
        if (isEnabled()) title.setTextColor(FOREGROUND);
    }

    /** Preserve the stock idle state while adapting the active monochrome glyph. */
    public static int flyoutIconResource(int stock) {
        return isEnabled() && stock == NativeColors.FLYOUT_ACTIVE ? NativeColors.PRIMARY : stock;
    }

    /** The Up Next sheet keeps its dark background even in Light. Restore the layout's stock white. */
    public static void styleQueueTitle(TextView title) {
        if (isEnabled()) title.setTextColor(0xFFFFFFFE);
    }

    private static final class NativeColors {
        private static final int FLYOUT_ACTIVE = ResourceUtils.getColorIdentifier("ytm_icon_color_active");
        private static final int PRIMARY = ResourceUtils.getColorIdentifier("ytm_text_color_primary");
        private static final int SECONDARY = ResourceUtils.getColorIdentifier("ytm_text_color_secondary");
        private static final int HEADER_SURFACE = ResourceUtils.getColorIdentifier("black_header_color");
    }

    /** Adapt only the text leaves that bypass the selected Elements palette. */
    public static CharSequence styleElementsText(StringBuilder path, View presenter, CharSequence original) {
        if (!isEnabled() || original == null || original.length() == 0) return original;

        final ForegroundColorSpan color;
        final CommentComposerRole composer = presenter == null ? null : CommentComposer.presenters.get(presenter);
        if (composer == CommentComposerRole.EXPANDED) {
            return styleExpandedCommentLinks(original);
        }
        if (composer == CommentComposerRole.INLINE) {
            color = ElementTextColors.COMMENT_COMPOSER;
        } else if (MusicLightDetailHeader.isCoverHeader(path)) {
            MusicLightDetailHeader.fadeCoverHeader(presenter);
            return MusicLightDetailHeader.styleText(original);
        } else if (isChipHeaderHost(presenter)) {
            return styleLibraryChipLabel(original);
        } else if (path != null && isCardRowTitle(path)) {
            color = ElementTextColors.CARD_ROW_TITLE;
        } else if (path != null && isActionCardText(path)) {
            return styleActionCardText(original);
        } else if (path != null && isPhotoCardText(path)) {
            return MusicLightDetailHeader.styleScrimText(original);
        } else if (path != null && isRowOrdinal(path, original)) {
            color = ElementTextColors.ROW_ORDINAL;
        } else if (path != null && isSpeedDialTitle(path)) {
            color = ElementTextColors.SPEED_DIAL_TITLE;
        } else {
            return original;
        }

        SpannableString text = new SpannableString(original);
        for (ForegroundColorSpan old : text.getSpans(0, text.length(), ForegroundColorSpan.class)) {
            text.removeSpan(old);
        }
        text.setSpan(color, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    private static CharSequence styleExpandedCommentLinks(CharSequence original) {
        if (!(original instanceof Spanned spanned)) return original;

        SpannableString text = null;
        for (ForegroundColorSpan span : spanned.getSpans(0, spanned.length(), ForegroundColorSpan.class)) {
            if (span.getForegroundColor() != 0xFF3EA6FF) continue;

            // Change only the stock light-blue disclosure link color; preserve its range and click action.
            if (text == null) text = new SpannableString(original);
            text.removeSpan(span);
            text.setSpan(new ForegroundColorSpan(0xFF065FD4),
                    spanned.getSpanStart(span), spanned.getSpanEnd(span), spanned.getSpanFlags(span));
        }
        return text == null ? original : text;
    }

    /** The chip strip of the Library and of playlist and album pages, which sits on the page surface in Light. */
    static boolean isChipHeaderHost(View presenter) {
        for (Object host = presenter; host instanceof View view; host = view.getParent()) {
            Object tag = view.getTag();
            if (LIBRARY_CHIP_HEADER_TAG.equals(tag) || DETAIL_CHIP_HEADER_TAG.equals(tag)) return true;
        }
        return false;
    }

    /** The track list under an album or playlist header, which sits on the page surface in Light. */
    static boolean isDetailBodyHost(View presenter) {
        for (Object host = presenter; host instanceof View view; host = view.getParent()) {
            if (DETAIL_BODY_TAG.equals(view.getTag())) return true;
        }
        return false;
    }

    /**
     * The stock dark swatches of Elements fills. The chip strip supplies black4 despite the Light key. An album's
     * swipeable track rows cover the page with opaque black, so under the track list both blacks become the page
     * surface. The header keeps its black: it sits on artwork, and its pale text and glyphs expect it. Its fills
     * also tell that a cover header is painting, so the header fades into the surface at its bottom edge.
     */
    static int lithoFillColor(Drawable fill, int color) {
        if (color != STOCK_BLACK4 && color != STOCK_BLACK) return color;

        Drawable.Callback callback = fill.getCallback();
        for (int depth = 0; depth < 8 && callback instanceof Drawable wrapper; depth++) {
            callback = wrapper.getCallback();
        }
        if (!(callback instanceof View host)) return color;

        if (color == STOCK_BLACK4 && isChipHeaderHost(host) || isDetailBodyHost(host)) return SURFACE;

        MusicLightDetailHeader.fadeCoverHeader(host);
        return color;
    }

    /**
     * The fill color an Elements style binder is about to give a background, with the path of the element it
     * styles. The rows of the bell Activity page carry a literal black that no theme role reaches, so on the
     * Light surface they would hide their own dark text. The fill is repainted from this color, so the rows
     * change here rather than on the view that shows them.
     */
    public static int styleElementsFill(StringBuilder path, int color) {
        if (color != STOCK_BLACK && color != STOCK_BLACK4) return color;

        return path != null && path.indexOf(ACTIVITY_FEED_ROW) == 0 ? SURFACE : color;
    }

    /**
     * The track number an album row draws over its missing artwork: pale in stock, unreadable on the surface. A
     * list row is not reliably attached to its page while its text is built, so only the path is matched.
     */
    private static boolean isRowOrdinal(StringBuilder path, CharSequence original) {
        if (path.indexOf(ROW_WRAPPER) != 0 || path.indexOf(ROW_OVERLAY) < 0 || !endsWith(path, "|TextType|")) {
            return false;
        }

        for (int index = 0, length = original.length(); index < length; index++) {
            if (!Character.isDigit(original.charAt(index))) return false;
        }
        return true;
    }

    /** The title and subtitle on the dark Home "New from" card, never the shelf's own heading. */
    private static boolean isActionCardText(StringBuilder path) {
        return isActionCard(path) && endsWith(path, "|TextType|");
    }

    /** Only the primary dark text leaves the light palette on the card's dark fill. Other spans stay as they are. */
    private static CharSequence styleActionCardText(CharSequence original) {
        if (!(original instanceof Spanned spanned)) return original;

        SpannableString text = null;
        for (ForegroundColorSpan span : spanned.getSpans(0, spanned.length(), ForegroundColorSpan.class)) {
            if (span.getForegroundColor() != FOREGROUND) continue;

            if (text == null) text = new SpannableString(original);
            text.removeSpan(span);
            text.setSpan(new ForegroundColorSpan(MusicLightDetailHeader.PRIMARY),
                    spanned.getSpanStart(span), spanned.getSpanEnd(span), spanned.getSpanFlags(span));
        }
        return text == null ? original : text;
    }

    /**
     * The title and subtitle of a Home photo card ("Your daily discover"), drawn over a dark artwork scrim. Only
     * the card's own list item: never the shelf heading, the comment teaser or the caption under the artwork.
     */
    private static boolean isPhotoCardText(StringBuilder path) {
        if (path.indexOf(HORIZONTAL_SHELF) != 0 || !endsWith(path, "|TextType|")) return false;

        final int card = path.indexOf("|music_list_item_card.");
        return card > 0 && path.indexOf("|music_list_item.", card) > card
                && path.indexOf("music_comment_teaser_card") < 0;
    }

    /** The card, not the shelf heading above it. */
    private static boolean isActionCard(StringBuilder path) {
        return path.indexOf(ACTION_CARD_SHELF) == 0 && path.indexOf("|music_horizontal_action_card.") > 0;
    }

    /** The play button of the "New from" card. Its artwork and the lavender friends card keep their own glyphs. */
    private static boolean isActionCardButton(StringBuilder path) {
        return path != null && isActionCard(path) && path.indexOf("|music_circle_icon_button.") > 0
                && endsWith(path, "|ImageType|");
    }

    private static boolean endsWith(StringBuilder path, String suffix) {
        return path.length() >= suffix.length() && path.lastIndexOf(suffix) == path.length() - suffix.length();
    }

    private static CharSequence styleLibraryChipLabel(CharSequence original) {
        if (!(original instanceof Spanned spanned)) return original;

        SpannableString text = null;
        for (ForegroundColorSpan span : spanned.getSpans(0, spanned.length(), ForegroundColorSpan.class)) {
            // The temporary offline chips use the dark foreground. The selected Light chip
            // uses pure white against a dark fill and must keep that color.
            if (span.getForegroundColor() != 0xFFF1F1F1) continue;

            if (text == null) text = new SpannableString(original);
            text.removeSpan(span);
            text.setSpan(new ForegroundColorSpan(FOREGROUND),
                    spanned.getSpanStart(span), spanned.getSpanEnd(span), spanned.getSpanFlags(span));
        }
        return text == null ? original : text;
    }

    public static int elementsGlyphRole(StringBuilder path) {
        if (MusicLightDetailHeader.isCoverHeader(path)) return COVER_GLYPH;
        if (isCardAction(path) || isActionCardButton(path)) return CARD_GLYPH;
        if (path == null || path.indexOf("video_action_bar.") < 0) return 0;

        return path.indexOf("segmented_like_dislike_button.") >= 0
                || path.indexOf("|like_button.") >= 0
                || path.indexOf("|dislike_button.") >= 0 ? RATING_GLYPH : 0;
    }

    public static Drawable styleElementsGlyph(int role, String asset, Drawable drawable) {
        return switch (role) {
            case COVER_GLYPH -> MusicLightDetailHeader.styleGlyph(asset, drawable);
            case CARD_GLYPH -> styleCardGlyph(drawable);
            case RATING_GLYPH -> styleRatingGlyph(asset, drawable);
            default -> drawable;
        };
    }

    private static Drawable styleRatingGlyph(String asset, Drawable drawable) {
        if (drawable == null || asset == null || (!asset.contains("_thumb_up_") && !asset.contains("_thumb_down_"))) {
            return drawable;
        }

        // The client-generated offline bar supplies a dark-palette filter. Keep the already-dark
        // online glyph and the selected/disabled variants of the stock drawable.
        ColorFilter filter = drawable.getColorFilter();
        boolean pale = filter == null ? asset.contains("_white_") || asset.contains("_disabled_")
                : RatingTints.WHITE.equals(filter) || RatingTints.OFF_WHITE.equals(filter);
        if (!pale) return drawable;

        Drawable tinted = drawable.mutate();
        tinted.setColorFilter(RatingTints.READABLE);
        return tinted;
    }

    private static final class RatingTints {
        private static final PorterDuffColorFilter WHITE =
                new PorterDuffColorFilter(0xFFFFFFFF, PorterDuff.Mode.SRC_IN);
        private static final PorterDuffColorFilter OFF_WHITE =
                new PorterDuffColorFilter(0xFFF1F1F1, PorterDuff.Mode.SRC_IN);
        private static final PorterDuffColorFilter READABLE =
                new PorterDuffColorFilter(MUTED, PorterDuff.Mode.SRC_IN);
    }

    private static boolean isSpeedDialTitle(StringBuilder path) {
        final int item = path.indexOf("|music_speed_dial_item.");
        if (item < 0 || path.indexOf("music_speed_dial_shelf.") != 0) return false;

        // Skip the template's rollout hash; only the text leaf is a title.
        final String title = "|CellType|ContainerType|ContainerType|ContainerType|TextType|";
        final int hashStart = path.indexOf("|", item + 1);
        final int titleStart = path.indexOf("|", hashStart + 1);
        return hashStart > item && titleStart > hashStart && path.length() - titleStart == title.length()
                && path.indexOf(title, titleStart) == titleStart;
    }

    private static boolean isCardRow(StringBuilder path) {
        return path.indexOf(CARD_SHELF) == 0 && path.indexOf("|music_container_card_item.") > 0
                && path.indexOf("|music_list_item.") > 0;
    }

    /** A row title on a Home collection card, never the card's own heading or a row's subtitle. */
    private static boolean isCardRowTitle(StringBuilder path) {
        final String leaf = "|ContainerType|TextType|";
        return isCardRow(path) && path.lastIndexOf(leaf) == path.length() - leaf.length();
    }

    /** The Play and Save buttons of a Home collection card, not the menu buttons of its rows. */
    private static boolean isCardAction(StringBuilder path) {
        return path != null && path.indexOf(CARD_SHELF) == 0 && path.indexOf("|music_container_card_item.") > 0
                && path.indexOf("|music_list_item.") < 0
                && (path.indexOf("|play_button.") > 0 || path.indexOf("|toggle_button.") > 0);
    }

    /** The card keeps the dark artwork color behind it in Light, so its action glyphs must stay pale. */
    private static Drawable styleCardGlyph(Drawable drawable) {
        if (drawable == null) return null;

        Drawable tinted = drawable.mutate();
        tinted.setColorFilter(CardTints.PALE);
        return tinted;
    }

    private static final class CardTints {
        private static final PorterDuffColorFilter PALE =
                new PorterDuffColorFilter(MusicLightDetailHeader.PRIMARY, PorterDuff.Mode.SRC_IN);
    }

    /** Bind the mark to the reused footer presenter; comment rows have different presenters. */
    public static void markCommentComposer(ViewGroup wrapper, String panelId) {
        if (!isEnabled() || wrapper == null) return;

        View presenter = wrapper.getChildAt(0);
        if (presenter == null) return;

        if ("music-comment-panel".equals(panelId) || "comment-item-section".equals(panelId)) {
            CommentComposer.presenters.put(presenter, CommentComposerRole.INLINE);
        } else {
            CommentComposer.presenters.remove(presenter);
        }
    }

    /** The expanded editor owns a separate Elements wrapper and renders only after this mark. */
    public static void markExpandedCommentComposer(ViewGroup wrapper) {
        if (!isEnabled()) return;

        View presenter = wrapper.getChildAt(0);
        if (presenter != null) {
            CommentComposer.presenters.put(presenter, CommentComposerRole.EXPANDED);
        }
    }

    /** Leave the stock drawable, corner radius, states and ripple in place. */
    public static int styleCommentComposerFill(View presenter, int original) {
        if (!isEnabled() || presenter == null) return original;

        int shade = original & 0xFF;
        boolean opaqueMonochrome = (original >>> 24) == 0xFF && shade <= 0x80
                && (original & 0xFFFFFF) == shade * 0x010101;
        // The editor pill can be a 10% white overlay on the band, rather than an opaque fill.
        if (!opaqueMonochrome && original != 0x1AFFFFFF) return original;

        CommentComposerRole role = CommentComposer.presenters.get(presenter);
        if (role == CommentComposerRole.EXPANDED) {
            return switch (original) {
                case 0xFF212121 -> SURFACE;
                case 0xFF373737, 0x1AFFFFFF -> CONTROL_SURFACE;
                default -> original;
            };
        }
        if (role != CommentComposerRole.INLINE || !opaqueMonochrome) return original;

        // The near-black band and the lighter input pill need distinct surfaces.
        return shade <= 0x21 ? SURFACE : CONTROL_SURFACE;
    }

    private enum CommentComposerRole {
        INLINE, EXPANDED
    }

    private static final class CommentComposer {
        private static final Map<View, CommentComposerRole> presenters =
                Collections.synchronizedMap(new WeakHashMap<>());
    }

    private static final class ElementTextColors {
        private static final ForegroundColorSpan SPEED_DIAL_TITLE = new ForegroundColorSpan(FOREGROUND);
        private static final ForegroundColorSpan CARD_ROW_TITLE =
                new ForegroundColorSpan(MusicLightDetailHeader.PRIMARY);
        private static final ForegroundColorSpan ROW_ORDINAL = new ForegroundColorSpan(FOREGROUND);
        private static final ForegroundColorSpan COMMENT_COMPOSER = new ForegroundColorSpan(0xFF41464C);
    }

    /** Innertube ThemeStore's Light value is 1; keep the stock value for the dark presets. */
    public static int selectElementsTheme(int original) {
        return isEnabled() ? 1 : original;
    }

    static String getStartupDarkTheme() {
        String theme = startupTheme;
        return theme == null || VALUE.equals(theme) ? DrawableColorPatch.DEFAULT_DARK_THEME : theme;
    }

    /** Music-only setThemeColor hook; returns true when the shared color lookup can be skipped. */
    public static boolean applySharedTheme() {
        boolean light = isEnabled();
        BaseThemeUtils.updateMusicThemeStatus(!light);
        if (light) {
            BaseThemeUtils.setThemeLightColor(SURFACE);
            BaseThemeUtils.setThemeDarkColor(FOREGROUND);
        }
        return light;
    }
}
