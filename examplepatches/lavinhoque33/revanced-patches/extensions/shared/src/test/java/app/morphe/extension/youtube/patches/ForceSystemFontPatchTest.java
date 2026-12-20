/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.BOLD_ITALIC;
import static android.graphics.Typeface.NORMAL;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getElementsMarqueeHeadlineTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getMarqueeRoleTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getRegistryTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getSystemTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.isRegistryTypefaceAvailable;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.restoreElementsHeadingWeight;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.TypefaceSpan;
import android.text.style.URLSpan;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.patches.font.CustomFontPatch.FontSource;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ForceSystemFontPatchTest {
    private enum BundledFont {
        YOUTUBE_SANS_EXTRABOLD, ROBOTO_MONOSPACE, YOUTUBE_ICONS, NOTO_COLOR_EMOJI
    }

    @Before
    public void enableForceSystemFont() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.49.128";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        SharedYouTubeSettings.FONT_SOURCE.save(FontSource.SYSTEM);
    }

    @After
    public void resetForceSystemFont() {
        SharedYouTubeSettings.FONT_SOURCE.resetToDefault();
    }

    @Test
    public void marqueeVariationSettingsAreHonoredBeforeTheProviderLoads() {
        assertTrue(isRegistryTypefaceAvailable("youtube-marquee"));
        assertEquals(Typeface.create(Typeface.DEFAULT, 600, false),
                getRegistryTypeface("youtube-marquee", 400, NORMAL, "'opsz' 24, 'wdth' 25, 'wght' 600"));
        assertEquals(Typeface.create(Typeface.DEFAULT, 500, true),
                getRegistryTypeface("youtube-marquee", 400, NORMAL, "'wght' 500, 'ital' 1"));
    }

    @Test
    public void marqueeTypographyUsesLegacyRoleWeight() {
        assertEquals(700, getMarqueeRoleTypeface(700).getWeight()); // Default headline.
        assertEquals(900, getMarqueeRoleTypeface(900).getWeight()); // Heavy headline.
        assertEquals(300, getMarqueeRoleTypeface(300).getWeight()); // Default display.
        assertEquals(400, getMarqueeRoleTypeface(400).getWeight()); // Regular body.
    }

    @Test
    public void derivedBoldBitDoesNotTurnSemiboldIntoBold() {
        assertEquals(Typeface.create(Typeface.DEFAULT, 600, true),
                getRegistryTypeface("youtube-marquee", 600, BOLD_ITALIC, null));
        assertEquals(Typeface.create(Typeface.DEFAULT, 400, false),
                getRegistryTypeface("youtube_sans", 0, -1, null));
        assertEquals(Typeface.create(Typeface.DEFAULT, 700, false),
                getRegistryTypeface("youtube_sans", 0, BOLD, null));
    }

    @Test
    public void nonBrandFontsKeepStockResolutionAndLoadTiming() {
        for (String family : new String[]{"sans-serif", "press-start-2p", "monospace", "emoji", "icons"}) {
            assertFalse(isRegistryTypefaceAvailable(family));
            assertNull(getRegistryTypeface(family, 400, NORMAL, "'wght' 700"));
        }

        assertNull(getSystemTypeface(BundledFont.ROBOTO_MONOSPACE, NORMAL));
        assertNull(getSystemTypeface(BundledFont.YOUTUBE_ICONS, NORMAL));
        assertNull(getSystemTypeface(BundledFont.NOTO_COLOR_EMOJI, NORMAL));
    }

    @Test
    public void formattedRunsRestoreOnlyTheCondensedHeadlinePreset() {
        String headline = "'opsz' 20, 'wdth' 25, 'wght' 600";
        assertEquals(700, getElementsMarqueeHeadlineTypeface("YouTubeMarquee", 600, false, headline).getWeight());
        assertEquals(Typeface.create(Typeface.DEFAULT, 900, true),
                getElementsMarqueeHeadlineTypeface("YouTubeMarquee", 900, false, headline + ", 'slnt' -5"));

        assertNull(getElementsMarqueeHeadlineTypeface("YouTubeMarquee", 600, false, "'wght' 600"));
        assertNull(getElementsMarqueeHeadlineTypeface(
                "YouTubeMarquee", 600, false, "'opsz' 20, 'wdth' 100, 'wght' 600"));
        assertNull(getElementsMarqueeHeadlineTypeface(
                "YouTubeMarquee", 400, false, "'opsz' 24, 'wdth' 100, 'wght' 400"));
        assertNull(getElementsMarqueeHeadlineTypeface("YouTubeSans", 600, false, headline));
    }

    @Test
    public void pageAndShelfHeadingsDoNotChangeAdjacentMetadataOrButtons() {
        String page = "page_header_slim.eml-js-fe|1de0c3b0d63c21ab|page_header_inner_slim.eml-js-fe|"
                + "75e8e702e0d20b3d|ContainerType|";
        String shelf = "shelf_header.eml-fe|5a7f82b8d32f3bbd|"
                + "modern_type_shelf_header_content.eml-fe|ed59fd0b48cd717b|";
        String heading = "ContainerType|ContainerType|ContainerType|ContainerType|ContainerType|TextType|";
        String title = "Title";

        Spanned pageTitle = (Spanned) restoreElementsHeadingWeight(
                context(page + "page_header_title.eml-fe|5b2b0236feb2e26f|ContainerType|TextType|"), title);
        Spanned shelfTitle = (Spanned) restoreElementsHeadingWeight(context(shelf + heading), title);

        assertEquals(700, paintAt(pageTitle, 0, Typeface.DEFAULT).getTypeface().getWeight());
        assertEquals(700, paintAt(shelfTitle, 0, Typeface.DEFAULT).getTypeface().getWeight());
        assertSame(title, restoreElementsHeadingWeight(
                context(page + "content_metadata.eml-fe|2bc1df54e89a265b|ContainerType|TextType|"), title));
        assertSame(title, restoreElementsHeadingWeight(
                context(shelf + "button.eml-fe|5a7f82b8d32f3bbd|" + heading), title));
    }

    @Test
    public void shortsHeadingPreservesInlineFormattingAndLeavesTheDescriptionBodyAlone() {
        String header = "video_description_header.eml-fe|f2a97788503d91d3|CellType|ContainerType|";
        String text = "Heading #tag";
        SpannableString styled = new SpannableString(text);
        var link = new URLSpan("https://www.youtube.com/hashtag/tag");
        var color = new ForegroundColorSpan(Color.BLUE);
        var inlineFace = new TypefaceSpan(Typeface.create(Typeface.DEFAULT, 500, true));
        for (Object span : new Object[]{link, color, inlineFace}) {
            styled.setSpan(span, 8, styled.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        Spanned heading = (Spanned) restoreElementsHeadingWeight(context(header + "TextType|"), styled);
        assertEquals(text, heading.toString());
        assertEquals(700, paintAt(heading, 0, Typeface.DEFAULT).getTypeface().getWeight());
        assertEquals(900, paintAt(heading, 0, Typeface.create(Typeface.DEFAULT, 900, false)).getTypeface().getWeight());
        TextPaint inline = paintAt(heading, 8, Typeface.DEFAULT);
        assertEquals(700, inline.getTypeface().getWeight());
        assertTrue(inline.getTypeface().isItalic());
        assertEquals(8, heading.getSpanStart(link));
        assertEquals(styled.length(), heading.getSpanEnd(link));
        assertEquals(8, heading.getSpanStart(color));

        String body = "cell_description_body.eml-fe|5db772d56f2286f1|TextType|";
        assertSame(styled, restoreElementsHeadingWeight(context(body), styled));
        assertSame(styled, restoreElementsHeadingWeight(
                context(header + "factoids_row.eml-fe|a0a651b44e19c9fe|ContainerType|TextType|"), styled));
    }

    @Test
    public void disablingThePreferenceReturnsBrandFontsToStock() {
        assertEquals(Typeface.create(Typeface.DEFAULT, 800, false),
                getSystemTypeface(BundledFont.YOUTUBE_SANS_EXTRABOLD, NORMAL));

        SharedYouTubeSettings.FONT_SOURCE.save(FontSource.DEFAULT);

        assertFalse(isRegistryTypefaceAvailable("youtube-marquee"));
        assertNull(getMarqueeRoleTypeface(700));
        assertNull(getRegistryTypeface("youtube-marquee", 600, BOLD, null));
        assertNull(getSystemTypeface(BundledFont.YOUTUBE_SANS_EXTRABOLD, NORMAL));
        assertNull(getElementsMarqueeHeadlineTypeface(
                "YouTubeMarquee", 600, false, "'opsz' 20, 'wdth' 25, 'wght' 600"));
        String title = "Title";
        assertSame(title, restoreElementsHeadingWeight(
                context("page_header_title.eml-fe|5b2b0236feb2e26f|ContainerType|TextType|"), title));
    }

    private static TextPaint paintAt(Spanned text, int offset, Typeface base) {
        TextPaint paint = new TextPaint();
        paint.setTypeface(base);
        for (MetricAffectingSpan span : text.getSpans(offset, offset + 1, MetricAffectingSpan.class)) {
            span.updateMeasureState(paint);
        }
        return paint;
    }

    private record HeadingContext(StringBuilder path) implements ContextInterface {
        @Override public String patch_getIdentifier() { return null; }
        @Override public StringBuilder patch_getPathBuilder() { return path; }
        @Override public Integer patch_getHeightConstraint() { return null; }
        @Override public Object patch_getHorizontalCollectionSwipeProtector() { return null; }
    }

    private static ContextInterface context(String path) {
        return new HeadingContext(new StringBuilder(path));
    }
}
