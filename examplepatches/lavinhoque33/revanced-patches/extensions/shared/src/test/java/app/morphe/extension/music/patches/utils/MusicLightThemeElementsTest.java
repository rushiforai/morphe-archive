/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-25
 */

package app.morphe.extension.music.patches.utils;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.InsetDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.URLSpan;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class MusicLightThemeElementsTest {
    private static final String SHELF = "music_speed_dial_shelf.eml-js-fe|27cb8c57bfa90fa6|CellType|";
    private static final String TILE = "music_speed_dial_item.eml-fe|25ac56eecf77073|CellType|";
    private static final String TITLE = "ContainerType|ContainerType|ContainerType|TextType|";
    private static final String CARD = "music_container_card_shelf.eml-fe|d59f44ccf28b0a65|CellType|CollectionType|"
            + "music_container_card_item.eml-fe|3fa4584427d692cd|CellType|ContainerType|ContainerType|";
    private static final String CARD_ROW = "music_list_item.eml-fe|f396c6c35f61ad9|CellType|"
            + "ContainerType|ContainerType|ContainerType|ContainerType|";
    private static final String CARD_BUTTON = "music_circle_icon_button.eml-fe|f59e515705794870|button.eml-fe|"
            + "d9973e6a8af54f9e|button_inner.eml-fe|8be5e869fe890e20|ContainerType|ImageType|";

    @Before
    public void enableLight() {
        setStartupTheme(MusicLightTheme.VALUE);
    }

    @After
    public void resetTheme() {
        setStartupTheme(null);
    }

    @Test
    public void speedDialTitleReplacesOnlyTheStockForeground() {
        SpannableString stock = new SpannableString("Liked Music");
        ForegroundColorSpan stockForeground = new ForegroundColorSpan(Color.WHITE);
        StyleSpan bold = new StyleSpan(Typeface.BOLD);
        stock.setSpan(stockForeground, 0, stock.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        stock.setSpan(bold, 0, 5, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

        Spanned title = (Spanned) style(SHELF + TILE + TITLE, stock);
        assertEquals(stock.toString(), title.toString());
        ForegroundColorSpan[] colors = title.getSpans(0, title.length(), ForegroundColorSpan.class);
        assertEquals(1, colors.length);
        assertEquals(MusicLightTheme.FOREGROUND, colors[0].getForegroundColor());
        assertEquals(0, title.getSpanStart(colors[0]));
        assertEquals(title.length(), title.getSpanEnd(colors[0]));
        assertEquals(5, title.getSpanEnd(bold));
        assertEquals(Spanned.SPAN_INCLUSIVE_EXCLUSIVE, title.getSpanFlags(bold));
        assertEquals(0, stock.getSpanStart(stockForeground));
    }

    @Test
    public void speedDialMatchesPlainTitlesAcrossHashesButLeavesOtherNodesAlone() {
        String text = "Track title";
        String titlePath = SHELF + TILE + TITLE;
        Spanned title = (Spanned) style(titlePath, text);
        assertEquals(MusicLightTheme.FOREGROUND,
                title.getSpans(0, title.length(), ForegroundColorSpan.class)[0].getForegroundColor());
        assertSame(text, style(SHELF + "music_shelf_header.eml-fe|abc|CellType|TextType|", text));
        assertSame(text, style(SHELF + TILE + "ContainerType|ContainerType|ContainerType|ImageType|", text));
        assertSame(text, style("other_shelf.eml-fe|abc|CellType|" + TILE + TITLE, text));

        setStartupTheme("dark");
        assertSame(text, style(titlePath, text));
    }

    @Test
    public void homeCardRowTitlesTurnPaleWhileTheHeadingAndSubtitlesStayStock() {
        SpannableString stock = new SpannableString("LA SENAL");
        stock.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, stock.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Spanned title = (Spanned) style(CARD + CARD_ROW + "TextType|", stock);
        ForegroundColorSpan[] colors = title.getSpans(0, title.length(), ForegroundColorSpan.class);
        assertEquals(1, colors.length);
        assertEquals(0xFFF1F1F1, colors[0].getForegroundColor());

        String text = "Zericxxn, AVARU & HxllxrD";
        String subtitle = CARD + CARD_ROW + "ContainerType|badged_text.eml-fe|8ee1ba869f5e354f|TextType|";
        assertSame(text, style(subtitle, text));
        assertSame(text, style(CARD + "ContainerType|ContainerType|TextType|", text));
        assertSame(text, style("music_list_item.eml-fe|f396c6c35f61ad9|CellType|ContainerType|TextType|", text));

        setStartupTheme("dark");
        assertSame(text, style(CARD + CARD_ROW + "TextType|", text));
    }

    @Test
    public void homeCardPlayAndSaveGlyphsTurnPaleButRowMenusAreUntouched() {
        String play = CARD + "ContainerType|ContainerType|play_button.eml-fe|9a8b7c6d|music_circle_icon_button.eml-fe|"
                + "f59e515705794870|button.eml-fe|d9973e6a8af54f9e|button_inner.eml-fe|8be5e869fe890e20|"
                + "ContainerType|ImageType|";
        String save = CARD + "ContainerType|ContainerType|toggle_button.eml-fe|1a2b3c4d|toggle_button_inner.eml-fe|"
                + "5e6f7a8b|button.eml-fe|d9973e6a8af54f9e|button_inner.eml-fe|8be5e869fe890e20|"
                + "ContainerType|ImageType|";
        PaintedGlyph glyph = new PaintedGlyph();
        PorterDuffColorFilter pale = new PorterDuffColorFilter(0xFFF1F1F1, PorterDuff.Mode.SRC_IN);

        for (String path : new String[] { play, save }) {
            glyph.setColorFilter(new PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN));
            int role = MusicLightTheme.elementsGlyphRole(new StringBuilder(path));
            assertSame(glyph, MusicLightTheme.styleElementsGlyph(role, "yt_fill_play_vd_theme_24", glyph));
            assertEquals(pale, glyph.getColorFilter());
        }

        assertEquals(0, MusicLightTheme.elementsGlyphRole(new StringBuilder(CARD + CARD_ROW + CARD_BUTTON)));
        assertEquals(0, MusicLightTheme.elementsGlyphRole(
                new StringBuilder("other_shelf.eml-fe|abc|CellType|ContainerType|play_button.eml-fe|abc|ImageType|")));
    }

    @Test
    public void onlyTheCommentsFooterGetsLightFillsAndHint() {
        FrameLayout wrapper = new FrameLayout(RuntimeEnvironment.getApplication());
        View presenter = new View(wrapper.getContext());
        View other = new View(wrapper.getContext());
        wrapper.addView(presenter);
        wrapper.addView(other);

        String hint = "Share your thoughts…";
        int band = 0xFF212121;
        int pill = 0xFF363636;
        int logo = 0xFF002040;
        MusicLightTheme.markCommentComposer(wrapper, "music-comment-panel");
        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.styleCommentComposerFill(presenter, band));
        assertEquals(MusicLightTheme.CONTROL_SURFACE, MusicLightTheme.styleCommentComposerFill(presenter, pill));
        assertEquals(logo, MusicLightTheme.styleCommentComposerFill(presenter, logo));
        assertEquals(0x80212121, MusicLightTheme.styleCommentComposerFill(presenter, 0x80212121));
        assertEquals(pill, MusicLightTheme.styleCommentComposerFill(other, pill));
        assertSame(hint, MusicLightTheme.styleElementsText(null, other, hint));
        Spanned styledHint = (Spanned) MusicLightTheme.styleElementsText(null, presenter, hint);
        assertEquals(hint, styledHint.toString());
        assertEquals(0xFF41464C,
                styledHint.getSpans(0, hint.length(), ForegroundColorSpan.class)[0].getForegroundColor());

        MusicLightTheme.markCommentComposer(wrapper, "other-panel");
        assertEquals(pill, MusicLightTheme.styleCommentComposerFill(presenter, pill));
        assertSame(hint, MusicLightTheme.styleElementsText(null, presenter, hint));
    }

    @Test
    public void expandedCommentEditorKeepsDisclosureLinksReadableAndClickable() {
        FrameLayout wrapper = new FrameLayout(RuntimeEnvironment.getApplication());
        View editor = new View(wrapper.getContext());
        wrapper.addView(editor);
        MusicLightTheme.markExpandedCommentComposer(wrapper);

        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.styleCommentComposerFill(editor, 0xFF212121));
        assertEquals(MusicLightTheme.CONTROL_SURFACE, MusicLightTheme.styleCommentComposerFill(editor, 0x1AFFFFFF));
        assertEquals(Color.RED, MusicLightTheme.styleCommentComposerFill(editor, Color.RED));

        SpannableString disclosure = new SpannableString("Read these terms");
        URLSpan link = new URLSpan("https://example.org/terms");
        int flags = Spanned.SPAN_EXCLUSIVE_INCLUSIVE;
        disclosure.setSpan(link, 11, 16, flags);
        disclosure.setSpan(new ForegroundColorSpan(0xFF3EA6FF), 11, 16, flags);
        assertSame(disclosure, MusicLightTheme.styleElementsText(null, wrapper, disclosure));

        Spanned result = (Spanned) MusicLightTheme.styleElementsText(null, editor, disclosure);
        assertSame(link, result.getSpans(11, 16, URLSpan.class)[0]);
        ForegroundColorSpan foreground = result.getSpans(11, 16, ForegroundColorSpan.class)[0];
        assertEquals(0xFF065FD4, foreground.getForegroundColor());
        assertEquals(11, result.getSpanStart(foreground));
        assertEquals(16, result.getSpanEnd(foreground));
        assertEquals(flags, result.getSpanFlags(foreground));

        setStartupTheme("modern_youtube");
        assertSame(disclosure, MusicLightTheme.styleElementsText(null, editor, disclosure));
        assertEquals(0xFF212121, MusicLightTheme.styleCommentComposerFill(editor, 0xFF212121));
    }

    @Test
    public void coverHeadingRestoresBothForegroundRolesWithoutDisturbingLinks() {
        String header = "music_page_header.eml-js-fe|62e1e0b1106bdf99|ContainerType|TextType|";
        SpannableString byline = new SpannableString("Author · 1M views");
        URLSpan link = new URLSpan("https://example.org/author");
        int flags = Spanned.SPAN_EXCLUSIVE_INCLUSIVE;
        byline.setSpan(link, 0, 6, flags);
        byline.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, 6, flags);
        byline.setSpan(new ForegroundColorSpan(0xFF606060), 6, byline.length(), flags);

        Spanned result = (Spanned) style(header, byline);
        assertEquals(0xFFF1F1F1, result.getSpans(0, 6, ForegroundColorSpan.class)[0].getForegroundColor());
        assertEquals(0xFFAAAAAA, result.getSpans(6, result.length(), ForegroundColorSpan.class)[0]
                .getForegroundColor());
        assertSame(link, result.getSpans(0, 6, URLSpan.class)[0]);
        assertEquals(flags, result.getSpanFlags(link));
        assertSame(byline, style("music_shelf_header.eml-fe|rollout|TextType|", byline));
        assertSame(byline, style(header + "play_button.eml-fe|rollout|TextType|", byline));

        setStartupTheme("modern_youtube");
        assertSame(byline, style(header, byline));
    }

    @Test
    public void coverHeaderIsRecognizedByEveryTemplateNameAndOnlyByItsOwnComponent() {
        for (String name : new String[] {"music_page_header.eml-js-fe|62e1e0b1106bdf99", "music_page_header.eml|62e1",
                "music_page_header.e-js-fe|62e1e0b1106bdf99", "music_page_header.e|62e1",
                "music_page_header.e-w|62e1"}) {
            assertTrue(name, isCover(name + "|ContainerType|TextType|"));
            assertTrue(name, isCover("music_browse.e|1|CellType|" + name + "|ContainerType|TextType|"));
            assertFalse(name, isCover(name + "|ContainerType|play_button.e|1|TextType|"));
        }
        for (String name : new String[] {"music_page_header.element|62e1", "music_page_header.eml_x|62e1",
                "music_page_header_slim.e|62e1", "x_music_page_header.e|62e1"}) {
            assertFalse(name, isCover(name + "|ContainerType|TextType|"));
        }
        assertFalse(isCover("music_page_header.e"));
        assertFalse(MusicLightDetailHeader.isCoverHeader(null));

        SpannableString byline = new SpannableString("Author · 1M views");
        byline.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, 6, Spanned.SPAN_EXCLUSIVE_INCLUSIVE);
        Spanned result = (Spanned) style("music_page_header.e-js-fe|62e1e0b1106bdf99|ContainerType|TextType|", byline);
        assertEquals(0xFFF1F1F1, result.getSpans(0, 6, ForegroundColorSpan.class)[0].getForegroundColor());
    }

    private static boolean isCover(String path) {
        return MusicLightDetailHeader.isCoverHeader(new StringBuilder(path));
    }

    @Test
    public void coverGlyphPaletteExcludesArtworkAndPlay() {
        PaintedGlyph shuffle = new PaintedGlyph();
        MusicLightDetailHeader.styleGlyph("yt_outline_experimental_shuffle_vd_theme_24", shuffle);
        assertEquals(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN), shuffle.filter);

        PaintedGlyph play = new PaintedGlyph();
        MusicLightDetailHeader.styleGlyph("yt_fill_experimental_play_vd_theme_24", play);
        assertNull(play.filter);
        MusicLightDetailHeader.styleGlyph(null, play);
        assertNull(play.filter);
    }

    @Test
    public void libraryChipsKeepBothOfflineAndSelectedLabelsReadable() {
        FrameLayout header = new FrameLayout(RuntimeEnvironment.getApplication());
        header.setTag("morphe_light_library_chip_header");
        View chip = new View(header.getContext());
        header.addView(chip);
        StringBuilder path = new StringBuilder("chip_bar.eml-js-fe|chip.eml-fe|TextType|");
        SpannableString label = new SpannableString("Downloads");
        label.setSpan(new ForegroundColorSpan(0xFFF1F1F1), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Spanned styled = (Spanned) MusicLightTheme.styleElementsText(path, chip, label);
        assertEquals(MusicLightTheme.FOREGROUND,
                styled.getSpans(0, label.length(), ForegroundColorSpan.class)[0].getForegroundColor());
        assertSame(label, MusicLightTheme.styleElementsText(path, new View(header.getContext()), label));

        SpannableString selected = new SpannableString("Downloads");
        selected.setSpan(new ForegroundColorSpan(Color.WHITE), 0, selected.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertSame(selected, MusicLightTheme.styleElementsText(path, chip, selected));

        setStartupTheme("modern_youtube");
        assertSame(label, MusicLightTheme.styleElementsText(path, chip, label));
    }

    @Test
    public void playlistAndAlbumChipStripsUseTheSameChipHostAsTheLibrary() {
        FrameLayout header = new FrameLayout(RuntimeEnvironment.getApplication());
        header.setTag("morphe_light_detail_chip_header");
        View chip = new View(header.getContext());
        header.addView(chip);
        StringBuilder path = new StringBuilder("chip_bar.eml-js-fe|chip.eml-fe|TextType|");
        SpannableString label = new SpannableString("Party");
        label.setSpan(new ForegroundColorSpan(0xFFF1F1F1), 0, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        assertTrue(MusicLightTheme.isChipHeaderHost(chip));
        Spanned styled = (Spanned) MusicLightTheme.styleElementsText(path, chip, label);
        assertEquals(MusicLightTheme.FOREGROUND,
                styled.getSpans(0, label.length(), ForegroundColorSpan.class)[0].getForegroundColor());

        header.setTag("morphe_light_other_header");
        assertFalse(MusicLightTheme.isChipHeaderHost(chip));
        assertSame(label, MusicLightTheme.styleElementsText(path, chip, label));
    }

    @Test
    public void albumBodyHostIsTheTaggedAncestorOnly() {
        FrameLayout body = new FrameLayout(RuntimeEnvironment.getApplication());
        View row = new View(body.getContext());
        body.addView(row);

        assertFalse(MusicLightTheme.isDetailBodyHost(row));
        body.setTag(MusicLightTheme.DETAIL_BODY_TAG);
        assertTrue(MusicLightTheme.isDetailBodyHost(row));
        assertFalse(MusicLightTheme.isDetailBodyHost(new View(body.getContext())));
        assertFalse(MusicLightTheme.isDetailBodyHost(null));
    }

    @Test
    public void albumBodyFillsTurnSurfaceWhileTheHeaderAndOtherPagesKeepTheirBlack() {
        FrameLayout body = new FrameLayout(RuntimeEnvironment.getApplication());
        body.setTag(MusicLightTheme.DETAIL_BODY_TAG);
        View row = new View(body.getContext());
        body.addView(row);
        FrameLayout chips = new FrameLayout(body.getContext());
        chips.setTag(MusicLightTheme.DETAIL_CHIP_HEADER_TAG);
        View chip = new View(body.getContext());
        chips.addView(chip);
        View header = new View(body.getContext());
        ColorDrawable inner = new ColorDrawable();
        InsetDrawable wrapper = new InsetDrawable(inner, 0);
        wrapper.setCallback(row);

        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.lithoFillColor(fillOf(row), 0xFF000000));
        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.lithoFillColor(fillOf(row), 0xFF030303));
        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.lithoFillColor(inner, 0xFF000000));
        assertSame(wrapper, inner.getCallback());
        assertEquals(0xFF212121, MusicLightTheme.lithoFillColor(fillOf(row), 0xFF212121));
        // The chip strip keeps converting only the 030303 swatch, as before.
        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.lithoFillColor(fillOf(chip), 0xFF030303));
        assertEquals(0xFF000000, MusicLightTheme.lithoFillColor(fillOf(chip), 0xFF000000));
        assertEquals(0xFF000000, MusicLightTheme.lithoFillColor(fillOf(header), 0xFF000000));
        assertEquals(0xFF030303, MusicLightTheme.lithoFillColor(new ColorDrawable(), 0xFF030303));
    }

    @Test
    public void activityRowFillsTurnSurfaceByPathAndOnlyForTheStockBlacks() {
        String cell = "activity_feed_item.eml-fe|754ecac971c0631d|CellType|";
        String container = cell + "activity_feed_item_internal.eml-fe|8617aa363663e0d4|ContainerType|";

        assertEquals(MusicLightTheme.SURFACE, MusicLightTheme.styleElementsFill(new StringBuilder(cell), 0xFF000000));
        assertEquals(MusicLightTheme.SURFACE,
                MusicLightTheme.styleElementsFill(new StringBuilder(container), 0xFF000000));
        assertEquals(MusicLightTheme.SURFACE,
                MusicLightTheme.styleElementsFill(new StringBuilder(container), 0xFF030303));
        assertEquals(0xFF212121, MusicLightTheme.styleElementsFill(new StringBuilder(container), 0xFF212121));
        assertEquals(0x80000000, MusicLightTheme.styleElementsFill(new StringBuilder(container), 0x80000000));

        // Other pages keep their black: the dark Home cards expect it under their pale text.
        assertEquals(0xFF000000, MusicLightTheme.styleElementsFill(new StringBuilder(SHELF + TILE), 0xFF000000));
        assertEquals(0xFF000000, MusicLightTheme.styleElementsFill(new StringBuilder("x" + cell), 0xFF000000));
        assertEquals(0xFF000000, MusicLightTheme.styleElementsFill(null, 0xFF000000));
    }

    @Test
    public void albumTrackNumbersTurnDarkWithoutAViewAndOnlyForDigitRowOverlays() {
        String row = "music_list_item_wrapper.eml-js-fe|3fe91699930e6699|CellType|music_swipeable_row.eml-js-fe|"
                + "55453396ab3ad8eb|ContainerType|525000006|ContainerType|music_list_item.eml-fe|f396c6c35f61ad9|"
                + "CellType|ContainerType|ContainerType|ContainerType|ContainerType|music_overlay.eml-fe|"
                + "1b05e6fa09194b20|ContainerType|ContainerType|TextType|";

        Spanned styled = (Spanned) style(row, "12");
        assertEquals(MusicLightTheme.FOREGROUND,
                styled.getSpans(0, 2, ForegroundColorSpan.class)[0].getForegroundColor());

        CharSequence duration = "3:45";
        assertSame(duration, style(row, duration));
        CharSequence number = "12";
        // The disabled first row has no swipe wrapper.
        Spanned first = (Spanned) style(row.replace("music_swipeable_row.eml-js-fe|55453396ab3ad8eb|"
                + "ContainerType|525000006|ContainerType|", ""), number);
        assertEquals(MusicLightTheme.FOREGROUND,
                first.getSpans(0, 2, ForegroundColorSpan.class)[0].getForegroundColor());
        // A thumbnail overlay on a Home card keeps its stock color.
        assertSame(number, style(row.replace("music_list_item_wrapper.eml-js-fe|3fe91699930e6699|CellType|",
                "music_horizontal_shelf.eml-fe|1|CellType|"), number));
        assertSame(number, style(row.replace("|music_overlay.eml-fe|1b05e6fa09194b20|ContainerType|ContainerType|",
                "|ContainerType|ContainerType|"), number));

        setStartupTheme("dark");
        assertSame(number, style(row, number));
    }

    @Test
    public void coverHeaderFadesOnlyThroughItsTagAndOnlyInLight() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout header = new FrameLayout(activity);
        header.setTag(MusicLightDetailHeader.COVER_HEADER_TAG);
        View title = new View(activity);
        header.addView(title);
        FrameLayout filled = new FrameLayout(activity);
        filled.setTag(MusicLightDetailHeader.COVER_HEADER_TAG);
        View strip = new View(activity);
        filled.addView(strip);
        FrameLayout other = new FrameLayout(activity);
        View otherTitle = new View(activity);
        other.addView(otherTitle);
        activity.addContentView(header, new FrameLayout.LayoutParams(100, 100));
        activity.addContentView(filled, new FrameLayout.LayoutParams(100, 100));
        activity.addContentView(other, new FrameLayout.LayoutParams(100, 100));
        StringBuilder path = new StringBuilder("music_page_header.eml-js-fe|1297625f3ce3ecd3|ContainerType|TextType|");

        MusicLightTheme.styleElementsText(path, otherTitle, "Liked Music");
        MusicLightTheme.lithoFillColor(fillOf(otherTitle), 0xFF030303);
        MusicLightTheme.styleElementsText(path, null, "Liked Music");
        ShadowLooper.idleMainLooper();
        assertNull(other.getForeground());
        assertNull(header.getForeground());

        MusicLightTheme.styleElementsText(path, title, "Liked Music");
        // The header fills keep their dark color: the artwork and the pale text sit on them.
        assertEquals(0xFF030303, MusicLightTheme.lithoFillColor(fillOf(strip), 0xFF030303));
        ShadowLooper.idleMainLooper();
        assertTrue(header.getForeground() instanceof MusicLightDetailHeader.SurfaceFade);
        assertTrue(filled.getForeground() instanceof MusicLightDetailHeader.SurfaceFade);

        setStartupTheme("dark");
        FrameLayout dark = new FrameLayout(activity);
        dark.setTag(MusicLightDetailHeader.COVER_HEADER_TAG);
        View darkTitle = new View(activity);
        dark.addView(darkTitle);
        activity.addContentView(dark, new FrameLayout.LayoutParams(100, 100));
        MusicLightTheme.styleElementsText(path, darkTitle, "Liked Music");
        ShadowLooper.idleMainLooper();
        assertNull(dark.getForeground());
    }

    @Test
    public void headerFadeEasesInAndEndsInTheFullSurface() {
        assertEquals(0, MusicLightDetailHeader.SurfaceFade.fadeAlpha(0f));
        assertEquals(255, MusicLightDetailHeader.SurfaceFade.fadeAlpha(1f));
        // Barely visible over the action glyphs, which sit in the upper half of the band.
        assertTrue(MusicLightDetailHeader.SurfaceFade.fadeAlpha(0.5f) <= 40);
        int previous = -1;
        for (int step = 0; step <= 12; step++) {
            int alpha = MusicLightDetailHeader.SurfaceFade.fadeAlpha(step / 12f);
            assertTrue(alpha >= previous);
            previous = alpha;
        }
    }

    @Test
    public void newFromCardTextTurnsPaleWhileTheSubtitleHeadingAndOtherCardsStay() {
        String card = "music_action_card_shelf.eml-fe|506fd1573317eed2|CellType|"
                + "music_horizontal_action_card.eml-fe|21f460b1a61c3e3f|ContainerType|ContainerType|"
                + "ContainerType|ContainerType|TextType|";
        SpannableString title = new SpannableString("FUNK MAGNO");
        title.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, title.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        SpannableString mixed = new SpannableString("FUNK MAGNO EP");
        int flags = Spanned.SPAN_EXCLUSIVE_INCLUSIVE;
        mixed.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, 10, flags);
        mixed.setSpan(new ForegroundColorSpan(0xFFADADAD), 10, mixed.length(), flags);
        mixed.setSpan(new StyleSpan(Typeface.BOLD), 0, 10, flags);

        Spanned styledTitle = (Spanned) style(card, title);
        assertEquals(title.toString(), styledTitle.toString());
        assertEquals(0xFFF1F1F1,
                styledTitle.getSpans(0, title.length(), ForegroundColorSpan.class)[0].getForegroundColor());

        Spanned styledMixed = (Spanned) style(card, mixed);
        ForegroundColorSpan[] colors = styledMixed.getSpans(0, mixed.length(), ForegroundColorSpan.class);
        assertEquals(2, colors.length);
        assertEquals(0xFFF1F1F1, styledMixed.getSpans(0, 10, ForegroundColorSpan.class)[0].getForegroundColor());
        assertEquals(0xFFADADAD, styledMixed.getSpans(10, mixed.length(), ForegroundColorSpan.class)[0]
                .getForegroundColor());
        assertEquals(flags, styledMixed.getSpanFlags(styledMixed.getSpans(0, 10, ForegroundColorSpan.class)[0]));
        assertEquals(Typeface.BOLD, styledMixed.getSpans(0, 10, StyleSpan.class)[0].getStyle());

        SpannableString orange = new SpannableString("Match your taste");
        orange.setSpan(new ForegroundColorSpan(0xFFFF8A3D), 0, orange.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertSame(orange, style(card, orange));
        String plain = "No spans";
        assertSame(plain, style(card, plain));
        assertSame(title, style("music_action_card_shelf.eml-fe|506fd1573317eed2|CellType|"
                + "music_shelf_header.eml-fe|abc|ContainerType|TextType|", title));
        assertSame(title, style(card + "ImageType|", title));
        assertSame(title, style("music_welcome_card_carousel.eml-fe|d626|CellType|CollectionType|CellType|"
                + "music_horizontal_action_card.eml-fe|a244|ContainerType|ContainerType|TextType|", title));

        setStartupTheme("dark");
        assertSame(title, style(card, title));
    }

    @Test
    public void dailyDiscoverCardTextTurnsPaleButHeadingCaptionTeaserAndOtherShelvesStay() {
        String card = "music_horizontal_shelf.eml-fe|2d51232d0f6fc603|CellType|CollectionType|"
                + "music_list_item_card.eml-fe|906bffcf533d4b35|CellType|ContainerType|";
        String item = card + "music_list_item.eml-fe|f396c6c35f61ad9|CellType|";
        String title = item + "ContainerType|ContainerType|ContainerType|ContainerType|TextType|";
        String subtitle = item + "ContainerType|ContainerType|ContainerType|ContainerType|ContainerType|"
                + "badged_text.eml-fe|7ad1|TextType|";
        SpannableString name = new SpannableString("Sweet but Psycho");
        name.setSpan(new ForegroundColorSpan(MusicLightTheme.FOREGROUND), 0, name.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        SpannableString byline = new SpannableString("Ava Max \u2022 2.2B plays");
        byline.setSpan(new ForegroundColorSpan(0xFF606060), 0, byline.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Spanned styledName = (Spanned) style(title, name);
        assertEquals(name.toString(), styledName.toString());
        assertEquals(0xFFF1F1F1,
                styledName.getSpans(0, name.length(), ForegroundColorSpan.class)[0].getForegroundColor());
        Spanned styledByline = (Spanned) style(subtitle, byline);
        assertEquals(0xFFAAAAAA,
                styledByline.getSpans(0, byline.length(), ForegroundColorSpan.class)[0].getForegroundColor());

        SpannableString orange = new SpannableString("Match your taste");
        orange.setSpan(new ForegroundColorSpan(0xFFFF8A3D), 0, orange.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertSame(orange, style(title, orange));
        String plain = "No spans";
        assertSame(plain, style(title, plain));
        assertSame(name, style(card + "ContainerType|TextType|", name));
        assertSame(name, style(item + "ContainerType|ImageType|", name));
        assertSame(name, style(card + "ContainerType|music_comment_teaser_card.eml-fe|b1|ContainerType|"
                + "music_list_item.eml-fe|c2|CellType|ContainerType|TextType|", name));
        assertSame(name, style("music_horizontal_shelf.eml-fe|2d51232d0f6fc603|CellType|"
                + "music_shelf_header.eml-fe|ea5638087b264c17|ContainerType|TextType|", name));
        assertSame(name, style("music_list_item_shelf.eml-fe|e1|CellType|CollectionType|"
                + "music_list_item.eml-fe|f396c6c35f61ad9|CellType|ContainerType|TextType|", name));

        setStartupTheme("dark");
        assertSame(name, style(title, name));
    }

    @Test
    public void sortFilterPillTitleAndChevronTurnDarkOnlyInLight() {
        TextView title = new TextView(RuntimeEnvironment.getApplication());
        title.setTextColor(0xFFFFFFFF);

        MusicLightTheme.styleSortFilterTitle(title);
        assertEquals(MusicLightTheme.FOREGROUND, title.getCurrentTextColor());
        assertEquals(MusicLightTheme.FOREGROUND, MusicLightTheme.sortFilterColor(0xFFFFFFFF));

        setStartupTheme("dark");
        title.setTextColor(0xFFFFFFFF);
        MusicLightTheme.styleSortFilterTitle(title);
        assertEquals(0xFFFFFFFF, title.getCurrentTextColor());
        assertEquals(0xFFFFFFFF, MusicLightTheme.sortFilterColor(0xFFFFFFFF));
    }

    @Test
    public void newFromCardPlayGlyphTurnsPaleButArtworkAndFriendsCardButtonStay() {
        String shelf = "music_action_card_shelf.eml-fe|506fd1573317eed2|CellType|"
                + "music_horizontal_action_card.eml-fe|21f460b1a61c3e3f|ContainerType|ContainerType|"
                + "ContainerType|ContainerType|";
        String play = shelf + "music_circle_icon_button.eml-fe|70c547b9279d787c|button.eml-fe|bd2e5ce0410ca826|"
                + "button_inner.eml-fe|7ce0c6ee8df07bed|ContainerType|ImageType|";
        String friends = "music_action_card_shelf.eml-fe|2866abd248760419|CellType|"
                + "music_horizontal_action_card.eml-fe|723c26830b5acee5|ContainerType|ContainerType|ContainerType|"
                + "ContainerType|button.eml-fe|d9973e6a8af54f9e|button_inner.eml-fe|8be5e869fe890e20|"
                + "ContainerType|ContainerType|ImageType|";
        PaintedGlyph glyph = new PaintedGlyph();
        glyph.setColorFilter(new PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN));

        int role = MusicLightTheme.elementsGlyphRole(new StringBuilder(play));
        assertSame(glyph, MusicLightTheme.styleElementsGlyph(role, "yt_fill_play_vd_theme_24", glyph));
        assertEquals(new PorterDuffColorFilter(0xFFF1F1F1, PorterDuff.Mode.SRC_IN), glyph.getColorFilter());

        assertEquals(0, MusicLightTheme.elementsGlyphRole(new StringBuilder(friends)));
        assertEquals(0, MusicLightTheme.elementsGlyphRole(new StringBuilder(shelf + "ImageType|")));
        assertEquals(0, MusicLightTheme.elementsGlyphRole(new StringBuilder(
                "music_action_card_shelf.eml-fe|506fd1573317eed2|CellType|music_shelf_header.eml-fe|abc|"
                        + "music_circle_icon_button.eml-fe|abc|button.eml-fe|abc|ImageType|")));
    }

    @Test
    public void exploreHeaderKeepsTheStockColorOutsideTheLightTheme() {
        setStartupTheme("dark");
        assertEquals(0x7f060fa8, MusicLightTheme.exploreHeaderColorResource(0x7f060fa8));
    }

    @Test
    public void playerRatingPaletteReplacesOnlyPaleRatingGlyphs() {
        StringBuilder path = new StringBuilder(
                "video_action_bar.eml-js-fe|segmented_like_dislike_button.eml-js-fe|ImageType|");
        int role = MusicLightTheme.elementsGlyphRole(path);
        PaintedGlyph rating = new PaintedGlyph();
        String like = "yt_outline_experimental_thumb_up_vd_theme_24";
        String dislike = "yt_outline_experimental_thumb_down_vd_theme_24";
        PorterDuffColorFilter readable = new PorterDuffColorFilter(0xFF5F6368, PorterDuff.Mode.SRC_IN);
        rating.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN));

        assertSame(rating, MusicLightTheme.styleElementsGlyph(role, like, rating));
        assertEquals(readable, rating.getColorFilter());

        rating.setColorFilter(new PorterDuffColorFilter(0xFFF1F1F1, PorterDuff.Mode.SRC_IN));
        MusicLightTheme.styleElementsGlyph(role, dislike, rating);
        assertEquals(readable, rating.getColorFilter());

        PorterDuffColorFilter online = new PorterDuffColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN);
        rating.setColorFilter(online);
        MusicLightTheme.styleElementsGlyph(role, like, rating);
        assertSame(online, rating.getColorFilter());

        PorterDuffColorFilter elsewhere = new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
        rating.setColorFilter(elsewhere);
        MusicLightTheme.styleElementsGlyph(MusicLightTheme.elementsGlyphRole(new StringBuilder("like_button.")),
                like, rating);
        assertSame(elsewhere, rating.getColorFilter());
    }

    @Test
    public void queueTitleRestoresLightTextOnlyWithTheLightTheme() {
        TextView title = new TextView(RuntimeEnvironment.getApplication());
        title.setTextColor(MusicLightTheme.FOREGROUND);
        MusicLightTheme.styleQueueTitle(title);
        assertEquals(0xFFFFFFFE, title.getCurrentTextColor());

        setStartupTheme("dark");
        title.setTextColor(0xFFDADADA);
        MusicLightTheme.styleQueueTitle(title);
        assertEquals(0xFFDADADA, title.getCurrentTextColor());
    }

    private static final class PaintedGlyph extends ColorDrawable {
        private ColorFilter filter;

        @Override
        public void setColorFilter(ColorFilter filter) {
            this.filter = filter;
        }

        @Override
        public ColorFilter getColorFilter() {
            return filter;
        }
    }

    private static CharSequence style(String path, CharSequence text) {
        return MusicLightTheme.styleElementsText(new StringBuilder(path), null, text);
    }

    private static void setStartupTheme(String value) {
        ReflectionHelpers.setStaticField(MusicLightTheme.class, "startupTheme", value);
    }

    private static ColorDrawable fillOf(View host) {
        ColorDrawable fill = new ColorDrawable();
        fill.setCallback(host);
        return fill;
    }
}
