package app.yydarlinker.aicaptions.overlay;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.graphics.Typeface;
import android.os.Looper;
import android.text.Layout;

import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BilingualCaptionPresentationTest {
    @Test
    public void all135CommittedPagesKeepTheirLinesWhenShapedForTwoRows() throws Exception {
        Path trace = Path.of(System.getProperty("caption.project.root"),
                "translation-core/src/test/resources/wave4a/display-timeline.tsv");
        var pages = Files.readAllLines(trace);
        assertEquals(135, pages.size());
        var spec = CaptionRenderSpec.LEGACY;
        for (String page : pages) {
            String caption = page.split("\t", 4)[3];
            Layout committed = spec.layout(caption, 44, 930);
            Layout dual = CaptionStyledView.shapePrimary(committed, 980, 42,
                    spec.withTypeface(Typeface.SERIF));
            assertEquals(page, committed.getLineCount(), dual.getLineCount());
            for (int line = 0; line < committed.getLineCount(); line++) {
                assertEquals(page, line(committed, line), line(dual, line));
            }
        }
    }

    @Test
    public void oneLineAuxiliaryTruncationDoesNotCutAGrapheme() {
        var spec = CaptionRenderSpec.LEGACY;
        String first = "e\u0301";
        int width = (int) Math.ceil(spec.paint(40).measureText(first + "…"));
        assertEquals(first + "…", CaptionStyledView.ellipsizeAuxiliary(first + "MMMM", spec, 40, width));
    }

    @Test
    public void auxiliaryWrapsNaturallyUntilTheSecondLineIsFull() {
        var spec = CaptionRenderSpec.LEGACY;
        String sentence = "One short line and a second one";
        int width = (int) Math.ceil(spec.paint(28).measureText("One short line and"));
        var full = CaptionStyledView.shapeAuxiliary(sentence, spec, 28, width, 2);
        assertEquals(2, full.getLineCount());
        assertEquals(sentence, full.getText().toString());
        var clipped = CaptionStyledView.shapeAuxiliary(sentence.repeat(4), spec, 28, width, 2);
        assertEquals(2, clipped.getLineCount());
        assertTrue(clipped.getText().toString().endsWith("…"));
    }

    @Test
    public void translatedAnchorKeepsItsMeasuredStackAndCollapsesOnAnEmptyOrOversizeRow() {
        var context = RuntimeEnvironment.getApplication();
        var anchor = new CaptionOverlay.CaptionAnchor(context);
        var text = new CaptionStyledView(context);
        anchor.addView(text);
        text.setText("Primary caption");
        text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 40);
        text.measure(android.view.View.MeasureSpec.makeMeasureSpec(360, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED));
        text.layout(0, 0, 360, text.getMeasuredHeight());
        var committed = text.getLayout();
        var row = app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row.BASE;
        var single = new app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Mode(
                row, row, 100, -1, 100, true, -1);
        var dual = new app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Mode(
                row, row, 125, 80, 100, true, -1);
        var style = new app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance(single, dual, true, false, 8);
        assertTrue(text.prepareBilingual(360, "Second row", "en", CaptionRenderSpec.LEGACY,
                style, Typeface.DEFAULT, Typeface.DEFAULT));
        assertTrue(text.setBilingualSpace(300, 1));
        int height = text.stackHeight();
        assertTrue(height > text.getHeight());
        assertSame(anchor, text.getParent());
        assertFalse(text.prepareBilingual(360, "Second row", "en", CaptionRenderSpec.LEGACY,
                style, Typeface.DEFAULT, Typeface.DEFAULT));
        var host = new android.widget.FrameLayout(context);
        host.addView(anchor);
        for (int frame = 0; frame <= 10; frame++) {
            CaptionPresentationDecision.translate(host, anchor, 10, 200 - frame * 5);
            assertSame(committed, text.getLayout());
            assertEquals(height, text.stackHeight());
        }
        assertEquals(150, anchor.getTranslationY(), .01f);
        assertTrue(text.prepareBilingual(360, "This auxiliary sentence uses two lines when space permits",
                "en", CaptionRenderSpec.LEGACY, style, Typeface.DEFAULT, Typeface.DEFAULT));
        text.setBilingualSpace(300, 1);
        int expanded = text.stackHeight();
        assertTrue(expanded > height);
        assertTrue(text.setBilingualSpace(expanded - 1, 1));
        assertTrue(text.bilingualVisible());
        assertEquals(height, text.stackHeight());
        assertTrue(text.setBilingualSpace(height - 1, 1));
        assertFalse(text.bilingualVisible());
        assertTrue(text.setBilingualSpace(300, 1));
        assertTrue(text.prepareBilingual(360, "", "en", CaptionRenderSpec.LEGACY,
                style, Typeface.DEFAULT, Typeface.DEFAULT));
        assertFalse(text.bilingualVisible());
        assertSame(committed, text.getLayout());
    }

    @Test
    public void independentRowsResolveTwoImportedFonts() throws Exception {
        var context = RuntimeEnvironment.getApplication();
        Path directory = Files.createDirectories(context.getFilesDir().toPath().resolve("caption_fonts"));
        copyFont("Arvo-Regular.ttf", directory.resolve("1024_primary.ttf"));
        copyFont("Roboto-Regular.ttf", directory.resolve("2048_secondary.ttf"));
        ReflectionHelpers.callStaticMethod(MorpheCaptionStyleMirror.class, "overrideCapabilityForTests",
                ReflectionHelpers.ClassParameter.from(Boolean.class, true));
        var preferences = context.getSharedPreferences("morphe_prefs", 0);
        preferences.edit().putBoolean("morphe_bilingual_caption_independent", true)
                .putString("morphe_bilingual_caption_style_profile", "1,1024,-1,-1,-1,-1,-1,-1,-1,-1")
                .putString("morphe_bilingual_secondary_caption_style", "1,2048,-1,-1,-1,-1,-1,-1,-1,-1")
                .apply();
        try {
            var presentation = new CaptionMirrorPresentation();
            presentation.bind(context, ignored -> {});
            Runnable changed = () -> {};
            Typeface base = Typeface.create("sans-serif", Typeface.NORMAL);
            long deadline = System.nanoTime() + 3_000_000_000L;
            while (System.nanoTime() < deadline) {
                shadowOf(Looper.getMainLooper()).idle();
                Typeface primary = presentation.bilingualPrimary(changed);
                Typeface secondary = presentation.bilingualSecondary(changed);
                if (!base.equals(primary) && !base.equals(secondary)) {
                    assertNotEquals(primary, secondary);
                    assertSame(primary, presentation.bilingualPrimary(changed));
                    return;
                }
                Thread.sleep(10);
            }
            fail("The two imported fonts were not resolved");
        } finally {
            ReflectionHelpers.callStaticMethod(MorpheCaptionStyleMirror.class, "overrideCapabilityForTests",
                    ReflectionHelpers.ClassParameter.from(Boolean.class, null));
        }
    }

    private static String line(Layout layout, int row) {
        return layout.getText().subSequence(layout.getLineStart(row), layout.getLineVisibleEnd(row)).toString();
    }

    private void copyFont(String name, Path path) throws Exception {
        try (InputStream font = getClass().getResourceAsStream("/fonts/" + name)) {
            assertNotNull(name, font);
            Files.copy(font, path);
        }
    }
}
