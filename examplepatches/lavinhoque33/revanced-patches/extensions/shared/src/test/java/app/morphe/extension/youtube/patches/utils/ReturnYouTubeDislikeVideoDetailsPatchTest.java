/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.returnyoutubedislike.ReturnYouTubeDislike;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * The 'Video details' section of the video description shows the dislikes below the likes
 * (Morphe 20acb1b and the likes row of 2f4640a66).
 * <p>
 * The elements are synthetic wire format fixtures with the structure of
 * {@link ReturnYouTubeDislikeVideoDetailsPatch#addDislikesRow(byte[])}: a linear layout with a row for each
 * detail, and a list item with a title, an icon and a value element in each row. They are not captured buffers.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34,
        instrumentedPackages = "app.morphe.extension.youtube.patches.utils.ReturnYouTubeDislikeVideoDetailsPatchTest")
public class ReturnYouTubeDislikeVideoDetailsPatchTest {
    private static final String VIDEO_ID = "dQw4w9WgXcQ";
    private static final String OTHER_VIDEO_ID = "9bZkp7q19f0";
    private static final String EML_TEMPLATE = "list_item_like_count.eml|1a2b3c4d";
    private static final String E_TEMPLATE = "list_item_like_count.e|1a2b3c4d";

    private static final int LINEAR_LAYOUT_FIELD = 2128;
    private static final int ROW_FIELD = 3;
    private static final int LIST_ITEM_FIELD = 489973921;
    private static final int TITLE_FIELD = 1;
    private static final int ICON_FIELD = 4;
    private static final int VALUE_ELEMENT_FIELD = 31;
    private static final int VALUE_TEXT_FIELD = 33;
    private static final int ELEMENT_REFERENCE_FIELD = 183314536;
    private static final int[] ICON_TYPE_PATH = {4, 1, 6, 1002, 1};
    private static final int[] ICON_NAME_PATH = {4, 1, 3};
    private static final long LIKE_ICON = 275;
    private static final long DISLIKE_ICON = 274;
    private static final long REFERENCE_ID = 1000;

    private boolean rydEnabled;
    private boolean dislikePercentage;
    private Locale locale;
    private final List<String> seededVideoIds = new ArrayList<>();

    @Before
    @SuppressWarnings("deprecation")
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(application);
        Utils.setActivity(null);

