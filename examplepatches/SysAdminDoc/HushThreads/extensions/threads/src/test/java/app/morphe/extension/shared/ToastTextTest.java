/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.shared;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Looper;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristic;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.util.TypedValue;
import android.widget.Toast;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** A toast says all of its message on Android 12 and later, which cut a text toast after two lines. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ToastTextTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String[] TABLES = { "ar", "de", "es", "fr", "in", "it", "ja", "ko", "pt-rBR", "ru", "tr",
            "vi", "zh", "zh-rTW" };

    /** Where an S22 cut its toasts at font scale 1, in text sizes. */
    private static final float S22_LINE = 15.1f;

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
    }

    /** The S22 showed "Saving... To cancel, open / Downloads in HushThreads setti…". */
    @Test
    public void aMessageTheS22CutGoesOutAsTwoToasts() {
        assertEquals(Arrays.asList("Saving...", "To cancel, open Downloads in HushThreads settings."),
                ToastText.parts(context, "Saving... To cancel, open Downloads in HushThreads settings."));
    }

    @Test
    public void sentencesThatFitTogetherShareAToast() {
        String fits = "Font file removed. Restart Threads to see the change.";
        assertEquals(Collections.singletonList(fits), ToastText.parts(context, fits));
        assertEquals(Arrays.asList("Android's settings for this app didn't open.",
                        "Open App info from Threads' icon, then Open by default."),
                ToastText.parts(context, "Android's settings for this app didn't open. Open App info from Threads' "
                        + "icon, then Open by default."));
    }

    /** Android 11 and older draw the whole toast, so nothing is split there. */
    @Test
    @Config(sdk = 30)
    public void anOlderPhoneGetsTheWholeMessageAtOnce() {
        String message = "Saving... To cancel, open Downloads in HushThreads settings.";
        assertEquals(Collections.singletonList(message), ToastText.parts(context, message));
    }

    /** With larger text fewer words fit the same toast. */
    @Test
    public void largerTextLeavesLessInEachToast() {
        String message = "Font file removed. Restart Threads to see the change.";
        RuntimeEnvironment.setFontScale(1.5f);
        assertEquals(Arrays.asList("Font file removed.", "Restart Threads to see the change."),
                ToastText.parts(context, message));
    }

    /** A sentence, or one word, too long for a toast goes on in the next one with nothing dropped. */
    @Test
    public void aSentenceTooLongForOneToastGoesOnInTheNext() {
        String path = String.join("/", Collections.nCopies(30, "Download"));
        for (String message : new String[] { path, "The file pause.txt couldn't be removed from " + path + " just now",
                "One line\nanother line\na third line that would be cut" }) {
            List<String> parts = ToastText.parts(context, message);
            assertTrue(message, parts.size() > 1);
            assertEquals(letters(message), letters(String.join("", parts)));
            for (String part : parts) assertTrue(part, lines(part) <= 2);
        }
    }

    /** The second toast read "stopped waiting.Nothing was changed.": the end of one sentence stuck to the next. */
    @Test
    public void aSentenceThatSharesTheLastToastKeepsItsSpace() {
        String message = "The app holding that file is taking too long, so HushThreads stopped waiting. Nothing was changed.";
        List<String> parts = ToastText.parts(context, message);
        assertEquals(2, parts.size());
        assertTrue(parts.toString(), parts.get(1).endsWith("stopped waiting. Nothing was changed."));
    }

    /**
     * Android keeps five of an app's toasts and drops the rest, so with large text the end of a
     * long message never showed. The ones past four wait until one before them is gone.
     */
    @Test
    public void aMessageOfManyToastsShowsAllOfThemInOrder() {
        String message = String.join(" ", Collections.nCopies(7, "This one sentence is long enough for a toast of its own."));
        RuntimeEnvironment.setFontScale(1.3f);
        List<String> parts = ToastText.parts(context, message);
        assertTrue("Android would keep all " + parts.size(), parts.size() > 5);
        ShadowToast.reset();
        ToastText.show(context, message, Toast.LENGTH_LONG);
        ToastText.show(context, "Later", Toast.LENGTH_LONG);
        List<Toast> shown = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getShownToasts();
        List<String> expected = new ArrayList<>(parts);
        expected.add("Later");
        for (int gone = 0; gone < expected.size(); gone++) {
            assertEquals("after " + gone, Math.min(expected.size(), gone + 4), shown.size());
            hide(shown.get(gone));
            hide(shown.get(gone));
        }
        List<String> texts = new ArrayList<>();
        for (Toast toast : shown) texts.add(text(toast));
        assertEquals(expected, texts);
    }

    /** Twenty saves in a row kept old messages coming for a minute. A message that began still ends, then only the newest shows. */
    @Test
    public void onlyTheNewestMessageWaits() {
        String message = String.join(" ", Collections.nCopies(6, "This one sentence is long enough for a toast of its own."));
        List<String> expected = new ArrayList<>(ToastText.parts(context, message));
        assertTrue("Android would keep all " + expected.size(), expected.size() > 5);
        expected.add("Saved 20");
        ShadowToast.reset();
        ToastText.show(context, message, Toast.LENGTH_LONG);
        for (int i = 1; i <= 20; i++) ToastText.show(context, "Saved " + i, Toast.LENGTH_SHORT);
        List<Toast> shown = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getShownToasts();
        for (int gone = 0; gone < expected.size(); gone++) hide(shown.get(gone));
        List<String> texts = new ArrayList<>();
        for (Toast toast : shown) texts.add(text(toast));
        assertEquals(expected, texts);
    }

    /** Android can drop a toast, and then it's never hidden. What waited behind it still shows. */
    @Test
    public void aDroppedToastDoesNotHoldUpTheRest() {
        for (int i = 0; i < 5; i++) ToastText.show(context, "Toast " + i, Toast.LENGTH_SHORT);
        assertEquals(4, ShadowToast.shownToastCount());
        ShadowLooper.idleMainLooper(9, TimeUnit.SECONDS);
        assertEquals("given up while it could still be up", 4, ShadowToast.shownToastCount());
        ShadowLooper.idleMainLooper(60, TimeUnit.SECONDS);
        assertEquals(5, ShadowToast.shownToastCount());
        assertEquals("Toast 4", ShadowToast.getTextOfLatestToast());
    }

    /** From Android 14, 14sp text at font scale 1.5 comes out at 22dp, not 21. */
    @Test
    public void largeTextIsMeasuredAtTheSizeAndroidDrawsIt() {
        RuntimeEnvironment.setFontScale(1.5f);
        float drawn = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14, context.getResources().getDisplayMetrics())
                / context.getResources().getDisplayMetrics().density;
        assertTrue("this Android doesn't scale on a curve: " + drawn, drawn > 21.5f);
        List<String> wrong = new ArrayList<>();
        for (String table : TABLES) {
            for (String text : L10nTablesForTests.of(table.toLowerCase(Locale.ROOT)).values()) {
                if (text.trim().isEmpty()) continue;
                for (String part : ToastText.parts(context, text)) {
                    if (lines(part, 14 / drawn, 400) > 2) wrong.add(table + " cut: " + part);
                }
            }
        }
        assertTrue(wrong.size() + ": " + wrong.subList(0, Math.min(10, wrong.size())), wrong.isEmpty());
    }

    /** With Android's Bold text on, a toast's letters are wider and fewer fit. */
    @Test
    public void boldTextLeavesLessInEachToast() {
        context.getResources().getConfiguration().fontWeightAdjustment = 300;
        List<String> wrong = new ArrayList<>();
        for (String table : TABLES) {
            for (String text : L10nTablesForTests.of(table.toLowerCase(Locale.ROOT)).values()) {
                if (text.trim().isEmpty()) continue;
                for (String part : ToastText.parts(context, text)) {
                    if (lines(part, 1, 700) > 2) wrong.add(table + " cut: " + part);
                }
            }
        }
        assertTrue(wrong.size() + ": " + wrong.subList(0, Math.min(10, wrong.size())), wrong.isEmpty());
    }

    /** Whatever the extension says, in every language, each toast shows whole and none of it is lost. */
    @Test
    public void everyTextInEveryLanguageShowsWhole() {
        List<String> wrong = new ArrayList<>();
        int split = 0;
        for (String table : TABLES) {
            RuntimeEnvironment.setQualifiers(table.equals("zh") ? "zh-rCN" : table);
            Map<String, String> texts = L10nTablesForTests.of(table.toLowerCase(Locale.ROOT));
            List<String> all = new ArrayList<>(texts.values());
            if (table.equals("ar")) all.addAll(texts.keySet());
            for (String text : all) {
                if (text.trim().isEmpty()) continue;
                List<String> parts = ToastText.parts(context, text);
                if (parts.size() > 1) split++;
                // A toast that starts in another script carries its message's direction in front.
                parts = parts.stream().map(part -> part.charAt(0) == 0x200E || part.charAt(0) == 0x200F ? part.substring(1) : part)
                        .collect(Collectors.toList());
                if (!letters(text).equals(letters(String.join("", parts)))) wrong.add(table + " lost some of: " + text);
                // Each toast is a piece of the text as it's written, the spaces inside it included.
                int at = 0;
                for (String part : parts) {
                    int found = text.indexOf(part, at);
                    if (found < 0) wrong.add(table + " changed: " + part);
                    else at = found + part.length();
                }
                for (String part : parts) if (lines(part) > 2) wrong.add(table + " cut: " + part);
            }
        }
        assertTrue(wrong.size() + ": " + wrong.subList(0, Math.min(10, wrong.size())), wrong.isEmpty());
        assertTrue("nothing was long enough to split", split > 100);
    }

    /** An Arabic message's second toast that began with "HushThreads" was laid out left to right, its words out of order. */
    @Test
    public void eachToastReadsInItsMessagesDirection() {
        List<String> wrong = new ArrayList<>();
        int turned = 0;
        for (float scale : new float[] { 1f, 1.15f, 1.3f, 1.5f, 1.8f }) {
            RuntimeEnvironment.setFontScale(scale);
            for (String text : L10nTablesForTests.of("ar").values()) {
                if (text.trim().isEmpty() || !rightToLeft(text)) continue;
                for (String part : ToastText.parts(context, text)) {
                    if (!rightToLeft(part)) wrong.add(scale + ": " + part);
                    if (part.charAt(0) == 0x200F) turned++;
                }
            }
        }
        assertTrue(wrong.size() + ": " + wrong.subList(0, Math.min(10, wrong.size())), wrong.isEmpty());
        assertTrue("no toast started in another script", turned > 0);
        RuntimeEnvironment.setFontScale(1f);
        List<String> named = ToastText.parts(context, "The post you saved to this phone is back in the list, with its text. مريم wrote it.");
        assertEquals(2, named.size());
        assertTrue(named.get(1), named.get(1).endsWith("مريم wrote it.") && !rightToLeft(named.get(1)));
    }

    /** A toast with no letters takes the phone's direction, so on a Hebrew phone the end of a folder's name turned around. */
    @Test
    public void aToastWithNoLettersKeepsItsMessagesDirection() {
        List<String> parts = ToastText.parts(context, "The post you saved is back in the list. 20261222 131502 20261222 131640 20261222.");
        assertEquals(2, parts.size());
        assertTrue(parts.get(1), parts.get(1).codePoints().noneMatch(Character::isLetter));
        for (String part : parts) {
            assertFalse(part, rightToLeft(part, TextDirectionHeuristics.FIRSTSTRONG_LTR));
            assertFalse(part, rightToLeft(part, TextDirectionHeuristics.FIRSTSTRONG_RTL));
        }
    }

    /** Whether Android lays [text] out from the right, the way a toast's own text view asks. */
    private static boolean rightToLeft(String text) {
        return rightToLeft(text, TextDirectionHeuristics.FIRSTSTRONG_LTR);
    }

    /** The same on a phone whose own direction is [phone]'s, which is what counts where the text has no letters. */
    private static boolean rightToLeft(String text, TextDirectionHeuristic phone) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), new TextPaint(), 10_000).setTextDirection(phone).build()
                .getParagraphDirection(0) == Layout.DIR_RIGHT_TO_LEFT;
    }

    /** What the settings say goes through the same split, in order. */
    @Test
    public void theSettingsShowEachPart() {
        ShadowToast.reset();
        Utils.showToastLong("The app holding the last settings file still hasn't answered. Try again later.");
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(2, ShadowToast.shownToastCount());
        assertTrue(ShadowToast.showedToast("The app holding the last settings file still hasn't answered."));
        assertEquals("Try again later.", ShadowToast.getTextOfLatestToast());
    }

    private static String letters(String text) {
        return text.replaceAll("\\s+", "");
    }

    /** Tells the app [toast] is gone, the way Android does. */
    private static void hide(Toast toast) {
        List<Toast.Callback> callbacks = ReflectionHelpers.getField(toast, "mCallbacks");
        for (Toast.Callback callback : callbacks) callback.onToastHidden();
    }

    private static String text(Toast toast) {
        // Robolectric keeps the text on its shadow and leaves the toast's own field empty.
        return ReflectionHelpers.getField(Shadows.shadowOf(toast), "text");
    }

    /** The lines [text] takes in a toast as wide as the S22's. */
    private static int lines(String text) {
        return lines(text, 1, 400);
    }

    /** The same, with the toast's width counted in text [narrower] times the S22's, in a font of [weight]. */
    private static int lines(String text, float narrower, int weight) {
        TextPaint paint = new TextPaint();
        paint.setTextSize(200);
        if (weight != 400) paint.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, weight, false));
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, Math.round(200 * S22_LINE * narrower)).build()
                .getLineCount();
    }
}
