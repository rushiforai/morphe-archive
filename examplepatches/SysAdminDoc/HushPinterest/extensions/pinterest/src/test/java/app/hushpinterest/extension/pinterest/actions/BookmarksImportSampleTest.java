/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.shared.SettingsContextRule;

/**
 * The bookmarks file Save list writes, held to the sample that was imported into real importers.
 *
 * <p>bookmarks-import-sample.html is what {@code PinManifest.bookmarks(sample(), false, MADE)} writes. On
 * 2026-12-08 it was imported twice into each of these, and this is what each kept.
 *
 * <p>Firefox 160.0.1, a fresh headless profile, through the Library's own "Import Bookmarks from HTML"
 * code (BookmarkHTMLUtils.importFromFile, replace off). The "HushPinterest pins" folder lands in the
 * Bookmarks Menu holding all four pins. Titles come through exactly as the pins had them: the accent,
 * the two CJK characters, the emoji, the quotes, the tags as plain text, and a title that already read
 * like an entity stays as typed. Pin links are the canonical ones and ADD_DATE becomes the added time.
 * Lost: the folder's note and every pin's DD line, so neither the source links nor the missing and
 * omitted notes come through. A second import adds a second folder with all four again (no merge).
 *
 * <p>linkding 1.47.0 (commit 33a9c58f) on Django 6.1.4 and Python 3.15.2, through its own
 * import_netscape_html, fed the file's bytes decoded as UTF-8 the way its web upload does, into a
 * scratch sqlite database. All four pins come in with the same exact titles, each DD line kept as
 * the bookmark's description, ADD_DATE as the date added, no tags, not shared and not unread. Lost: the
 * folder name and its note, since linkding has no folders. A second import updates the same four
 * bookmarks by URL, so nothing doubles.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BookmarksImportSampleTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    static final String SAMPLE = "bookmarks-import-sample.html";
    /** 2025-12-06 05:46:40 UTC, so every ADD_DATE is the same known second. */
    static final long MADE = 1_765_000_000_000L;

    private static final String E_ACUTE = String.valueOf((char) 0x00E9);
    /** Matcha, in two CJK characters. */
    private static final String MATCHA = new String(Character.toChars(0x62B9)) + new String(Character.toChars(0x8336));
    /** A shortcake emoji, outside the Basic Multilingual Plane, so two UTF-16 units. */
    private static final String CAKE = new String(Character.toChars(0x1F370));

    /** Unicode titles, markup and entity-like text in titles, an ampersand in a link, every link status and a pin with no title. */
    static List<PinManifest.Entry> sample() {
        return Arrays.asList(
                new PinManifest.Entry("1001", "Caf" + E_ACUTE + " au lait & " + MATCHA + " latte " + CAKE,
                        "https://www.example.org/recipes/caf%C3%A9-au-lait", PinManifest.LinkStatus.INCLUDED),
                new PinManifest.Entry("1002", "Tom's \"best\" <b>bold</b> pie", null, PinManifest.LinkStatus.MISSING),
                new PinManifest.Entry("1003", null, null, PinManifest.LinkStatus.OMITTED),
                new PinManifest.Entry("1004", "Fish &amp; chips", "https://www.example.org/fish&chips",
                        PinManifest.LinkStatus.INCLUDED));
    }

    @Test public void theBookmarksFileIsStillTheSampleTheImportersRead() throws IOException {
        String made = PinManifest.bookmarks(sample(), false, MADE);
        String imported = read(SAMPLE);
        assertEquals("The bookmarks file Save list writes changed. Import the new one into Firefox and linkding "
                + "as this class's comment says, record what each kept, then replace " + SAMPLE + " with it.",
                imported, made);
    }

    private static String read(String name) throws IOException {
        try (InputStream in = BookmarksImportSampleTest.class.getResourceAsStream(name)) {
            assertNotNull("no " + name + " next to this test", in);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
