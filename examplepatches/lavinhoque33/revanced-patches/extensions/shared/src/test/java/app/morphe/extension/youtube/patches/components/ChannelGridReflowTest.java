/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-11.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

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
