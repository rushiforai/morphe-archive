/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Filter zalgo text: which marks go, which stay, and that nothing in the text moves. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class StackedMarksTest {
    private static final Object MESSAGE = new Object();

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.FILTER_ZALGO);
        Settings.FILTER_ZALGO.resetToDefault();
        HookStatus.clear();
    }

    /** A letter followed by marks, given as numbers so the source stays plain. */
    private static String letter(char base, int... marks) {
        StringBuilder out = new StringBuilder().append(base);
        for (int mark : marks) out.append((char) mark);
        return out.toString();
    }

    /** Twelve different accents on every letter, the way a generator writes it. */
    private static String zalgo(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            out.append(text.charAt(i));
            for (int m = 0; m < 12; m++) out.append((char) (0x300 + (i * 5 + m) % 0x70));
        }
        return out.toString();
    }

    private static String shown(CharSequence text) {
        return text.toString().replace(String.valueOf(StackedMarks.NOTHING), "");
    }

    @Test public void offByDefaultTheTextIsTelegramsOwn() {
        String text = zalgo("he comes");
        assertFalse(Settings.FILTER_ZALGO.get());
        assertSame(text, StackedMarks.clean(MESSAGE, text));
    }

    @Test public void eachLetterKeepsThreeAccentsAndTheTextItsLength() {
        Settings.FILTER_ZALGO.save(true);
        String text = zalgo("he comes");
        CharSequence cleaned = StackedMarks.clean(MESSAGE, text);
        assertEquals(text.length(), cleaned.length());
        assertEquals("a letter and three marks each", 8 * 4, shown(cleaned).length());
        for (int i = 0; i < 8; i++) assertEquals("he comes".charAt(i), cleaned.charAt(i * 13));
        assertTrue(String.join("\n", HookStatus.report()).contains(StackedMarks.CLEANED));
        assertSame("nothing is left to clean", cleaned, StackedMarks.clean(MESSAGE, cleaned));
    }

    @Test public void writtenLanguagesStayWhole() {
        Settings.FILTER_ZALGO.save(true);
        String[] texts = {
                "",
                "Plain text, 12:30",
                // Vietnamese e with circumflex and dot below, Greek omega with three accents.
                "Vi" + letter('e', 0x302, 0x323) + "t " + letter((char) 0x3C9, 0x314, 0x342, 0x345),
                // A Hebrew shin with its dots, a vowel, a chant mark and a stress mark.
                letter((char) 0x5E9, 0x5BC, 0x5C1, 0x5B8, 0x591, 0x5BD),
                // Arabic beh with shadda, fatha and a small alef, then Thai with a vowel and a tone.
                letter((char) 0x628, 0x651, 0x64E, 0x670) + letter((char) 0x628, 0x64E) + " " + letter((char) 0xE17, 0xE35, 0xE48),
                // A keycap, and a heart followed by the character that makes it an emoji.
                letter('1', 0xFE0F, 0x20E3) + letter((char) 0x2764, 0xFE0F) + letter((char) 0x2764, 0xFE0F),
        };
        for (String text : texts) assertSame(text, StackedMarks.clean(MESSAGE, text));
        assertFalse(String.join("\n", HookStatus.report()).contains(StackedMarks.CLEANED));
    }

    @Test public void oneMarkRepeatedOrALongRunOfAScriptsOwnMarksGoesToo() {
        Settings.FILTER_ZALGO.save(true);
        String thai = letter((char) 0xE01, 0xE47, 0xE47, 0xE47, 0xE47, 0xE48);
        assertEquals("the rest of the letter's marks go with the repeat", letter((char) 0xE01, 0xE47), shown(StackedMarks.clean(MESSAGE, thai)));
        String arabic = letter((char) 0x628, 0x64B, 0x64C, 0x64D, 0x64E, 0x64F, 0x650, 0x651, 0x652) + (char) 0x628;
        assertEquals(letter((char) 0x628, 0x64B, 0x64C, 0x64D, 0x64E, 0x64F) + (char) 0x628, shown(StackedMarks.clean(MESSAGE, arabic)));
    }

    @Test public void formattingAndLinksStayInPlace() {
        Settings.FILTER_ZALGO.save(true);
        String word = zalgo("hi");
        SpannableString text = new SpannableString("see " + word + " there");
        StyleSpan bold = new StyleSpan(Typeface.BOLD);
        text.setSpan(bold, 4, 4 + word.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        Spanned cleaned = (Spanned) StackedMarks.clean(MESSAGE, text);
        assertEquals(text.length(), cleaned.length());
        assertEquals(4, cleaned.getSpanStart(bold));
        assertEquals(4 + word.length(), cleaned.getSpanEnd(bold));
        assertEquals(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE, cleaned.getSpanFlags(bold));
        assertTrue(cleaned.toString().endsWith(" there"));
    }

    @Test public void yourOwnMessagesStayAsYouSentThem() {
        Settings.FILTER_ZALGO.save(true);
        String text = zalgo("mine");
        assertSame(text, StackedMarks.thinned(MESSAGE, text, message -> message == MESSAGE));
        assertEquals(4 * 4, shown(StackedMarks.thinned(new Object(), text, message -> message == MESSAGE)).length());
    }

    @Test public void pausingAnEarlyStartOrAFailureKeepsTheText() {
        Settings.FILTER_ZALGO.save(true);
        String text = zalgo("text");
        assertNull(StackedMarks.clean(MESSAGE, null));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertSame(reason.name(), text, StackedMarks.clean(MESSAGE, text));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertSame("an early start", text, StackedMarks.clean(MESSAGE, text)));
        assertEquals("none of that is a failure", 0, HookStatus.missing(FamilyNames.REVEAL_SPOILERS).size());
        assertSame(text, StackedMarks.thinned(MESSAGE, text, message -> { throw new IllegalStateException("no such field"); }));
        SettingReadsForTests.breakReads(Settings.FILTER_ZALGO);
        assertSame("an unreadable switch", text, StackedMarks.clean(MESSAGE, text));
        assertFalse(HookStatus.missing(FamilyNames.REVEAL_SPOILERS).isEmpty());
    }
}
