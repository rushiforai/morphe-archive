/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * The reflow of the grid of the channel Videos tab (issue 159), on the bytes of four rows that YouTube 21.45.90
 * sent for {@code @TQQQCRAZY/videos}, which are the test resources. The rows are the first rows of the page, in
 * order:
 * <pre>
 * 1797018401135333559  number 0  gRe_gwljy-E* 449TcLA9vM4  z1JzeuvRyX8*
 * 1797018401135333560  number 1  z1JzeuvRyX8* 4t4tawNHAS4  FnMbzJlWBh8* NIf7U_7Pjy0
 * 1797018401135333561  number 2  FnMbzJlWBh8* NIf7U_7Pjy0
 * 1797018401135333562  number 0  DDsuW6eYw2Y* pMUKKRvlB30  jEHNdwnK17I*
 * </pre>
 * The videos that are marked are members only. The rows 559 to 561 are one group of 6 videos.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ChannelGridReflowTest {
    /** Field numbers from the element to the cards of a row, and the number of the row next to them. */
    private static final int[] CARDS_PATH = {1, 168777401, 5, 471792238, 4, 2};
    private static final int[] ROW_PATH = {1, 168777401, 5, 471792238, 4};
    private static final int[] ID_PATH = {2};
    private static final int[] THEME_PATH = {1, 168777401, 6};
    private static final int CARD_FIELD = 1;
    private static final int NUMBER_FIELD = 4;

    private static final String CHANNEL_ID = "UC1234567890123456789012";
    private static final int THUMBNAIL_FIELD = 1;
    private static final int PROGRESS_FIELD = 5;

    private static final String ROW_ID_559 = "1797018401135333559";
    private static final String[] ROW_FILES = {
            "row-1797018401135333559-3cards.pb",
            "row-1797018401135333560-4cards.pb",
            "row-1797018401135333561-2cards.pb",
            "row-1797018401135333562-3cards.pb",
    };

    private static final Pattern VIDEO_ID = Pattern.compile("/vi/([\\w-]{11})/");

    /** Every test uses its own row ids, the plans of earlier tests stay. */
    private static long nextRowId = 1797018401135000000L;

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(true);
        FeedComponentsFilter.setBrowseId(CHANNEL_ID);
    }

    @After
    public void tearDown() {
        FeedComponentsFilter.clearBrowseId();
        Settings.HIDE_WATCHED_VIDEOS.resetToDefault();
        Settings.UNWATCHED_VIDEOS_CHANNELS.resetToDefault();
        Settings.WATCHED_VIDEO_PERCENTAGE.resetToDefault();
    }

    @Test
    public void publicVideosFillTheFreedPlacesOfBothLayouts() throws IOException {
        List<byte[]> rows = recordPage();

        List<byte[]> decoded = decodeAll(rows);

        // Public videos in order: 449TcLA9vM4 4t4tawNHAS4 NIf7U_7Pjy0 pMUKKRvlB30. The group of 6 has 3 of them
        // (the 2 column layout shows the first 2 of a row, the 3 column layout skips the number of the row).
        assertEquals(List.of("449TcLA9vM4", "4t4tawNHAS4", "NIf7U_7Pjy0"), videosOf(decoded.get(0)));
        assertEquals(List.of("NIf7U_7Pjy0", "pMUKKRvlB30"), videosOf(decoded.get(1)));
        assertEquals(List.of(0, 1), List.of(numberOf(decoded.get(0)), numberOf(decoded.get(1))));
        assertEquals(List.of(), videosOf(decoded.get(2)));
        assertEquals(List.of(), videosOf(decoded.get(3)));
    }

    @Test
    public void rowsThatLostAllTheirVideosAreEmptiedAndTheOthersAreNot() throws IOException {
        List<byte[]> rows = recordPage();
        decodeAll(rows);

        assertFalse(ChannelGridReflow.isEmptiedRow(rows.get(0)));
        assertFalse(ChannelGridReflow.isEmptiedRow(rows.get(1)));
        assertTrue(ChannelGridReflow.isEmptiedRow(rows.get(2)));
        assertTrue(ChannelGridReflow.isEmptiedRow(rows.get(3)));

        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        assertFalse(ChannelGridReflow.isEmptiedRow(rows.get(2)));
    }

    @Test
    public void theEmptiedRowIsFoundByTheBufferOfItsComponentToo() throws IOException {
        List<byte[]> rows = recordRealPage();
        byte[] componentBuffer = resource("row-1797018401135333559-component-buffer.pb");

        assertEquals(ROW_ID_559, ChannelGridReflow.rowKey(rows.get(0)));
        assertEquals(ROW_ID_559, ChannelGridReflow.rowKey(componentBuffer));
        assertEquals("1797018401135333561", ChannelGridReflow.rowKey(rows.get(2)));

        decodeAll(rows);
        assertFalse(ChannelGridReflow.isEmptiedRow(componentBuffer));
    }

    @Test
    public void theRewrittenRowsAreValidMessagesThatKeepTheirIdentity() throws IOException {
        List<byte[]> rows = recordPage();

        List<byte[]> decoded = decodeAll(rows);

        for (int index = 0; index < rows.size(); index++) {
            byte[] row = decoded.get(index);
            assertNotNull(ProtoNode.parse(row));
            assertEquals(ChannelGridReflow.rowKey(rows.get(index)), ChannelGridReflow.rowKey(row));

            // Only the cards and the number change, the id of the row and its theme stay.
            assertArrayEquals(fieldPayload(rows.get(index), ID_PATH), fieldPayload(row, ID_PATH));
            assertArrayEquals(fieldPayload(rows.get(index), THEME_PATH), fieldPayload(row, THEME_PATH));
        }
        // A card is written back as it was received.
        assertTrue(contains(decoded.get(0), cardBytes(rows.get(0), 1)));
    }

    @Test
    public void everyRowIsPlannedOnceAndKeepsItsPlan() throws IOException {
        List<byte[]> rows = recordPage();

        byte[] first = ChannelGridReflow.rewrite(rows.get(0));
        byte[] again = ChannelGridReflow.rewrite(rows.get(0));

        assertSame(first, again);
    }

    @Test
    public void aRowThatDiffersFromTheRecordedRowIsNotRewritten() throws IOException {
        List<byte[]> rows = recordPage();
        byte[] changed = rows.get(0).clone();
        changed[changed.length / 2] ^= 1;

        assertSame(changed, ChannelGridReflow.rewrite(changed));
    }

    @Test
    public void rowsThatAreNotInTheOrderOfTheirGroupsAreNotChanged() throws IOException {
        List<byte[]> rows = pageRows();
        byte[][] misordered = {rows.get(1), rows.get(0), rows.get(2), rows.get(3)};
        for (byte[] row : misordered) {
            ChannelGridReflow.recordElement(row);
        }

        for (byte[] row : misordered) {
            assertSame(row, ChannelGridReflow.rewrite(row));
        }
        assertFalse(ChannelGridReflow.isEmptiedRow(rows.get(2)));
    }

    @Test
    public void aPageWithoutMembersOnlyVideosIsNotChanged() throws IOException {
        List<byte[]> rows = new ArrayList<>();
        for (byte[] row : pageRows()) {
            rows.add(withoutBadges(row));
        }
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }

        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
            assertFalse(ChannelGridReflow.isEmptiedRow(row));
        }
    }

    @Test
    public void theNextPageIsPlannedByItself() throws IOException {
        List<byte[]> first = recordPage();
        decodeAll(first);

        List<byte[]> second = recordPage();
        List<byte[]> decoded = decodeAll(second);

        assertEquals(List.of("449TcLA9vM4", "4t4tawNHAS4", "NIf7U_7Pjy0"), videosOf(decoded.get(0)));
        assertTrue(ChannelGridReflow.isEmptiedRow(second.get(3)));
    }

    @Test
    public void otherElementsAreNeitherRecordedNorRewritten() throws IOException {
        byte[] chipBar = resource("channels-chip-bar.pb");

        assertSame(chipBar, ChannelGridReflow.recordElement(chipBar));
        assertSame(chipBar, ChannelGridReflow.rewrite(chipBar));
        assertFalse(ChannelGridReflow.isEmptiedRow(chipBar));
    }

    @Test
    public void nothingChangesWhenTheSettingIsOff() throws IOException {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        List<byte[]> rows = recordPage();

        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
        }
    }

    // region Watched videos (issue 171)

    @Test
    public void watchedVideosAreDroppedAndTheOthersFillTheirPlaces() throws IOException {
        hideOnlyWatched();
        // 4t4tawNHAS4 is watched to 10 % in the response and stays, 449TcLA9vM4 is watched completely.
        List<byte[]> rows = watchedPage(Map.of("449TcLA9vM4", 1f));

        List<byte[]> decoded = decodeAll(rows);

        assertEquals(List.of("gRe_gwljy-E", "z1JzeuvRyX8", "4t4tawNHAS4"), videosOf(decoded.get(0)));
        assertEquals(List.of("4t4tawNHAS4", "FnMbzJlWBh8", "NIf7U_7Pjy0", "DDsuW6eYw2Y"), videosOf(decoded.get(1)));
        assertEquals(List.of("NIf7U_7Pjy0", "DDsuW6eYw2Y"), videosOf(decoded.get(2)));
        assertEquals(List.of("pMUKKRvlB30", "jEHNdwnK17I"), videosOf(decoded.get(3)));
        assertEquals(List.of(0, 1, 2, 0), numbersOf(decoded));
    }

    @Test
    public void partlyWatchedVideosStay() throws IOException {
        hideOnlyWatched();
        // The rows have 449TcLA9vM4 and 4t4tawNHAS4 watched to 10 %.
        List<byte[]> rows = recordPage();

        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
            assertFalse(ChannelGridReflow.isEmptiedRow(row));
        }
    }

    @Test
    public void aVideoIsWatchedFromTheSetPercentage() throws IOException {
        hideOnlyWatched();
        Settings.WATCHED_VIDEO_PERCENTAGE.save(70);

        List<byte[]> decoded = decodeAll(watchedPage(Map.of("449TcLA9vM4", 0.7f, "4t4tawNHAS4", 0.69f)));

        assertFalse(videosOfAll(decoded).contains("449TcLA9vM4"));
        assertTrue(videosOfAll(decoded).contains("4t4tawNHAS4"));
    }

    @Test
    public void aRowWithOnlyWatchedVideosIsEmptied() throws IOException {
        hideOnlyWatched();
        List<byte[]> rows = watchedPage(Map.of("DDsuW6eYw2Y", 1f, "pMUKKRvlB30", 0.95f, "jEHNdwnK17I", 1f));

        List<byte[]> decoded = decodeAll(rows);

        assertEquals(List.of("gRe_gwljy-E", "449TcLA9vM4", "z1JzeuvRyX8"), videosOf(decoded.get(0)));
        assertFalse(ChannelGridReflow.isEmptiedRow(rows.get(2)));
        assertTrue(ChannelGridReflow.isEmptiedRow(rows.get(3)));
        assertEquals(List.of(), videosOf(decoded.get(3)));
    }

    @Test
    public void aRowIsPlannedAgainWhenItsVideoGotWatched() throws IOException {
        hideOnlyWatched();
        List<byte[]> before = watchedPage(Map.of());
        for (byte[] row : before) {
            ChannelGridReflow.recordElement(row);
        }
        assertSame(before.get(0), ChannelGridReflow.rewrite(before.get(0)));

        // The same rows of the next load of the page, with the video watched.
        List<byte[]> after = new ArrayList<>();
        for (byte[] row : before) {
            after.add(withProgress(row, "449TcLA9vM4", 1f));
        }
        for (byte[] row : after) {
            ChannelGridReflow.recordElement(row);
        }

        assertFalse(videosOfAll(decodeAll(after)).contains("449TcLA9vM4"));
    }

    @Test
    public void theSettingsChangeThePlanOfRowsThatAreLoadedAgain() throws IOException {
        hideOnlyWatched();
        List<byte[]> rows = watchedPage(Map.of("449TcLA9vM4", 1f));
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }
        assertFalse(videosOfAll(decodeAll(rows)).contains("449TcLA9vM4"));

        Settings.HIDE_WATCHED_VIDEOS.save(false);
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }
        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
            assertFalse(ChannelGridReflow.isEmptiedRow(row));
        }

        Settings.HIDE_WATCHED_VIDEOS.save(true);
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }
        assertFalse(videosOfAll(decodeAll(rows)).contains("449TcLA9vM4"));
    }

    @Test
    public void watchedVideosOfOtherPagesAndOfTheOtherSettingStay() throws IOException {
        hideOnlyWatched();
        FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
        List<byte[]> rows = watchedPage(Map.of("449TcLA9vM4", 1f));
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }
        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
        }

        FeedComponentsFilter.setBrowseId(CHANNEL_ID);
        Settings.UNWATCHED_VIDEOS_CHANNELS.save(false);
        List<byte[]> otherRows = watchedPage(Map.of("449TcLA9vM4", 1f));
        for (byte[] row : otherRows) {
            ChannelGridReflow.recordElement(row);
            assertSame(row, ChannelGridReflow.rewrite(row));
        }
    }

    @Test
    public void aPageThatChangesAndRevertsGetsAllItsCardsBackEvenInUnchangedRows() throws IOException {
        hideOnlyWatched();
        List<byte[]> base = pageRows();
        List<byte[]> watched = withProgressOfAll(base, "449TcLA9vM4", 1f);
        // The tail rows keep their bytes in every load, only the first row changes.
        for (int index = 1; index < base.size(); index++) {
            assertArrayEquals(base.get(index), watched.get(index));
        }

        loadPage(watched);
        List<byte[]> compacted = decodeAll(watched);
        assertFalse(videosOfAll(compacted).contains("449TcLA9vM4"));
        assertEquals(List.of("pMUKKRvlB30", "jEHNdwnK17I"), videosOf(compacted.get(3)));

        // The progress rewinds, so no card is dropped: no row keeps the cards of the earlier plan.
        loadPage(base);
        for (byte[] row : base) {
            assertSame(row, ChannelGridReflow.rewrite(row));
            assertFalse(ChannelGridReflow.isEmptiedRow(row));
        }

        // Watched again: the same result as the first time.
        loadPage(watched);
        List<byte[]> again = decodeAll(watched);
        for (int index = 0; index < watched.size(); index++) {
            assertArrayEquals(compacted.get(index), again.get(index));
        }
    }

    @Test
    public void aRowThatStopsBeingEmptiedIsShownAgain() throws IOException {
        hideOnlyWatched();
        List<byte[]> base = pageRows();
        List<byte[]> watched = base;
        for (String video : List.of("DDsuW6eYw2Y", "pMUKKRvlB30", "jEHNdwnK17I")) {
            watched = withProgressOfAll(watched, video, 1f);
        }

        loadPage(watched);
        decodeAll(watched);
        assertTrue(ChannelGridReflow.isEmptiedRow(base.get(3)));

        loadPage(base);
        assertSame(base.get(3), ChannelGridReflow.rewrite(base.get(3)));
        assertFalse(ChannelGridReflow.isEmptiedRow(base.get(3)));
    }

    @Test
    public void rowsOfAnotherPercentageAreNeverPlannedWithTheEarlierOnes() throws IOException {
        hideOnlyWatched();
        List<byte[]> rows = withProgressOfAll(pageRows(), "449TcLA9vM4", 1f);
        ChannelGridReflow.recordElement(rows.get(0));
        ChannelGridReflow.recordElement(rows.get(1));

        // The setting changes while the page is still being recorded.
        Settings.WATCHED_VIDEO_PERCENTAGE.save(50);
        ChannelGridReflow.recordElement(rows.get(2));
        ChannelGridReflow.recordElement(rows.get(3));

        for (byte[] row : rows) {
            assertSame(row, ChannelGridReflow.rewrite(row));
        }
    }

    @Test
    public void membersOnlyAndWatchedVideosAreDroppedTogether() throws IOException {
        Settings.HIDE_WATCHED_VIDEOS.save(true);
        List<byte[]> rows = watchedPage(Map.of("449TcLA9vM4", 1f));
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }

        List<String> videos = videosOfAll(decodeAll(rows));

        // The members only videos are gRe_gwljy-E, z1JzeuvRyX8, FnMbzJlWBh8, DDsuW6eYw2Y and jEHNdwnK17I.
        assertEquals(List.of("4t4tawNHAS4", "NIf7U_7Pjy0", "pMUKKRvlB30"), videos);
    }

    private static void loadPage(List<byte[]> rows) {
        for (byte[] row : rows) {
            // The app parses every element twice.
            ChannelGridReflow.recordElement(row);
            ChannelGridReflow.recordElement(row);
        }
    }

    private static List<byte[]> withProgressOfAll(List<byte[]> rows, String videoId, float progress)
            throws IOException {
        List<byte[]> result = new ArrayList<>();
        for (byte[] row : rows) {
            result.add(withProgress(row, videoId, progress));
        }
        return result;
    }

    private static void hideOnlyWatched() {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        Settings.HIDE_WATCHED_VIDEOS.save(true);
        Settings.UNWATCHED_VIDEOS_CHANNELS.save(true);
        Settings.WATCHED_VIDEO_PERCENTAGE.save(90);
    }

    /** The rows of a page, recorded, with the progress of the videos set. */
    private static List<byte[]> watchedPage(Map<String, Float> progressByVideo) throws IOException {
        List<byte[]> rows = new ArrayList<>();
        for (byte[] row : pageRows()) {
            byte[] watchedRow = row;
            for (Map.Entry<String, Float> video : progressByVideo.entrySet()) {
                watchedRow = withProgress(watchedRow, video.getKey(), video.getValue());
            }
            rows.add(watchedRow);
            ChannelGridReflow.recordElement(watchedRow);
            ChannelGridReflow.recordElement(watchedRow);
        }
        return rows;
    }

    /** The row with the watched fraction in the thumbnail of the cards of the video, which is a card field. */
    private static byte[] withProgress(byte[] row, String videoId, float progress) throws IOException {
        List<ProtoNode> root = ProtoNode.parse(row);
        for (ProtoNode card : ProtoNode.message(root, CARDS_PATH)) {
            if (card.getFieldNumber() != CARD_FIELD || !isCardOf(card, videoId)) {
                continue;
            }

            ProtoNode thumbnail = ProtoNode.field(ProtoNode.message(card.children, THUMBNAIL_FIELD), THUMBNAIL_FIELD);
            byte[] others = ProtoNode.encode(output -> {
                for (ProtoNode child : thumbnail.children) {
                    if (child.getFieldNumber() != PROGRESS_FIELD) {
                        child.writeTo(output);
                    }
                }
            });
            thumbnail.setPayload(ProtoNode.concat(others,
                    ProtoNode.encode(output -> output.writeFloat(PROGRESS_FIELD, progress))));
        }
        return ProtoNode.write(root);
    }

    private static boolean isCardOf(ProtoNode card, String videoId) {
        return new String(card.getPayload(), StandardCharsets.ISO_8859_1).contains("/vi/" + videoId + "/");
    }

    private static List<Integer> numbersOf(List<byte[]> rows) {
        List<Integer> numbers = new ArrayList<>();
        for (byte[] row : rows) {
            numbers.add(numberOf(row));
        }
        return numbers;
    }

    /** The videos of the rows that the 2 column layout shows, which are the first 2 cards of every row. */
    private static List<String> videosOfAll(List<byte[]> rows) {
        List<String> videos = new ArrayList<>();
        for (byte[] row : rows) {
            for (String video : videosOf(row)) {
                if (!videos.contains(video)) {
                    videos.add(video);
                }
            }
        }
        return videos;
    }

    // endregion

    // region Helpers

    /** The first 16 digits of ids that no earlier test used. */
    private static String nextIdPrefix() {
        nextRowId += 1000;
        return Long.toString(nextRowId).substring(0, 16);
    }

    /** The rows of the page, each with a row id of its own. */
    private static List<byte[]> pageRows() throws IOException {
        List<byte[]> rows = new ArrayList<>();
        final String idPrefix = nextIdPrefix();
        for (int index = 0; index < ROW_FILES.length; index++) {
            rows.add(withRowId(resource(ROW_FILES[index]), idPrefix + "00" + (index + 1)));
        }
        return rows;
    }

    private static List<byte[]> recordPage() throws IOException {
        List<byte[]> rows = pageRows();
        for (byte[] row : rows) {
            // The app parses every element twice.
            ChannelGridReflow.recordElement(row);
            ChannelGridReflow.recordElement(row);
        }
        return rows;
    }

    /** Records the rows as the server sent them, with their real ids. */
    private static List<byte[]> recordRealPage() throws IOException {
        List<byte[]> rows = new ArrayList<>();
        for (String file : ROW_FILES) {
            rows.add(resource(file));
        }
        for (byte[] row : rows) {
            ChannelGridReflow.recordElement(row);
        }
        return rows;
    }

    private static List<byte[]> decodeAll(List<byte[]> rows) {
        List<byte[]> decoded = new ArrayList<>();
        for (byte[] row : rows) {
            decoded.add(ChannelGridReflow.rewrite(row));
        }
        return decoded;
    }

    private static byte[] resource(String name) throws IOException {
        try (InputStream input = ChannelGridReflowTest.class.getResourceAsStream("/gridreflow/" + name)) {
            assertNotNull(name, input);
            return input.readAllBytes();
        }
    }

    /** The row with the id of the row replaced by another id of the same length. */
    private static byte[] withRowId(byte[] row, String newId) {
        final String oldId = ChannelGridReflow.rowKey(row);
        assertNotNull(oldId);
        assertEquals(oldId.length(), newId.length());

        byte[] oldBytes = oldId.getBytes(StandardCharsets.US_ASCII);
        byte[] newBytes = newId.getBytes(StandardCharsets.US_ASCII);
        byte[] result = row.clone();
        for (int index = ChannelGridReflow.indexOf(result, oldBytes); index >= 0;
             index = ChannelGridReflow.indexOf(result, oldBytes)) {
            System.arraycopy(newBytes, 0, result, index, newBytes.length);
        }
        return result;
    }

    private static List<ProtoNode> cardsOf(byte[] row) {
        List<ProtoNode> cards = new ArrayList<>();
        for (ProtoNode node : ProtoNode.message(ProtoNode.parse(row), CARDS_PATH)) {
            if (node.getFieldNumber() == CARD_FIELD) {
                cards.add(node);
            }
        }
        return cards;
    }

    private static byte[] cardBytes(byte[] row, int index) {
        return cardsOf(row).get(index).getPayload();
    }

    private static List<String> videosOf(byte[] row) {
        List<String> videos = new ArrayList<>();
        for (ProtoNode card : cardsOf(row)) {
            Matcher matcher = VIDEO_ID.matcher(new String(card.getPayload(), StandardCharsets.ISO_8859_1));
            assertTrue(matcher.find());
            videos.add(matcher.group(1));
        }
        return videos;
    }

    private static int numberOf(byte[] row) {
        return ProtoNode.field(ProtoNode.message(ProtoNode.parse(row), ROW_PATH), NUMBER_FIELD)
                .getVarint().intValue();
    }

    private static byte[] fieldPayload(byte[] row, int[] path) {
        List<ProtoNode> message = ProtoNode.message(ProtoNode.parse(row), Arrays.copyOf(path, path.length - 1));
        return ProtoNode.field(message, path[path.length - 1]).getPayload();
    }

    private static boolean contains(byte[] bytes, byte[] part) {
        return ChannelGridReflow.indexOf(bytes, part) >= 0;
    }

    /** The row with the icon of the badge renamed, which is how a page without members only videos looks. */
    private static byte[] withoutBadges(byte[] row) {
        byte[] icon = "yt_fill_experimental_star_circle".getBytes(StandardCharsets.US_ASCII);
        byte[] other = "yt_fill_experimental_moon_circle".getBytes(StandardCharsets.US_ASCII);
        byte[] result = row.clone();
        for (int index = ChannelGridReflow.indexOf(result, icon); index >= 0;
             index = ChannelGridReflow.indexOf(result, icon)) {
            System.arraycopy(other, 0, result, index, icon.length);
        }
        return result;
    }

    // endregion
}
