/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.download;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Save Instants: off until switched on, each Instant listed once with the newest addresses, newest
 * first, kept in a file for up to a week or until its addresses run out, and cleared on request.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = KeptInstantsTest.Item.class)
public class KeptInstantsTest {
    private static final long NOW = 1_800_000_000_000L;
    private static final String META = "https://scontent.cdninstagram.com/v/";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private Context context;
    private HookStatus.Snapshot saved;

    /** An Instant as the bridges read it. */
    @Implements(value = InstagramMedia.class, isInAndroidSdk = false)
    public static class Item {
        static String id;
        static List<MediaSave.Rendition> videos;
        static List<MediaSave.Rendition> pictures;
        static String manifest;

        @Implementation protected static String mediaId(Object media) { return id; }
        @Implementation protected static Object owner(Object media) { return "user"; }
        @Implementation protected static String username(Object user) { return " ann "; }
        @Implementation protected static Long takenAt(Object media) { return System.currentTimeMillis() / 1000 - 60; }
        @Implementation protected static List<?> videoVersions(Object media) { return videos; }
        @Implementation protected static String dashManifest(Object media) { return manifest; }
        @Implementation protected static String versionUrl(Object version) { return ((MediaSave.Rendition) version).url; }
        @Implementation protected static Integer versionWidth(Object version) { return ((MediaSave.Rendition) version).width; }
        @Implementation protected static Integer versionHeight(Object version) { return ((MediaSave.Rendition) version).height; }
        @Implementation protected static Object imageVersions(Object media) { return pictures == null ? null : media; }
        @Implementation protected static List<?> imageCandidates(Object versions) { return pictures; }
        @Implementation protected static String candidateUrl(Object candidate) { return ((MediaSave.Rendition) candidate).url; }
        @Implementation protected static int candidateWidth(Object candidate) { return ((MediaSave.Rendition) candidate).width; }
        @Implementation protected static int candidateHeight(Object candidate) { return ((MediaSave.Rendition) candidate).height; }
    }

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        saved = HookStatus.snapshotAndClear();
        KeptInstants.forgetForTests();
        KeptInstants.clear(context);
        Item.id = "10_1";
        Item.videos = null;
        Item.manifest = null;
        Item.pictures = Collections.singletonList(new MediaSave.Rendition(META + "a.jpg", 1080, 1080, 0));
    }

    @After public void tearDown() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        Settings.SAVE_INSTANTS.resetToDefault();
        KeptInstants.clear(context);
        KeptInstants.forgetForTests();
        HookStatus.restore(saved);
    }

    private static KeptInstants.Row row(String id, long time, String... urls) {
        List<MediaSave.Rendition> files = new ArrayList<>();
        for (String url : urls) files.add(new MediaSave.Rendition(url, 1080, 1080, 0));
        return new KeptInstants.Row(id, "ann", time, false, "", files, null);
    }

    private List<String> ids(long now) {
        List<String> ids = new ArrayList<>();
        for (KeptInstants.Row row : KeptInstants.entries(context, now)) ids.add(row.id);
        return ids;
    }

    private static String until(long millis) {
        return META + "a.jpg?stp=x&oe=" + Long.toHexString(millis / 1000).toUpperCase() + "&_nc_sid=1";
    }

    @Test public void theSwitchStartsOffAndNothingIsListedMeanwhile() {
        assertFalse(Settings.SAVE_INSTANTS.get());
        KeptInstants.note(new Object());
        assertTrue(KeptInstants.entries(context).isEmpty());
    }

    @Test public void anInstantIsReadAsItLoadsAndListedOnce() {
        Settings.SAVE_INSTANTS.save(true);
        KeptInstants.note(new Object());
        KeptInstants.note(new Object());
        KeptInstants.note(null);
        List<KeptInstants.Row> rows = KeptInstants.entries(context);
        assertEquals(1, rows.size());
        assertEquals("10_1", rows.get(0).id);
        assertEquals("ann", rows.get(0).owner);
        assertFalse(rows.get(0).video);
        assertEquals(META + "a.jpg", rows.get(0).files.get(0).url);
    }

    @Test public void aVideoIsListedAsOneWithItsManifestOnlyWhenThatIsAllThereIs() {
        Settings.SAVE_INSTANTS.save(true);
        Item.manifest = "<MPD/>";
        Item.videos = Collections.singletonList(new MediaSave.Rendition(META + "v.mp4", 720, 720, 0));
        KeptInstants.note(new Object());
        KeptInstants.Row row = KeptInstants.entries(context).get(0);
        assertTrue(row.video);
        assertEquals(META + "v.mp4", row.files.get(0).url);
        assertNull(row.manifest);

        Item.videos = null;
        KeptInstants.note(new Object());
        row = KeptInstants.entries(context).get(0);
        assertTrue(row.video);
        assertEquals("<MPD/>", row.manifest);
    }

    /** With no id, or nothing to save it from, there's nothing to list, and nothing throws. */
    @Test public void anInstantThatCannotBeReadIsLeftOut() {
        Settings.SAVE_INSTANTS.save(true);
        Item.id = null;
        KeptInstants.note(new Object());
        Item.id = "1";
        Item.pictures = null;
        KeptInstants.note(new Object());
        assertTrue(KeptInstants.entries(context).isEmpty());
    }

    @Test public void theNewestComesFirstAndASecondLookTakesTheNewerAddresses() {
        assertTrue(KeptInstants.add(context, row("1", NOW - 3000, META + "old"), NOW));
        assertTrue(KeptInstants.add(context, row("3", NOW - 1000, META + "c"), NOW));
        assertTrue(KeptInstants.add(context, row("2", NOW - 2000, META + "b"), NOW));
        assertFalse(KeptInstants.add(context, row("1", NOW - 3000, META + "new"), NOW));
        assertEquals(Arrays.asList("3", "2", "1"), ids(NOW));
        assertEquals(META + "new", KeptInstants.entries(context, NOW).get(2).files.get(0).url);
    }

    @Test public void aRowGoesAfterAWeekOrOnceEveryAddressRanOut() {
        assertEquals(NOW, KeptInstants.expiry(until(NOW)));
        assertEquals(0, KeptInstants.expiry(META + "a.jpg"));
        KeptInstants.add(context, row("week", NOW, META + "a"), NOW);
        KeptInstants.add(context, row("day", NOW, until(NOW + 86_400_000L)), NOW);
        KeptInstants.add(context, row("both", NOW, until(NOW + 1000), until(NOW + 2 * 86_400_000L)), NOW);
        assertEquals(3, ids(NOW).size());
        List<String> later = ids(NOW + 86_400_001L);
        assertEquals(2, later.size());
        assertFalse(later.contains("day"));
        assertTrue(ids(NOW + KeptInstants.KEPT_MS + 1).isEmpty());
    }

    @Test public void theOldestGoWhenTheListIsFull() {
        for (int at = 0; at < KeptInstants.MAX_ENTRIES + 5; at++) {
            KeptInstants.add(context, row("i" + at, NOW + at, META + at), NOW);
        }
        List<String> ids = ids(NOW);
        assertEquals(KeptInstants.MAX_ENTRIES, ids.size());
        assertEquals("i" + (KeptInstants.MAX_ENTRIES + 4), ids.get(0));
        assertFalse(ids.contains("i4"));
    }

    @Test public void theListOutlivesTheProcessUntilItIsCleared() throws Exception {
        KeptInstants.add(context, row("1", NOW, META + "a"), NOW);
        KeptInstants.add(context, row("2", NOW - 1, META + "b"), NOW);
        Utils.awaitBackgroundTasksForTests();
        KeptInstants.forgetForTests();
        assertEquals(Arrays.asList("1", "2"), ids(NOW));

        assertTrue(KeptInstants.remove(context, "1"));
        assertFalse(KeptInstants.remove(context, "1"));
        Utils.awaitBackgroundTasksForTests();
        KeptInstants.forgetForTests();
        assertEquals(Collections.singletonList("2"), ids(NOW));

        assertTrue(KeptInstants.clear(context));
        KeptInstants.forgetForTests();
        assertTrue(ids(NOW).isEmpty());
    }

    @Test public void aLineReadsBackAsItWasAndAnythingElseIsSkipped() throws Exception {
        KeptInstants.Row row = new KeptInstants.Row("7", "bo", NOW, true, META + "small",
                Collections.singletonList(new MediaSave.Rendition(META + "v", 720, 1280, 9)), "<MPD\n/>");
        String line = KeptInstants.line(row);
        assertFalse(line.contains("\n"));
        KeptInstants.Row back = KeptInstants.parse(line);
        assertEquals("7", back.id);
        assertEquals("bo", back.owner);
        assertEquals(NOW, back.time);
        assertTrue(back.video);
        assertEquals(META + "small", back.picture);
        assertEquals("<MPD\n/>", back.manifest);
        assertEquals(1280, back.files.get(0).height);
        assertNull(KeptInstants.parse(""));
        assertNull(KeptInstants.parse("{\"id\":\"1\"}"));
        assertNull(KeptInstants.parse(KeptInstants.line(row("9", NOW))));
    }
}
