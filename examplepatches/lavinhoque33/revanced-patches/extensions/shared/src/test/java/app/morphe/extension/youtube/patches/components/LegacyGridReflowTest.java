/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;

import android.content.pm.PackageInfo;

import com.google.protobuf.CodedOutputStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * The grid of the channel Videos tab of the app versions that read the elements of a list in a loop (YouTube 20.05):
 * the rows are read once before the loop, so that the whole page is planned from the first row. The rows are
 * synthetic, built like the rows of the server: 6 videos in a group of 3 rows, which hold the videos
 * {@code V0 V1 V2}, {@code V2 V3 V4 V5} and {@code V4 V5}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class LegacyGridReflowTest {
    private static final String[] VIDEOS = {"AAAAAAAAAA0", "AAAAAAAAAA1", "AAAAAAAAAA2",
            "AAAAAAAAAA3", "AAAAAAAAAA4", "AAAAAAAAAA5"};
    /** The cards of the rows of a group, as indexes of the videos. */
    private static final int[][] ROW_CARDS = {{0, 1, 2}, {2, 3, 4, 5}, {4, 5}};

    private static final String MEMBERS_ONLY_ICON = "yt_fill_experimental_star_circle";
    private static final String ROW_IDENTIFIER = "rich_grid_row.eml-ja|0123456789abcdef";
    private static final Pattern VIDEO_ID = Pattern.compile("/vi/([\\w-]{11})/");

    /** Every test uses its own row ids, the plans of earlier tests stay. */
    private static long nextRowId = 1797018401135000000L;

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "20.05.46";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(true);
    }

    @After
    public void tearDown() {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.resetToDefault();
    }

    @Test
    public void hidesTheMembersOnlyCardAndFillsItsPlace() throws IOException {
        List<byte[]> rows = page(Set.of(1));

        List<byte[]> converted = prefetchAndConvert(rows);

        Set<String> shown = new TreeSet<>();
        for (byte[] row : converted) {
            shown.addAll(videosOf(row));
        }
        assertEquals(new TreeSet<>(List.of(VIDEOS[0], VIDEOS[2], VIDEOS[3], VIDEOS[4], VIDEOS[5])), shown);
        // The public videos moved up: the first row holds the first 3 public videos.
        assertEquals(List.of(VIDEOS[0], VIDEOS[2], VIDEOS[3]), videosOf(converted.get(0)));
    }

    @Test
    public void replacesTheRowsThatLostAllTheirCardsByAnEmptyElement() throws IOException {
        // Only V0, V2 and V3 stay, which the first two rows hold.
        List<byte[]> rows = page(Set.of(1, 4, 5));

        List<byte[]> converted = prefetchAndConvert(rows);

        assertEquals(List.of(VIDEOS[0], VIDEOS[2], VIDEOS[3]), videosOf(converted.get(0)));
        assertArrayEquals(new byte[0], converted.get(2));
    }

    @Test
    public void readsTheRowsBeforeTheLoopAndOnlyRecordsThem() throws IOException {
        List<byte[]> rows = page(Set.of(1));
        List<Boolean> prefetching = new ArrayList<>();
        List<byte[]> duringPrefetch = new ArrayList<>();

        LegacyGridReflow.prefetch(rows, sources(rows, row -> {
            prefetching.add(LegacyGridReflow.isPrefetching());
            duringPrefetch.add(LegacyGridReflow.onElement(row));
        }));

        assertEquals(List.of(true, true, true), prefetching);
        // Nothing is rewritten while the page is incomplete.
        for (int index = 0; index < rows.size(); index++) {
            assertSame(rows.get(index), duringPrefetch.get(index));
        }
        assertFalse(LegacyGridReflow.isPrefetching());
    }

    @Test
    public void prefetchedButUnshownPageDoesNotMoveItsCardsIntoTheNextPage() throws IOException {
        List<byte[]> abandoned = page(Set.of(0, 1, 2, 3, 4));
        LegacyGridReflow.prefetch(abandoned, sources(abandoned, LegacyGridReflow::onElement));

        List<byte[]> next = prefetchAndConvert(page(Set.of(1)));
        assertEquals(List.of(VIDEOS[0], VIDEOS[2], VIDEOS[3]), videosOf(next.get(0)));
    }

    @Test
    public void leavesTheRowsAloneWhenThePageWasNotReadFirst() throws IOException {
        List<byte[]> rows = page(Set.of(1));

        for (byte[] row : rows) {
            assertSame(row, LegacyGridReflow.onElement(row));
        }
    }

    @Test
    public void leavesTheRowsAloneWhileTheSettingIsOff() throws IOException {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        List<byte[]> rows = page(Set.of(1));

        List<byte[]> converted = prefetchAndConvert(rows);

        for (int index = 0; index < rows.size(); index++) {
            assertSame(rows.get(index), converted.get(index));
        }
    }

    @Test
    public void rewritesAnElementEveryTimeTheAppReadsIt() throws IOException {
        List<byte[]> rows = page(Set.of(1));
        LegacyGridReflow.prefetch(rows, sources(rows, LegacyGridReflow::onElement));

        // The app reads each element more than once in the loop.
        byte[] first = LegacyGridReflow.onElement(rows.get(0));
        byte[] second = LegacyGridReflow.onElement(rows.get(0));

        assertNotSame(rows.get(0), first);
        assertArrayEquals(first, second);
    }

    @Test
    public void keepsConvertingWhenReadingAnElementFails() throws IOException {
        List<byte[]> rows = page(Set.of(1));

        LegacyGridReflow.prefetch(rows, sources(rows, row -> {
            throw new IllegalStateException("The item is not an element");
        }));

        assertFalse(LegacyGridReflow.isPrefetching());
        assertSame(rows.get(0), LegacyGridReflow.onElement(rows.get(0)));
    }

    private static List<byte[]> prefetchAndConvert(List<byte[]> rows) {
        LegacyGridReflow.prefetch(rows, sources(rows, LegacyGridReflow::onElement));

        List<byte[]> converted = new ArrayList<>();
        for (byte[] row : rows) {
            // The app converts an element more than once.
            LegacyGridReflow.onElement(row);
            converted.add(LegacyGridReflow.onElement(row));
        }
        return converted;
    }

    /** The objects that convert the items: they pass the bytes of the item through the hooks. */
    private static List<LegacyGridReflow.ElementSource> sources(List<byte[]> rows, ElementHook hook) {
        List<LegacyGridReflow.ElementSource> sources = new ArrayList<>();
        for (int index = 0; index < rows.size(); index++) {
            sources.add(item -> {
                hook.read((byte[]) item);
                return (byte[]) item;
            });
        }
        return sources;
    }

    private interface ElementHook {
        void read(byte[] element);
    }

    // region Rows

    /** The rows of a group of 3, with the cards of the videos at the indexes marked as members only. */
    private static List<byte[]> page(Set<Integer> membersOnly) throws IOException {
        nextRowId += 1000;
        List<byte[]> rows = new ArrayList<>();
        for (int number = 0; number < ROW_CARDS.length; number++) {
            rows.add(row(Long.toString(nextRowId + number), number, membersOnly));
        }
        return rows;
    }

    private static byte[] row(String id, int number, Set<Integer> membersOnly) throws IOException {
        byte[] cards = new byte[0];
        for (int video : ROW_CARDS[number]) {
            cards = concat(cards, delimited(1, card(VIDEOS[video], membersOnly.contains(video))));
        }

        byte[] grid = concat(delimited(2, cards), varint(4, number));
        byte[] layout = delimited(5, delimited(471792238, delimited(4, grid)));
        byte[] identifier = delimited(3, delimited(172035250, delimited(1, ascii(ROW_IDENTIFIER))));
        byte[] type = delimited(1, delimited(168777401, concat(identifier, layout)));

        byte[] key = concat(delimited(1, ascii(ROW_IDENTIFIER)), delimited(6, ascii(id)));
        return concat(type, delimited(2, delimited(183314536, key)));
    }

    private static byte[] card(String videoId, boolean membersOnly) throws IOException {
        byte[] thumbnail = delimited(1, delimited(1, ascii("https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg")));
        return membersOnly ? concat(thumbnail, delimited(3, ascii(MEMBERS_ONLY_ICON))) : thumbnail;
    }

    private static List<String> videosOf(byte[] row) {
        List<String> videos = new ArrayList<>();
        Matcher matcher = VIDEO_ID.matcher(new String(row, StandardCharsets.ISO_8859_1));
        while (matcher.find()) {
            videos.add(matcher.group(1));
        }
        return videos;
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] delimited(int field, byte[] payload) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream output = CodedOutputStream.newInstance(bytes);
        output.writeByteArray(field, payload);
        output.flush();
        return bytes.toByteArray();
    }

    private static byte[] varint(int field, int value) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream output = CodedOutputStream.newInstance(bytes);
        output.writeInt32(field, value);
        output.flush();
        return bytes.toByteArray();
    }

    private static byte[] concat(byte[] first, byte[] second) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(first.length + second.length);
        bytes.write(first);
        bytes.write(second);
        return bytes.toByteArray();
    }

    // endregion
}
