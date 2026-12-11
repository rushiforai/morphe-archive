/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavinhoque33, 2026-12-10.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.IDENTIFIER;
import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.PATH;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.Filter.FilterContentType;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * "Hide 'Members only' videos" (issue 131). The badge text is localized, so a video is told apart by the icon
 * of its badge, and the channel filter bar loses its 'Members only' chip.
 * <p>
 * The buffers and the filter bar below are synthetic: they hold the icon names and the chip id of Morphe's
 * logs, and follow the field numbers the filter reads, but they are not captured buffers of an account
 * that shows members only videos. The Videos tab tests (issue 150) use the identifier, the paths and the
 * strings logged by YouTube 21.45.90 for a channel that has members only videos.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MembersOnlyVideosFilterTest {
    private static final String LOCKUP_ID = "lockup.eml-fe|8c3f407b04ae7a1f";
    private static final String COMPACT_VIDEO_ID = "compact_video.eml|f1e2d3c4b5a69788";
    private static final String GRID_VIDEO_ID = "grid_video_wrapper.eml-fe|1a2b3c4d5e6f7081";
    private static final String FEED_VIDEO_ID = "video_lockup_with_attachment.eml-fe|ae0b730421953a37";
    private static final String SHELF_HEADER_ID = "shelf_header.eml-fe|9c8b7a6d5e4f3021";

    private static final String ROOT = "|CellType|";
    private static final String FIRST_CONTAINER = "|CellType|ContainerType|";

    /** The card of the channel Videos tab of YouTube 21.45.90. */
    private static final String VIDEOS_TAB_CARD = "compact_video.eml-fe|f96fafc624e4567f";

    private static final byte[] BADGE_BUFFER = ascii("\n\030yt_fill_experimental_star_circle_24");
    private static final byte[] LEGACY_BADGE_BUFFER = ascii("\n\031yt_fill_memberships_black_24");
    private static final byte[] LIVE_BUFFER = ascii("\n\025yt_outline_live_black_24");
    private static final byte[] MEMBERS_PLAYLIST_BUFFER = ascii("\n\042VLUUMOexampleChannelPlaylistId");
    private static final byte[] PUBLIC_PLAYLIST_BUFFER = ascii("\n\042VLPLexampleChannelPlaylistId");

    /*
     * Strings of the Videos tab of @LinusTechTips in YouTube 21.45.90, as the debug log prints them. The log
     * replaces the bytes between the strings with a separator, so the fixtures keep only the strings.
     */

    /** The root of a members only card: the whole card, with the icon of the badge in its metadata. */
    private static final byte[] VIDEOS_TAB_MEMBERS_ROOT = ascii(
            "Extras - AMD Upgrade Luke - 35 minutes, 12 seconds - Go to channel - Linus Tech Tips, Verified"
                    + " - 7 days ago - Members only - play video\" eml.cvr( UCXuqSBlHAE6Xw-yeJA0Tunw"
                    + " faMlEnwYx6Y Play on different device metadata.eml-fe|dc226b50c5f22c30*"
                    + " 7d ago Members only :)yt_fill_experimental_star_circle_black_36H Members only8"
                    + " theme|aea40b40ac2fb307 capabilities|fd6ff4e752d0606c");

    /** The first container of a members only card: the thumbnail and the metadata with the badge. */
    private static final byte[] VIDEOS_TAB_MEMBERS_FIRST_CONTAINER = ascii(
            "!thumbnail.eml-fe|499a07cbbac43984* https://i.ytimg.com/vi/faMlEnwYx6Y/hqdefault.jpg"
                    + " metadata.eml-fe|dc226b50c5f22c30* Members only :)"
                    + "yt_fill_experimental_star_circle_black_36H Members only8");

    /** The metadata of the card that holds the badge: a part of the card, not a card. */
    private static final byte[] VIDEOS_TAB_MEMBERS_BADGE_CONTAINER = ascii(
            " metadata.eml-fe|dc226b50c5f22c30* Members only :)yt_fill_experimental_star_circle_black_36H"
                    + " Members only8 theme|aea40b40ac2fb307 capabilities|fd6ff4e752d0606c");

    /** The root and the first container of a public card of the same list. */
    private static final byte[] VIDEOS_TAB_PUBLIC_ROOT = ascii(
            "The World's First 4K Monitor Was INSANE - 17 minutes, 52 seconds - Go to channel - Linus Tech Tips,"
                    + " Verified - 1.5 million views - 23 hours ago - play video\" eml.cvr( UCXuqSBlHAE6Xw-yeJA0Tunw"
                    + " SiIsHbsI_oY Play on different device Action menu0 theme|aea40b40ac2fb307"
                    + " capabilities|fd6ff4e752d0606c");
    private static final byte[] VIDEOS_TAB_PUBLIC_FIRST_CONTAINER = ascii(
            "!thumbnail.eml-fe|499a07cbbac43984* https://i.ytimg.com/vi/SiIsHbsI_oY/hqdefault.jpg"
                    + " metadata.eml-fe|dc226b50c5f22c30* 1.5M views 23 hours ago theme|aea40b40ac2fb307");

    /*
     * Strings of the Videos tab of @TQQQCRAZY in the 2-column grid (window of 780 dp) in YouTube 21.45.90.
     * A row is one component, 'rich_grid_row'. It is converted for each of its two cards, with the buffer of the
     * card, and for its container, with the buffers of both cards. The image urls are shortened.
     */
    private static final String GRID_ROW = "rich_grid_row.eml-js-fe|b38f9ab5cd4c19b7";

    private static final String GRID_MEMBERS_CARD =
            "'video_lockup.eml-js-fe|d97472ca7ce8cd1f* https://i.ytimg.com/vi/z1JzeuvRyX8/hqdefault.jpg"
                    + " 3:39 3 minutes, 39 secondsh AI plan to save up QLD and buy an apartment once the profits grow."
                    + " 16h ago2m Members only :)yt_fill_experimental_star_circle_black_36H Members only8 16h ago2+"
                    + "https://www.youtube.com/watch?v=z1JzeuvRyX8 I plan to save up QLD and buy an apartment once"
                    + " the profits grow. - 3 minutes, 39 seconds -  - TQQQ  - 16 hours ago - Members only"
                    + " - play video Action menu\" UCeUP5Kb-EDDplwAi0H02XlA z1JzeuvRyX8*";

    private static final String GRID_PUBLIC_CARD =
            "'video_lockup.eml-js-fe|d97472ca7ce8cd1f* https://i.ytimg.com/vi/4t4tawNHAS4/hqdefault.jpg"
                    + " 4:10 4 minutes, 10 secondsh GLong-term investment in U.S. stocks is becoming increasingly"
                    + " difficult.    33K   17h ago8    33K   17h agoB] %yt_outline_experimental_play_black_24"
                    + " 2+https://www.youtube.com/watch?v=4t4tawNHAS4 Long-term investment in U.S. stocks is becoming"
                    + " increasingly difficult. - 4 minutes, 10 seconds -  - TQQQ  - 33 thousand views - 17 hours ago"
                    + " - play video Action menu\" UCeUP5Kb-EDDplwAi0H02XlA 4t4tawNHAS4*";

    private static final byte[] GRID_MEMBERS_CARD_BUFFER = ascii(GRID_MEMBERS_CARD);
    private static final byte[] GRID_PUBLIC_CARD_BUFFER = ascii(GRID_PUBLIC_CARD);
    private static final byte[] GRID_ROW_BUFFER = ascii(GRID_MEMBERS_CARD + GRID_PUBLIC_CARD);
    private static final byte[] GRID_PUBLIC_ROW_BUFFER = ascii(GRID_PUBLIC_CARD + GRID_PUBLIC_CARD);
    private static final byte[] GRID_WIDE_ROW_BUFFER =
            ascii(GRID_PUBLIC_CARD + GRID_MEMBERS_CARD + GRID_PUBLIC_CARD);
    private static final Buffer UNEXPECTED_ENCODE = () -> {
        throw new AssertionError("This component should not need its buffer encoded");
    };

    /** Field numbers of the channel filter bar element, the same values as in the filter. */
    private static final int CHIPS_FIELD = 37117;
    private static final int CHIP_LIST_ITEM_FIELD = 1;
    private static final int CHIP_FIELD = 2222;
    private static final int CHIP_ID_FIELD = 1;
    private static final int CHIP_TEXT_FIELD = 7;
    private static final String CHANNEL_FILTER_BAR = "channels_chip_bar.eml-fe|0f1e2d3c4b5a6978";
    private static final String MEMBERS_ONLY_CHIP_ID = "EhAKDgoD6gEACgcaBQoDggEA";
    private static final String ALL_CHIP_ID = "EhAKDgoD6gEACgcaBQoDeEXA";
    private static final String PUBLIC_CHIP_ID = "EhAKDgoD6gEACgcaBQoDhgEA";

    private FeedComponentsFilter filter;
    private List<StringFilterGroup> identifierCallbacks;
    private List<StringFilterGroup> pathCallbacks;

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.39.525";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(true);
        Settings.HIDE_LIVE_STREAMS.save(false);
        Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.save(false);

        filter = new FeedComponentsFilter();
        identifierCallbacks = callbacks("identifierCallbacks");
        pathCallbacks = callbacks("pathCallbacks");
    }

    @Test
    public void hidesTheVideoWhoseRootHasTheBadgeIcon() {
        for (String id : List.of(LOCKUP_ID, COMPACT_VIDEO_ID, GRID_VIDEO_ID, FEED_VIDEO_ID)) {
            assertTrue(id, isFiltered(id, id + ROOT, () -> BADGE_BUFFER));
        }
    }

    @Test
    public void hidesTheMembersOnlyCardOfTheVideosTabAndKeepsThePublicCard() {
        assertTrue(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + FIRST_CONTAINER,
                () -> VIDEOS_TAB_MEMBERS_FIRST_CONTAINER));
        assertTrue(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + ROOT, () -> VIDEOS_TAB_MEMBERS_ROOT));

        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + FIRST_CONTAINER,
                () -> VIDEOS_TAB_PUBLIC_FIRST_CONTAINER));
        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + ROOT, () -> VIDEOS_TAB_PUBLIC_ROOT));
    }

    @Test
    public void keepsTheBadgeContainersThatAreDeeperThanTheFirstContainerOfTheVideosTabCard() {
        // The metadata that holds the badge is two and three containers deep. Hiding it would leave the
        // thumbnail and the rest of the card in the list.
        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + FIRST_CONTAINER + "ContainerType|",
                () -> VIDEOS_TAB_MEMBERS_BADGE_CONTAINER));
        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + FIRST_CONTAINER + "ContainerType|ContainerType|",
                () -> VIDEOS_TAB_MEMBERS_BADGE_CONTAINER));
    }

    @Test
    public void hidesOnlyTheMembersOnlyCardOfAGridRow() {
        String firstContainer = GRID_ROW + FIRST_CONTAINER;

        assertTrue(isFiltered(GRID_ROW, firstContainer, () -> GRID_MEMBERS_CARD_BUFFER));
        assertFalse(isFiltered(GRID_ROW, firstContainer, () -> GRID_PUBLIC_CARD_BUFFER));
    }

    @Test
    public void keepsTheGridRowThatHoldsTheMembersOnlyCardAndPublicCards() {
        // The container of the cards holds the badge of one card, and hiding it would hide the other cards.
        assertFalse(isFiltered(GRID_ROW, GRID_ROW + FIRST_CONTAINER, () -> GRID_ROW_BUFFER));
        assertFalse(isFiltered(GRID_ROW, GRID_ROW + FIRST_CONTAINER, () -> GRID_WIDE_ROW_BUFFER));
        assertFalse(isFiltered(GRID_ROW, GRID_ROW + FIRST_CONTAINER, () -> GRID_PUBLIC_ROW_BUFFER));
        assertFalse(isFiltered(GRID_ROW, GRID_ROW + ROOT, () -> GRID_ROW_BUFFER));
    }

    @Test
    public void keepsTheComponentsBelowTheCardOfAGridRow() {
        // The metadata that holds the badge is part of the card. Hiding it would leave the thumbnail.
        String card = GRID_ROW + FIRST_CONTAINER + "video_lockup.eml-js-fe|d97472ca7ce8cd1f|ContainerType|";
        byte[] metadata = ascii("metadata.eml-fe|dc226b50c5f22c30* Members only :)"
                + "yt_fill_experimental_star_circle_black_36H Members only8");

        assertFalse(isFiltered(GRID_ROW, card, () -> metadata));
        assertFalse(isFiltered(GRID_ROW, card + "video_lockup_metadata.eml-fe|11c6617be287a6a0|ContainerType|",
                () -> metadata));
    }

    @Test
    public void keepsTheMembersOnlyCardOfAGridRowWhileTheSwitchIsOff() {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);

        assertFalse(isFiltered(GRID_ROW, GRID_ROW + FIRST_CONTAINER, UNEXPECTED_ENCODE));
    }

    @Test
    public void keepsTheMembersOnlyCardsOfTheVideosTabWhileTheSwitchIsOff() {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);

        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + ROOT, UNEXPECTED_ENCODE));
        assertFalse(isFiltered(VIDEOS_TAB_CARD, VIDEOS_TAB_CARD + FIRST_CONTAINER, UNEXPECTED_ENCODE));
    }

    @Test
    public void hidesTheVideoThatHasTheBadgeIconOnlyInItsFirstContainer() {
        // Older app versions have no icon in the root of the video, only in the container that holds the video.
        for (String id : List.of(LOCKUP_ID, COMPACT_VIDEO_ID, GRID_VIDEO_ID, FEED_VIDEO_ID)) {
            assertTrue(id, isFiltered(id, id + FIRST_CONTAINER, () -> BADGE_BUFFER));
            assertTrue(id, isFiltered(id, id + FIRST_CONTAINER, () -> LEGACY_BADGE_BUFFER));
        }
    }

    @Test
    public void hidesTheVideoOfAConvertedRootWithAnInheritedIdentifier() {
        // The path names the template of the root, while the identifier is the one of the converting component.
        assertTrue(isFiltered(FEED_VIDEO_ID, LOCKUP_ID + FIRST_CONTAINER, () -> BADGE_BUFFER));
    }

    @Test
    public void keepsVideosWithoutTheBadgeIcon() {
        for (String id : List.of(LOCKUP_ID, COMPACT_VIDEO_ID, GRID_VIDEO_ID, FEED_VIDEO_ID)) {
            assertFalse(id, isFiltered(id, id + ROOT, () -> LIVE_BUFFER));
            assertFalse(id, isFiltered(id, id + FIRST_CONTAINER, () -> LIVE_BUFFER));
        }
    }

    @Test
    public void hidesOnlyTheRootAndTheFirstContainerOfTheVideo() {
        // Hiding a deeper component would leave the rest of the video, and the same
        // icon list is in the buffer of all the components of the video.
        assertFalse(isFiltered(LOCKUP_ID, LOCKUP_ID + FIRST_CONTAINER + "ContainerType|", () -> BADGE_BUFFER));
        assertFalse(isFiltered(LOCKUP_ID, LOCKUP_ID + FIRST_CONTAINER + "TextType|", () -> BADGE_BUFFER));
        assertFalse(isFiltered(LOCKUP_ID, LOCKUP_ID + ROOT + "button.eml-fe|a1|CellType|", () -> BADGE_BUFFER));

        // A video that is part of the path of another element is not the root of its own.
        assertFalse(isFiltered(LOCKUP_ID, "horizontal_shelf.eml|a1" + FIRST_CONTAINER + LOCKUP_ID + FIRST_CONTAINER,
                () -> BADGE_BUFFER));
    }

    @Test
    public void keepsEveryVideoWhileTheSwitchIsOff() {
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);

        assertFalse(isFiltered(LOCKUP_ID, LOCKUP_ID + ROOT, UNEXPECTED_ENCODE));
        assertFalse(isFiltered(COMPACT_VIDEO_ID, COMPACT_VIDEO_ID + FIRST_CONTAINER, UNEXPECTED_ENCODE));
    }

    @Test
    public void membersOnlyAndLiveStreamSwitchesHideTheirOwnVideos() {
        // A live stream is not a members only video, and a members only video is not a live stream.
        assertFalse(isFiltered(FEED_VIDEO_ID, FEED_VIDEO_ID + ROOT, () -> LIVE_BUFFER));

        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        Settings.HIDE_LIVE_STREAMS.save(true);
        assertTrue(isFiltered(FEED_VIDEO_ID, FEED_VIDEO_ID + ROOT, () -> LIVE_BUFFER));
        assertFalse(isFiltered(FEED_VIDEO_ID, FEED_VIDEO_ID + ROOT, () -> BADGE_BUFFER));
    }

    @Test
    public void hidesTheMembersOnlyShelfHeaderByItsPlaylist() {
        assertTrue(isFiltered(SHELF_HEADER_ID, SHELF_HEADER_ID + ROOT, () -> MEMBERS_PLAYLIST_BUFFER));
        assertFalse(isFiltered(SHELF_HEADER_ID, SHELF_HEADER_ID + ROOT, () -> PUBLIC_PLAYLIST_BUFFER));
        assertFalse(isFiltered(SHELF_HEADER_ID, SHELF_HEADER_ID + FIRST_CONTAINER, () -> MEMBERS_PLAYLIST_BUFFER));

        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);
        assertFalse(isFiltered(SHELF_HEADER_ID, SHELF_HEADER_ID + ROOT, UNEXPECTED_ENCODE));
    }

    @Test
    public void removesOnlyTheMembersOnlyChipFromTheChannelFilterBar() throws IOException {
        byte[] filterBar = filterBar(CHANNEL_FILTER_BAR, chip(ALL_CHIP_ID, "All"),
                chip(MEMBERS_ONLY_CHIP_ID, "Members only"), chip(PUBLIC_CHIP_ID, "Public"));

        byte[] filtered = FeedComponentsFilter.hideMembersOnlyChip(filterBar);

        assertNotSame(filterBar, filtered);
        assertEquals(List.of(CHANNEL_FILTER_BAR, ALL_CHIP_ID, "All", PUBLIC_CHIP_ID, "Public"), textsOf(filtered));
        assertEquals(2, chipCount(filtered));
    }

    @Test
    public void keepsTheChannelFilterBarWhileTheSwitchIsOff() throws IOException {
        byte[] filterBar = filterBar(CHANNEL_FILTER_BAR, chip(ALL_CHIP_ID, "All"),
                chip(MEMBERS_ONLY_CHIP_ID, "Members only"));
        Settings.HIDE_MEMBERS_ONLY_VIDEOS.save(false);

        assertSame(filterBar, FeedComponentsFilter.hideMembersOnlyChip(filterBar));
    }

    @Test
    public void keepsAFilterBarWithoutTheMembersOnlyChip() throws IOException {
        byte[] filterBar = filterBar(CHANNEL_FILTER_BAR, chip(ALL_CHIP_ID, "All"), chip(PUBLIC_CHIP_ID, "Public"));

        assertSame(filterBar, FeedComponentsFilter.hideMembersOnlyChip(filterBar));
    }

    @Test
    public void neverTouchesAnotherElementThatHoldsTheChipId() throws IOException {
        byte[] otherElement = filterBar("chip_bar.eml-fe|0f1e2d3c4b5a6978",
                chip(ALL_CHIP_ID, "All"), chip(MEMBERS_ONLY_CHIP_ID, "Members only"));

        assertSame(otherElement, FeedComponentsFilter.hideMembersOnlyChip(otherElement));
    }

    private static List<String> textsOf(byte[] element) {
        List<ProtoNode> parsed = ProtoNode.parse(element);
        assertNotNull(parsed);
        return ProtoNode.texts(parsed);
    }

    private static int chipCount(byte[] element) {
        List<ProtoNode> parsed = ProtoNode.parse(element);
        assertNotNull(parsed);
        return ProtoNode.findMessages(parsed, CHIPS_FIELD, CHIP_LIST_ITEM_FIELD, CHIP_FIELD).size();
    }

    /** A channel filter bar element: its identifier and one list of chip items. */
    private static byte[] filterBar(String identifier, byte[]... chips) throws IOException {
        ByteArrayOutputStream list = new ByteArrayOutputStream();
        for (byte[] chip : chips) {
            list.write(message(CHIP_LIST_ITEM_FIELD, chip));
        }
        return concat(text(1, identifier), message(CHIPS_FIELD, list.toByteArray()));
    }

    /** The chip that is the only field of its list item, with its id and its text. */
    private static byte[] chip(String id, String label) throws IOException {
        return message(CHIP_FIELD, concat(text(CHIP_ID_FIELD, id), text(CHIP_TEXT_FIELD, label)));
    }

    private static byte[] text(int fieldNumber, String value) throws IOException {
        return ProtoNode.encode(output -> output.writeString(fieldNumber, value));
    }

    private static byte[] message(int fieldNumber, byte[] payload) throws IOException {
        return ProtoNode.encode(output -> output.writeByteArray(fieldNumber, payload));
    }

    private static byte[] concat(byte[]... parts) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            bytes.write(part);
        }
        return bytes.toByteArray();
    }

    private static byte[] ascii(String value) {
        return value.getBytes(StandardCharsets.US_ASCII);
    }

    @SuppressWarnings("unchecked")
    private List<StringFilterGroup> callbacks(String fieldName) throws ReflectiveOperationException {
        Field field = Filter.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (List<StringFilterGroup>) field.get(filter);
    }

    private boolean isFiltered(String identifier, String path, Buffer buffer) {
        return matches(identifierCallbacks, identifier, IDENTIFIER, path, buffer)
                || matches(pathCallbacks, path, PATH, path, buffer);
    }

    private boolean matches(List<StringFilterGroup> groups, String input, FilterContentType type,
                            String path, Buffer buffer) {
        for (StringFilterGroup group : groups) {
            var result = group.check(input);
            if (result.isFiltered()
                    && filter.isFilteredLazy(path, "", "", buffer, group, type, result.getMatchedIndex())) {
                return true;
            }
        }

        return false;
    }
}
