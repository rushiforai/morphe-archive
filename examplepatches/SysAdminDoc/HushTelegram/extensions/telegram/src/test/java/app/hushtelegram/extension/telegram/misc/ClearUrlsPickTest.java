/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.SettingsContextRule;

/** A ClearURLs rules file picked from the phone (#142): what's read, what's turned away, and how it's timed. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ClearUrlsPickTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Context context;
    private int files;

    private static final String AMAZON = "https://www.amazon.com/Some-Item/dp/B000123/ref=sr_1_1?crid=2X&keywords=lamp&qid=1700&sr=8-1&th=1";

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ClearUrls.useBuiltIn(context);
    }

    @After public void tearDown() {
        ClearUrls.clock = System::nanoTime;
        ClearUrls.useBuiltIn(context);
    }

    /** [text] as a file the picker hands back. */
    private Uri file(String text) {
        Uri uri = Uri.parse("content://rules.test/document/" + (files++) + ".json");
        shadowOf(context.getContentResolver()).registerInputStream(uri, new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
        return uri;
    }

    private static String example(String rules, String raw) {
        return "{\"providers\":{\"example\":{\"urlPattern\":\"^https?:\\\\/\\\\/(?:[a-z0-9-]+\\\\.)*?example\\\\.com\","
                + "\"rules\":[" + rules + "],\"rawRules\":[" + raw + "]}}}";
    }

    @Test public void theBuiltInListPickedAsAFileKeepsEverySiteAndPattern() {
        String builtIn = ClearUrls.clean(AMAZON);
        ClearUrls.Picked picked = ClearUrls.pick(context, file(ClearUrlsData.json()));
        assertEquals(ClearUrls.Loaded.LOADED, picked.result);
        assertEquals(ClearUrlsData.PROVIDERS, picked.sites);
        assertEquals("ClearURLs' own patterns all pass the guard", 0, picked.skipped);
        assertArrayEquals(new int[]{ClearUrlsData.PROVIDERS, 0}, ClearUrls.pickedCounts(context));
        assertTrue(ClearUrls.rules().picked);
        assertEquals(builtIn, ClearUrls.clean(AMAZON));
        assertEquals("https://example.com/watch",
                ClearUrls.target("https://www.youtube.com/redirect?event=video_description&q=https%3A%2F%2Fexample.com%2Fwatch"));

        assertTrue(ClearUrls.useBuiltIn(context));
        assertNull(ClearUrls.pickedCounts(context));
        assertFalse(ClearUrls.rules().picked);
        assertFalse(new File(context.getNoBackupFilesDir(), ClearUrls.FILE).exists());
    }

    @Test public void aFileThatIsntAListChangesNothing() {
        String[] notLists = {
                "not json",
                "",
                "[]",
                "{\"providers\":[]}",
                "{\"other\":{}}",
                "{\"providers\":{}}",
                "{\"providers\":{\"x\":{\"rules\":[\"a\"]}}}",
                "{\"providers\":{\"x\":{\"urlPattern\":\"(a+)+$\"}}}",
                "{\"providers\":{\"x\":{\"urlPattern\":7}}}",
        };
        for (String text : notLists) {
            assertEquals(text, ClearUrls.Loaded.NOT_A_LIST, ClearUrls.pick(context, file(text)).result);
            assertNull(text, ClearUrls.pickedCounts(context));
            assertFalse(text, ClearUrls.rules().picked);
        }
        ClearUrls.Picked first = ClearUrls.pick(context, file(example("\"utm_[a-z]+\"", "")));
        assertEquals(ClearUrls.Loaded.LOADED, first.result);
        assertEquals("a file that isn't a list keeps the one in use", ClearUrls.Loaded.NOT_A_LIST,
                ClearUrls.pick(context, file("{}")).result);
        assertArrayEquals(new int[]{1, 0}, ClearUrls.pickedCounts(context));
        assertEquals("a byte order mark is read past", ClearUrls.Loaded.LOADED,
                ClearUrls.pick(context, file((char) 0xfeff + example("\"utm_[a-z]+\"", ""))).result);
    }

    @Test public void aFilePastTheCapsIsTooLarge() {
        StringBuilder big = new StringBuilder("{\"providers\":{}}");
        while (big.length() <= ClearUrls.FILE_BYTES) big.append(' ');
        assertEquals(ClearUrls.Loaded.TOO_LARGE, ClearUrls.pick(context, file(big.toString())).result);

        StringBuilder sites = new StringBuilder("{\"providers\":{");
        for (int i = 0; i <= ClearUrls.MOST_SITES; i++) {
            sites.append(i == 0 ? "" : ",").append("\"s").append(i).append("\":{\"urlPattern\":\"s").append(i).append("\"}");
        }
        assertEquals(ClearUrls.Loaded.TOO_LARGE, ClearUrls.pick(context, file(sites.append("}}").toString())).result);

        StringBuilder patterns = new StringBuilder();
        for (int i = 0; i <= ClearUrls.MOST_PATTERNS; i++) patterns.append(i == 0 ? "" : ",").append("\"t").append(i).append('"');
        assertEquals(ClearUrls.Loaded.TOO_LARGE, ClearUrls.pick(context, file(example(patterns.toString(), ""))).result);
        assertNull(ClearUrls.pickedCounts(context));
    }

    @Test public void badLongAndSlowPatternsAreSkippedCountedAndRemembered() {
        StringBuilder longest = new StringBuilder("\"");
        while (longest.length() <= ClearUrls.PATTERN_LENGTH + 1) longest.append('x');
        String json = example("\"utm_[a-z]+\",\"(a+)+\",\"[unclosed\"," + longest + "\"", "\"(a|a)*b\"");
        json = json.substring(0, json.length() - 2) + ",\"broken\":{\"urlPattern\":\"(x)\\\\1\"}}}";
        ClearUrls.Picked picked = ClearUrls.pick(context, file(json));
        assertEquals(ClearUrls.Loaded.LOADED, picked.result);
        assertEquals(1, picked.sites);
        assertEquals("three rules, a raw rule and a site's address", 5, picked.skipped);
        assertEquals("https://example.com/p?id=1", ClearUrls.clean("https://example.com/p?utm_source=x&id=1"));

        // A new process reads the kept file, which holds only what passed and the count of the rest.
        ClearUrls.forgetForTests();
        ClearUrls.Rules kept = ClearUrls.rules();
        assertTrue(kept.picked);
        assertEquals(1, kept.providers.size());
        assertEquals(5, kept.refused);
        assertArrayEquals(new int[]{1, 5}, ClearUrls.pickedCounts(context));
        assertEquals("https://example.com/p?id=1", ClearUrls.clean("https://example.com/p?utm_source=x&id=1"));
    }

    @Test public void aPatternThatRunsLongIsSetAsideForTheSession() {
        assertEquals(ClearUrls.Loaded.LOADED, ClearUrls.pick(context, file(example("\"utm_[a-z]+\"", ""))).result);
        long[] now = {0};
        ClearUrls.clock = () -> now[0] += ClearUrls.SLOW_NANOS + 1;
        ClearUrls.clean("https://example.com/p?utm_source=x&id=1");
        Pattern address = ClearUrls.rules().providers.get(0).address;
        assertTrue("the site's address took too long", ClearUrls.rules().slow.contains(address));

        ClearUrls.clock = () -> now[0] += 1;
        assertNull("the slow pattern isn't run again", ClearUrls.clean("https://example.com/p?utm_source=x&id=1"));
    }

    @Test public void aLinkStopsBeingCleanedOnceItsBudgetIsSpent() {
        StringBuilder tags = new StringBuilder();
        for (int i = 0; i < 10; i++) tags.append(i == 0 ? "" : ",").append("\"t").append(i).append('"');
        assertEquals(ClearUrls.Loaded.LOADED, ClearUrls.pick(context, file(example(tags.toString(), ""))).result);
        String link = "https://example.com/?t9=1&t0=1";
        long[] now = {0};
        ClearUrls.clock = () -> now[0] += 1_000_000L;
        assertEquals("quick patterns clean the whole link", "https://example.com/", ClearUrls.clean(link));

        long step = ClearUrls.SLOW_NANOS * 3 / 4;
        ClearUrls.clock = () -> now[0] += step;
        assertNull("the budget runs out before t9 is reached", ClearUrls.clean(link));
        assertTrue("no single pattern was slow", ClearUrls.rules().slow.isEmpty());
    }

    @Test public void aPickedListLeavesLongLinksAlone() {
        StringBuilder link = new StringBuilder("https://example.com/p?utm_source=x&id=");
        while (link.length() <= ClearUrls.LONGEST_PICKED) link.append('1');
        assertEquals(ClearUrls.Loaded.LOADED, ClearUrls.pick(context, file(example("\"utm_[a-z]+\"", ""))).result);
        assertNull(ClearUrls.clean(link.toString()));
        assertEquals("https://example.com/p?id=1", ClearUrls.clean("https://example.com/p?utm_source=x&id=1"));
    }
}