        locale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        rydEnabled = Settings.RYD_ENABLED.get();
        dislikePercentage = Settings.RYD_DISLIKE_PERCENTAGE.get();
        Settings.RYD_ENABLED.save(true);
        Settings.RYD_DISLIKE_PERCENTAGE.save(false);
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
    }

    @After
    public void tearDown() throws Exception {
        for (String videoId : seededVideoIds) {
            fetchCache().remove(videoId);
        }
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        Settings.RYD_ENABLED.save(rydEnabled);
        Settings.RYD_DISLIKE_PERCENTAGE.save(dislikePercentage);
        Locale.setDefault(locale);
    }

    @Test
    public void addsTheDislikesRowRightAfterTheLikesRowWithoutChangingTheOtherRows() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);
        byte[] element = element(EML_TEMPLATE, token(VIDEO_ID), likeIconType());

        byte[] result = ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element);

        assertNotSame(element, result);
        List<ProtoNode> before = rows(element);
        List<ProtoNode> rows = rows(result);
        assertEquals(List.of("Views", "Likes", dislikesTitle(), "Uploaded"), titles(rows));
        assertNotEquals("Likes", dislikesTitle());
        assertArrayEquals(before.get(0).getPayload(), rows.get(0).getPayload());
        assertArrayEquals(before.get(1).getPayload(), rows.get(1).getPayload());
        assertArrayEquals(before.get(2).getPayload(), rows.get(3).getPayload());

        List<ProtoNode> item = ProtoNode.message(rows.get(2).children, LIST_ITEM_FIELD);
        assertEquals(DISLIKE_ICON,
                ProtoNode.field(ProtoNode.message(item, ICON_TYPE_PATH), 1).getVarint().longValue());
        assertEquals(List.of("987"), ProtoNode.texts(ProtoNode.message(item, VALUE_TEXT_FIELD)));
        // The like count element is replaced by the text, so the dislikes row has no like tokens.
        assertNull(ProtoNode.field(item, VALUE_ELEMENT_FIELD));
        assertFalse(ProtoNode.texts(rows.get(2).children).contains(token(VIDEO_ID)));
    }

    @Test
    public void givesTheDislikesRowItsOwnElementIds() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);
        byte[] element = element(EML_TEMPLATE, token(VIDEO_ID), likeIconType());

        List<ProtoNode> rows = rows(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));

        assertEquals(List.of(Long.toString(REFERENCE_ID)),
                ProtoNode.texts(ProtoNode.message(rows.get(1).children, ELEMENT_REFERENCE_FIELD)));
        final long dislikesRowId = REFERENCE_ID + ReturnYouTubeDislikeVideoDetailsPatch.DISLIKES_ROW_ID_OFFSET;
        assertEquals(List.of(Long.toString(dislikesRowId)),
                ProtoNode.texts(ProtoNode.message(rows.get(2).children, ELEMENT_REFERENCE_FIELD)));
    }

    @Test
    public void matchesBothTheEmlAndTheEmbeddedTemplateOfTheLikesRow() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);

        for (String template : List.of(EML_TEMPLATE, E_TEMPLATE)) {
            byte[] element = element(template, token(VIDEO_ID), likeIconType());
            byte[] result = ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element);
            assertNotSame(template, element, result);
            assertEquals(template, 4, rows(result).size());
        }
    }

    @Test
    public void groupsTheFullDislikeCount() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 1_234_567, true);

        List<ProtoNode> rows = rows(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(
                element(EML_TEMPLATE, token(VIDEO_ID), likeIconType())));

        assertEquals(List.of("1,234,567"), dislikesText(rows));
    }

    @Test
    public void showsThePercentageWhenDislikesAreShownAsPercentage() throws Exception {
        Settings.RYD_DISLIKE_PERCENTAGE.save(true);
        seedFetch(VIDEO_ID, 90, 10, true);

        List<ProtoNode> rows = rows(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(
                element(EML_TEMPLATE, token(VIDEO_ID), likeIconType())));

        assertEquals(List.of("10%"), dislikesText(rows));
    }

    @Test
    public void rewritesTheIconNameOfTheOlderLayout() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);
        byte[] oldIcon = nested(ICON_NAME_PATH, text(2, "yt_outline_thumb_up_black_24"));

        List<ProtoNode> rows = rows(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(
                element(EML_TEMPLATE, token(VIDEO_ID), oldIcon)));

        List<ProtoNode> item = ProtoNode.message(rows.get(2).children, LIST_ITEM_FIELD);
        assertEquals(List.of("yt_outline_thumb_down_black_24"),
                ProtoNode.texts(ProtoNode.message(item, ICON_NAME_PATH)));
        List<ProtoNode> likesItem = ProtoNode.message(rows.get(1).children, LIST_ITEM_FIELD);
        assertEquals(List.of("yt_outline_thumb_up_black_24"),
                ProtoNode.texts(ProtoNode.message(likesItem, ICON_NAME_PATH)));
    }

    @Test
    public void neverMakesUpACountWhenTheDislikesAreNotAvailable() throws Exception {
        byte[] element = element(EML_TEMPLATE, token(VIDEO_ID), likeIconType());

        // No fetch of the video, such as when the video was not played, and no fetch is made for it.
        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));
        assertFalse(fetchCache().containsKey(VIDEO_ID));

        // The fetch is still pending.
        seedFetch(VIDEO_ID, 0, 0, false);
        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));

        // The fetch failed.
        seedFailedFetch(VIDEO_ID);
        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));
    }

    @Test
    public void neverUsesTheDislikesOfAnotherVideo() throws Exception {
        seedFetch(OTHER_VIDEO_ID, 5_000, 987, true);
        byte[] element = element(EML_TEMPLATE, token(VIDEO_ID), likeIconType());

        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));
        assertFalse(fetchCache().containsKey(VIDEO_ID));
    }

    @Test
    public void leavesTheElementAloneWhenItIsNotTheLikesRowOfAVideo() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);
        byte[] likeIcon = likeIconType();

        // Another template, such as the view count.
        byte[] otherTemplate = element("list_item_view_count.eml|1a2b3c4d", token(VIDEO_ID), likeIcon);
        assertSame(otherTemplate, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(otherTemplate));

        // Video IDs have 11 characters, and the likes row has a token of the video.
        byte[] shortId = element(EML_TEMPLATE, token("short"), likeIcon);
        assertSame(shortId, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(shortId));
        byte[] noToken = element(EML_TEMPLATE, "not-a-like-token", likeIcon);
        assertSame(noToken, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(noToken));

        // A row with another icon is not copied, as the copy would show the wrong icon.
        byte[] otherIcon = element(EML_TEMPLATE, token(VIDEO_ID), nested(ICON_TYPE_PATH, varint(1, 1234)));
        assertSame(otherIcon, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(otherIcon));

        assertNull(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(null));
    }

    @Test
    public void leavesTheElementAloneWhenReturnYouTubeDislikeIsOffOrShortsAreOpen() throws Exception {
        seedFetch(VIDEO_ID, 5_000, 987, true);
        byte[] element = element(EML_TEMPLATE, token(VIDEO_ID), likeIconType());
        assertNotNull(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));

        // The setting is read for each element, so turning it off needs no restart.
        Settings.RYD_ENABLED.save(false);
        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));
        Settings.RYD_ENABLED.save(true);

        ShortsPlayerState.set(ShortsPlayerState.OPEN);
        assertSame(element, ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element));
        ShortsPlayerState.set(ShortsPlayerState.CLOSED);
        assertTrue(rows(ReturnYouTubeDislikeVideoDetailsPatch.addDislikesRow(element)).size() > 3);
    }

    // region Fixtures

    private static String dislikesTitle() {
        return StringRef.str("morphe_ryd_video_details_dislikes");
    }

    private static List<String> titles(List<ProtoNode> rows) {
        List<String> titles = new ArrayList<>();
        for (ProtoNode row : rows) {
            titles.add(ProtoNode.texts(ProtoNode.message(row.children, LIST_ITEM_FIELD, TITLE_FIELD)).get(0));
        }
        return titles;
    }

    private static List<String> dislikesText(List<ProtoNode> rows) {
        List<ProtoNode> item = ProtoNode.message(rows.get(2).children, LIST_ITEM_FIELD);
        return ProtoNode.texts(ProtoNode.message(item, VALUE_TEXT_FIELD));
    }

    private static List<ProtoNode> rows(byte[] element) {
        List<ProtoNode> root = ProtoNode.parse(element);
        assertNotNull(root);
        return ProtoNode.findMessages(root, LINEAR_LAYOUT_FIELD, ROW_FIELD);
    }

    /** A like or remove like token: a URL safe Base64 message with the video ID in field 2. */
    private static String token(String videoId) throws IOException {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(text(2, videoId));
    }

    private static byte[] likeIconType() throws IOException {
        return nested(ICON_TYPE_PATH, varint(1, LIKE_ICON));
    }

    /** The section with the views, likes and upload date rows. */
    private static byte[] element(String likeCountTemplate, String likeToken, byte[] likeIcon) throws IOException {
        byte[] valueElement = message(VALUE_ELEMENT_FIELD,
                text(1, likeCountTemplate), text(2, likeToken), text(3, likeToken));
        byte[] likesRow = message(ROW_FIELD,
                message(LIST_ITEM_FIELD, message(TITLE_FIELD, text(1, "Likes")), likeIcon, valueElement),
                message(ELEMENT_REFERENCE_FIELD, text(6, Long.toString(REFERENCE_ID))));
        return message(LINEAR_LAYOUT_FIELD, row("Views"), likesRow, row("Uploaded"));
    }

    private static byte[] row(String title) throws IOException {
        return message(ROW_FIELD, message(LIST_ITEM_FIELD, message(TITLE_FIELD, text(1, title)),
                message(VALUE_TEXT_FIELD, text(1, "value of " + title))));
    }

    private static byte[] text(int field, String value) throws IOException {
        return ProtoNode.encodeString(field, value);
    }

    private static byte[] varint(int field, long value) throws IOException {
        return ProtoNode.encode(output -> output.writeUInt64(field, value));
    }

    private static byte[] message(int field, byte[]... parts) throws IOException {
        return ProtoNode.encodeMessage(field, ProtoNode.concat(parts));
    }

    /** Wraps the leaf in a message for each field number of the path. */
    private static byte[] nested(int[] path, byte[] leaf) throws IOException {
        byte[] result = leaf;
        for (int i = path.length - 1; i >= 0; i--) {
            result = message(path[i], result);
        }
        return result;
    }

    // endregion

    // region Return YouTube Dislike cache

    private void seedFetch(String videoId, long likes, long dislikes, boolean complete)
            throws Exception {
        RYDVoteData votes = new RYDVoteData(new JSONObject()
                .put("id", videoId).put("viewCount", 100).put("likes", likes).put("dislikes", dislikes));
        seed(videoId, () -> votes, complete);
    }

    private void seedFailedFetch(String videoId) throws Exception {
        seed(videoId, () -> null, true);
    }

    private void seed(String videoId, Supplier<RYDVoteData> votes, boolean complete) throws Exception {
        List<Runnable> tasks = new ArrayList<>();
        Constructor<ReturnYouTubeDislike> constructor = ReturnYouTubeDislike.class
                .getDeclaredConstructor(String.class, Supplier.class, Executor.class);
        constructor.setAccessible(true);
        ReturnYouTubeDislike fetch = constructor.newInstance(videoId, votes, (Executor) tasks::add);
        fetchCache().put(videoId, fetch);
        seededVideoIds.add(videoId);
        if (complete) {
            tasks.forEach(Runnable::run);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ReturnYouTubeDislike> fetchCache() throws Exception {
        Field field = ReturnYouTubeDislike.class.getDeclaredField("fetchCache");
        field.setAccessible(true);
        return (Map<String, ReturnYouTubeDislike>) field.get(null);
    }

    // endregion
}
