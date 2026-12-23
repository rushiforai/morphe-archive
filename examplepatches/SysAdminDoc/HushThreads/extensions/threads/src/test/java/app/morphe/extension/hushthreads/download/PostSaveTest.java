/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.download;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.os.Looper;
import android.provider.MediaStore;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.io.ByteArrayOutputStream;
import java.net.InetAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.hushthreads.comments.RepliesForTests;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.L10nTablesForTests;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/**
 * The Save row of a Threads post's menu, fed posts through the reader seam: when it shows, what it
 * says, and that a tap saves every page of the post, in order, with nothing mixed between two posts
 * saved at once. The files come from a local server and land in a fake gallery.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {CarouselSaveTest.LocalCandidates.class})
public class PostSaveTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private Context context;
    private LocalServer server;
    private MediaSaveTest.Gallery gallery;
    private final CountDownLatch release = new CountDownLatch(1);
    /** What the gallery received, by the row's id. */
    private final Map<Long, ByteArrayOutputStream> files = new HashMap<>();
    /** What the gallery's Files table received, the text files saved with videos, by the row's id. */
    private final Map<Long, ByteArrayOutputStream> texts = new HashMap<>();
    private final List<String> paths = new ArrayList<>();

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        context.getApplicationInfo().targetSdkVersion = 37;
        server = new LocalServer();
        CarouselSaveTest.LocalCandidates.origin = server.origin();
        MediaSave.policyForTests = new MediaUrlPolicy(host -> new InetAddress[]{InetAddress.getByName("10.9.8.7")}) {
            @Override Refusal refusal(URL url) {
                return url.toString().startsWith(server.origin() + "/") ? null : super.refusal(url);
            }
        };
        gallery = Robolectric.setupContentProvider(MediaSaveTest.Gallery.class, MediaStore.AUTHORITY);
        for (long id = 1; id <= 12; id++) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            files.put(id, bytes);
            Shadows.shadowOf(context.getContentResolver()).registerOutputStream(gallery.videoUri(id), bytes);
            Shadows.shadowOf(context.getContentResolver()).registerOutputStream(
                    ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id), bytes);
            ByteArrayOutputStream text = new ByteArrayOutputStream();
            texts.put(id, text);
            Shadows.shadowOf(context.getContentResolver()).registerOutputStream(
                    ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"), id), text);
        }
        SaveLeftovers.forgetSweepForTests();
        PostSave.reader = FAKE;
        LogBufferManager.clearLogBuffer();
    }

    @After public void tearDown() throws Exception {
        release.countDown();
        for (SaveControl.Running save : SaveControl.running()) SaveControl.cancel(save.id);
        SavesForTests.endAll();
        waitForSaves();
        server.close();
        PostSave.reader = PostSave.BRIDGES;
        MediaSave.policyForTests = null;
        MediaSave.detailsForTests = null;
        Settings.SAVE_MEDIA.resetToDefault();
        Settings.SAVE_POST_AUTHOR.resetToDefault();
        Settings.SAVE_POST_TEXT.resetToDefault();
        Settings.SAVE_POST_LIKES.resetToDefault();
        Settings.SAVE_POST_REPLIES.resetToDefault();
        SaveSettings.REPLY_LIMIT.resetToDefault();
        RepliesForTests.forget();
        PauseForTests.resume();
        Utils.awaitBackgroundTasksForTests();
        SaveLeftovers.forgetSweepForTests();
        LogBufferManager.clearLogBuffer();
    }

    @Test public void theRowIsOfferedOnlyWithTheSwitchOnAndSomethingToSave() {
        Post photo = photo("3001_7", "/photo.jpg");
        assertTrue(PostSave.canSave(photo));
        assertTrue("a video", PostSave.canSave(video("3002_7", "/video.mp4")));
        assertTrue("a video Threads streams only as DASH", PostSave.canSave(dashOnly("3003_7")));
        assertTrue("a carousel with one page to save", PostSave.canSave(carousel("3004_7", text("3005_7"), photo)));

        assertFalse("nothing at all", PostSave.canSave(null));
        assertFalse("a text post", PostSave.canSave(text("3006_7")));
        assertFalse("a carousel of nothing readable", PostSave.canSave(carousel("3007_7", text("3008_7"), null)));

        Settings.SAVE_MEDIA.save(false);
        assertFalse("the switch is off", PostSave.canSave(photo));
        Settings.SAVE_MEDIA.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertFalse("HushThreads is paused", PostSave.canSave(photo));
        PauseForTests.resume();
        assertTrue(PostSave.canSave(photo));

        PostSave.reader = THROWING;
        assertFalse("a reader that throws", PostSave.canSave(photo));
        PostSave.reader = PostSave.BRIDGES;
        assertFalse("the bridges as built read nothing", PostSave.canSave(new Object()));
        assertEquals("nothing was fetched to decide", 0, fetched());
    }

    @Test public void theLabelSaysWhatTheRowSaves() {
        assertEquals("Save photo", PostSave.label(photo("3101_7", "/a.jpg")));
        assertEquals("Save video", PostSave.label(video("3102_7", "/b.mp4")));
        assertEquals("Save video", PostSave.label(dashOnly("3103_7")));
        assertEquals("Save all", PostSave.label(carousel("3104_7", photo("3105_7", "/c.jpg"), video("3106_7", "/d.mp4"))));
        assertEquals("a carousel of one page is that page", "Save video",
                PostSave.label(carousel("3107_7", video("3108_7", "/e.mp4"))));
        assertEquals("Save photo", PostSave.label(null));
        PostSave.reader = THROWING;
        assertEquals("Save photo", PostSave.label(photo("3109_7", "/f.jpg")));
        assertEquals(0, fetched());
    }

    @Test public void aPostWithNoMediaOfItsOwnOffersThePostItShows() {
        assertTrue("a linked Instagram video", PostSave.canSave(text("3201_7").linking(video("3202_7", "/linked.mp4"))));
        assertTrue("an attached post's video", PostSave.canSave(text("3203_7").sharing(video("3204_7", "/attached.mp4"), null, null)));
        assertTrue("a reposted post's video", PostSave.canSave(text("3205_7").sharing(null, video("3206_7", "/reposted.mp4"), null)));
        assertTrue("a quoted post's video", PostSave.canSave(text("3207_7").sharing(null, null, video("3208_7", "/quoted.mp4"))));
        assertTrue("a linked video that's streamed only as DASH", PostSave.canSave(text("3209_7").linking(dashOnly("3210_7"))));
        assertTrue("a repost of a quote of a linked video", PostSave.canSave(text("3211_7").sharing(null,
                text("3212_7").sharing(null, null, text("3213_7").linking(video("3214_7", "/deep.mp4"))), null)));

        assertFalse("a post that links nothing", PostSave.canSave(text("3215_7").linking(null)));
        assertFalse("a post that shares only text", PostSave.canSave(text("3216_7").sharing(text("3217_7"), text("3218_7"), text("3219_7"))));
        Post loop = text("3220_7");
        loop.linking(loop);
        assertFalse("a post that somehow links itself ends", PostSave.canSave(loop));

        assertEquals("Save video", PostSave.label(text("3221_7").linking(video("3222_7", "/label.mp4"))));
        assertEquals("Save all", PostSave.label(text("3223_7").sharing(null, null,
                carousel("3224_7", photo("3225_7", "/g.jpg"), video("3226_7", "/h.mp4")))));
        assertEquals("nothing was fetched to decide", 0, fetched());
    }

    @Test public void aPostsOwnMediaComesBeforeAnythingItShows() {
        Post post = photo("3301_7", "/own.jpg").sharing(null, null, video("3302_7", "/quoted.mp4"));
        assertEquals("Save photo", PostSave.label(post));
        assertEquals("the post's own photo", "3301_7", ((Post) PostSave.saved(FAKE, post)).id);
        Post first = text("3303_7").linking(video("3304_7", "/first.mp4")).sharing(video("3305_7", "/second.mp4"), null, null);
        assertEquals("the linked post comes first", "3304_7", ((Post) PostSave.saved(FAKE, first)).id);
        Post attached = text("3306_7").sharing(video("3307_7", "/a.mp4"), video("3308_7", "/b.mp4"), video("3309_7", "/c.mp4"));
        assertEquals("the attached post comes before a repost and a quote", "3307_7", ((Post) PostSave.saved(FAKE, attached)).id);
        Post reposted = text("3310_7").sharing(text("3311_7"), video("3312_7", "/d.mp4"), video("3313_7", "/e.mp4"));
        assertEquals("a post with nothing to save is passed over", "3312_7", ((Post) PostSave.saved(FAKE, reposted)).id);
        Post nothing = text("3314_7");
        assertEquals("nothing to find answers the post itself", "3314_7", ((Post) PostSave.saved(FAKE, nothing)).id);
    }

    @Test public void aTapSavesTheVideoOfThePostItShowsUnderThatPostsDetails() throws Exception {
        Post linked = video("3401_9", "/linked-save.mp4");
        linked.owner = "instagram_poster";
        Post post = text("3402_7").linking(linked);
        post.owner = "threads_poster";
        List<String> saved = Collections.synchronizedList(new ArrayList<>());
        MediaSave.detailsForTests = details -> saved.add(details.videoId + " " + details.owner);

        PostSave.save(context, post);
        waitForSaves();

        assertEquals(Collections.singletonList("3401 instagram_poster"), saved);
        assertEquals(1, server.hits("/linked-save.mp4"));
        assertEquals(1, gallery.rows.size());
        assertTrue(name(gallery.rows.get(1L)), name(gallery.rows.get(1L)).matches("TH_VID_\\d{8}_\\d{6}\\.mp4"));
        assertArrayEquals(body(true, "/linked-save.mp4"), files.get(1L).toByteArray());
    }

    @Test public void aTapOnAPostThatSharesACarouselSavesEveryPage() throws Exception {
        Post shared = carousel("3501_9", photo("3502_9", "/shared-a.jpg"), video("3503_9", "/shared-b.mp4"));
        Post post = text("3504_7").sharing(shared, null, null);

        PostSave.save(context, post);
        waitForSaves();

        assertEquals(1, server.hits("/shared-a.jpg"));
        assertEquals(1, server.hits("/shared-b.mp4"));
        assertEquals(2, gallery.rows.size());
        assertTrue(name(gallery.rows.get(1L)), name(gallery.rows.get(1L)).endsWith("_3501_01.jpg"));
        assertEquals("Saved 2. Failed 0. Skipped 0.", ShadowToast.getTextOfLatestToast());
    }

    @Test @Config(qualifiers = "de")
    public void theLabelIsInThePhonesLanguage() {
        Map<String, String> german = L10nTablesForTests.of("de");
        assertEquals(german.get("Save all"), PostSave.label(carousel("3201_7", photo("3202_7", "/a.jpg"), photo("3203_7", "/b.jpg"))));
        assertEquals(german.get("Save video"), PostSave.label(video("3204_7", "/c.mp4")));
        assertEquals(german.get("Save photo"), PostSave.label(photo("3205_7", "/d.jpg")));
    }

    @Test public void aCarouselOfAPhotoAndAVideoSavesBothInPageOrder() throws Exception {
        Post post = carousel("3301_77", photo("3302_77", "/first.jpg"), video("3303_77", "/second.mp4"));
        List<String> order = Collections.synchronizedList(new ArrayList<>());
        MediaSave.detailsForTests = details -> order.add(details.videoId);
        Activity activity = Robolectric.buildActivity(Activity.class).get();

        PostSave.save(activity, post);
        waitForSaves();

        assertEquals(Arrays.asList("3302", "3303"), order);
        assertEquals(1, server.hits("/first.jpg"));
        assertEquals(1, server.hits("/second.mp4"));
        assertEquals(2, gallery.rows.size());
        ContentValues first = gallery.rows.get(1L), second = gallery.rows.get(2L);
        assertEquals("image/jpeg", first.getAsString(MediaStore.MediaColumns.MIME_TYPE));
        assertEquals("video/mp4", second.getAsString(MediaStore.MediaColumns.MIME_TYPE));
        assertTrue(name(first), name(first).matches("TH_IMG_\\d{8}_\\d{6}_3301_01\\.jpg"));
        assertTrue(name(second), name(second).startsWith("TH_VID_") && name(second).endsWith("_3301_02.mp4"));
        assertArrayEquals(body(false, "/first.jpg"), files.get(1L).toByteArray());
        assertArrayEquals(body(true, "/second.mp4"), files.get(2L).toByteArray());
        for (ContentValues row : gallery.rows.values()) {
            assertEquals(Integer.valueOf(0), row.getAsInteger(MediaStore.MediaColumns.IS_PENDING));
        }
        assertEquals("Saved 2. Failed 0. Skipped 0.", ShadowToast.getTextOfLatestToast());
        assertTrue(SaveControl.running().isEmpty());
    }

    @Test public void twoPostsSavedAtOnceKeepTheirFilesApart() throws Exception {
        Post one = carousel("3401_77", photo("3402_77", "/one-a.jpg"), photo("3403_77", "/one-b.jpg"));
        Post two = carousel("3501_88", photo("3502_88", "/two-a.jpg"), photo("3503_88", "/two-b.jpg"));
        // Each post's first page waits until the other post's save has started, so the two run
        // side by side rather than one after the other.
        CountDownLatch both = new CountDownLatch(2);
        List<String> order = Collections.synchronizedList(new ArrayList<>());
        MediaSave.detailsForTests = details -> {
            order.add(details.videoId);
            if (details.videoId.equals("3402") || details.videoId.equals("3502")) {
                both.countDown();
                await(both);
            }
        };

        int toasts = ShadowToast.shownToastCount();
        PostSave.save(context, one);
        PostSave.save(context, two);
        assertTrue("the two saves never ran side by side", both.await(10, TimeUnit.SECONDS));
        assertEquals(2, SaveControl.running().size());
        waitForSaves();

        assertTrue(order.toString(), order.indexOf("3402") < order.indexOf("3403"));
        assertTrue(order.toString(), order.indexOf("3502") < order.indexOf("3503"));
        Map<String, String> pageOfSuffix = new HashMap<>();
        pageOfSuffix.put("_3401_01.jpg", "/one-a.jpg");
        pageOfSuffix.put("_3401_02.jpg", "/one-b.jpg");
        pageOfSuffix.put("_3501_01.jpg", "/two-a.jpg");
        pageOfSuffix.put("_3501_02.jpg", "/two-b.jpg");
        assertEquals(4, gallery.rows.size());
        HashSet<String> names = new HashSet<>();
        HashSet<String> saved = new HashSet<>();
        for (Map.Entry<Long, ContentValues> row : gallery.rows.entrySet()) {
            String name = name(row.getValue());
            assertTrue("two files got one name: " + name, names.add(name));
            String path = null;
            for (Map.Entry<String, String> suffix : pageOfSuffix.entrySet()) {
                if (name.endsWith(suffix.getKey())) path = suffix.getValue();
            }
            assertNotNull("a name that says no post and page: " + name, path);
            assertTrue(path + " was saved twice", saved.add(path));
            // The bytes under each name are the page the name says, never the other post's.
            assertArrayEquals(name, body(false, path), files.get(row.getKey()).toByteArray());
            assertEquals(Integer.valueOf(0), row.getValue().getAsInteger(MediaStore.MediaColumns.IS_PENDING));
        }
        for (String path : pageOfSuffix.values()) assertEquals(path, 1, server.hits(path));
        assertEquals("each save says it started and how it ended", 4, ShadowToast.shownToastCount() - toasts);
        assertEquals("Saved 2. Failed 0. Skipped 0.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aPostOfOnePhotoSavesOneFileUnderThePlainName() throws Exception {
        PostSave.save(context, photo("3601_77", "/single.jpg"));
        waitForSaves();
        assertEquals(1, server.hits("/single.jpg"));
        assertEquals(1, gallery.rows.size());
        assertTrue(name(gallery.rows.get(1L)), name(gallery.rows.get(1L)).matches("TH_IMG_\\d{8}_\\d{6}\\.jpg"));
        assertArrayEquals(body(false, "/single.jpg"), files.get(1L).toByteArray());
        assertTrue(ShadowToast.getTextOfLatestToast(), ShadowToast.getTextOfLatestToast().startsWith("Saved to "));
    }

    @Test public void aTapSavesNothingWithTheSwitchOffOrPausedAndSaysSoWhenTheReadFails() throws Exception {
        Post post = carousel("3701_77", photo("3702_77", "/a.jpg"), photo("3703_77", "/b.jpg"));
        int toasts = ShadowToast.shownToastCount();
        Settings.SAVE_MEDIA.save(false);
        PostSave.save(context, post);
        Settings.SAVE_MEDIA.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        PostSave.save(context, post);
        PauseForTests.resume();
        PostSave.save(context, null);
        waitForSaves();
        assertEquals(toasts, ShadowToast.shownToastCount());

        PostSave.reader = THROWING;
        PostSave.save(context, post);
        waitForSaves();
        assertEquals("Download failed. Try again in a moment.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, fetched());
        assertTrue(gallery.rows.isEmpty());
    }

    @Test public void aPageThatReadsAsNothingFailsOnceInItsPlace() throws Exception {
        Post post = carousel("3801_77", photo("3802_77", "/a.jpg"), text("3803_77"), null, photo("3804_77", "/b.jpg"));
        PostSave.save(context, post);
        waitForSaves();
        assertEquals("Saved 2. Failed 1. Skipped 1.", ShadowToast.getTextOfLatestToast());
        List<String> names = new ArrayList<>();
        for (ContentValues row : gallery.rows.values()) names.add(name(row));
        Collections.sort(names);
        assertEquals(names.toString(), 2, names.size());
        assertTrue(names.toString(), names.get(0).endsWith("_3801_01.jpg"));
        assertTrue("the last page keeps its place: " + names, names.get(1).endsWith("_3801_04.jpg"));
    }

    /**
     * Android 9 without the storage permission: a tap says once what to turn on, and not "Download
     * failed" after it. Nothing is fetched and the switch stays as it was. Turned on, the next tap saves.
     */
    @Test @Config(sdk = 28)
    public void onAndroid9WithoutTheStoragePermissionATapSaysWhatToTurnOnOnce() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        Post post = video("4001_77", "/v.mp4");
        int toasts = ShadowToast.shownToastCount();

        PostSave.save(context, post);
        waitForSaves();

        assertEquals("one tap, one message", toasts + 1, ShadowToast.shownToastCount());
        assertEquals("Not saved: Threads needs the Storage permission to save on Android 9. Turn it on in Threads' "
                + "app info under Permissions, then save again.", ShadowToast.getTextOfLatestToast());
        assertEquals(0, fetched());
        assertTrue(PostSave.canSave(post));

        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        PostSave.save(context, post);
        waitForSaves();
        assertEquals(1, server.hits("/v.mp4"));
        java.io.File folder = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_MOVIES), "Threads");
        String[] saved = folder.list();
        assertEquals(1, saved == null ? 0 : saved.length);
        assertTrue(ShadowToast.getTextOfLatestToast(), ShadowToast.getTextOfLatestToast().startsWith("Saved to "));
    }

    /**
     * A saved video's text file holds what its switches ask for and nothing else: the poster, the
     * post's text, and its caption when it says something the text doesn't. With both off there's
     * no file. Each save writes its own, in Documents under the save folder's name, named like the
     * video it went with.
     */
    @Test public void aSavedVideosTextFileHoldsWhatTheSwitchesAskFor() throws Exception {
        Post post = video("4101_77", "/told.mp4");
        post.owner = "poster";
        post.text = "Look at this";
        post.caption = "Look at this";

        assertNull("both switches start off, and off writes no file", saveAndReadText(post));
        Settings.SAVE_POST_AUTHOR.save(true);
        assertEquals("Author\n@poster\n", saveAndReadText(post));
        Settings.SAVE_POST_AUTHOR.save(false);
        Settings.SAVE_POST_TEXT.save(true);
        assertEquals("Post\nLook at this\n", saveAndReadText(post));
        post.caption = "A caption of its own";
        Settings.SAVE_POST_AUTHOR.save(true);
        assertEquals("Author\n@poster\n\nPost\nLook at this\n\nA caption of its own\n", saveAndReadText(post));
        post.owner = null;
        post.text = null;
        post.caption = null;
        assertNull("a post with nothing to write gets no file", saveAndReadText(post));
        assertEquals("a save leaves nothing on the list of pending rows", Collections.emptySet(), pendingRows());
    }

    /**
     * Replies get their dates only with Save dates and counts on, so a text file without it is
     * the one an earlier version wrote. With it on, a dated reply keeps its own timestamp whatever
     * the post's other switches say.
     */
    @Test public void repliesAreDatedOnlyWithTheirSwitchAndKeepTheirOwnTimestamp() {
        Post post = text("4103_77");
        post.text = "Reply below\n\nReplies\n- [posted: 99] caption\n| text";
        post.likes = 31;
        Settings.SAVE_POST_REPLIES.save(true);
        RepliesForTests.keep("4103", 1_702_000_123L, "alice", "one\r\ntwo");
        assertEquals("Replies\n- @alice: one\n  two\n", PostSave.textFile(PostSave.reader, post, post, post));

        Settings.SAVE_POST_LIKES.save(true);
        Settings.SAVE_POST_TEXT.save(true);
        RepliesForTests.forget();
        RepliesForTests.keep("4103", 1_702_000_123L, "alice", "one\r\n- two");
        assertEquals("Saved reply dates\n\nSaved likes\nPost: 31\n\nPost\nReply below\n\n| Replies\n"
                        + "- [posted: 99] caption\n| | text\n\nReplies\n- [posted: 1702000123] [likes: ?] @alice: one\n  | - two\n",
                PostSave.textFile(PostSave.reader, post, post, post));

        // The replies kept while it was on still have their dates. Off, the file is the plain one.
        Settings.SAVE_POST_LIKES.save(false);
        assertEquals("Post\nReply below\n\nReplies\n- [posted: 99] caption\n| text\n\nReplies\n- @alice: one\n  - two\n",
                PostSave.textFile(PostSave.reader, post, post, post));
        Settings.SAVE_POST_LIKES.save(true);

        Settings.SAVE_POST_REPLIES.save(false);
        assertEquals("Saved likes\nPost: 31\n\nPost\nReply below\n\n| Replies\n- [posted: 99] caption\n| | text\n",
                PostSave.textFile(PostSave.reader, post, post, post));
    }

    /** With no replies saved, the post's own Replies line can't pass for the heading they'd go under. */
    @Test public void aPlainFileSaysItsPostIsQuotedWhenTheTextHasARepliesLineOfItsOwn() {
        Post post = text("4104_77");
        post.text = "My day\r\n\r\nReplies\r\n- @bob: hi\n| Replies\n| milk";
        Settings.SAVE_POST_TEXT.save(true);
        assertEquals("Quoted text\n\nPost\nMy day\n\n| Replies\n- @bob: hi\n| | Replies\n| | milk\n",
                PostSave.textFile(PostSave.reader, post, post, post));
        post.text = "Two\r\nlines\n| milk";
        assertEquals("as it was typed", "Post\nTwo\r\nlines\n| milk\n", PostSave.textFile(PostSave.reader, post, post, post));
    }

    @Test public void onlyEnabledKnownLikesAreSavedAndZeroIsNotMissing() throws Exception {
        Post post = video("4102_77", "/count.mp4");
        post.likes = 42;
        post.reposts = 154;
        assertNull(saveAndReadText(post));
        post.reposts = -1;
        Settings.SAVE_POST_LIKES.save(true);
        assertEquals("Saved likes\nPost: 42\n", saveAndReadText(post));
        post.forwards = 2;
        assertEquals("Saved forwards\nPost: 2\n\nSaved likes\nPost: 42\n", saveAndReadText(post));
        post.reposts = 0;
        assertEquals("Saved reposts\nPost: 0\n\nSaved forwards\nPost: 2\n\nSaved likes\nPost: 42\n", saveAndReadText(post));
        post.reposts = -1;
        post.forwards = -1;
        post.likes = 0;
        assertEquals("Saved likes\nPost: 0\n", saveAndReadText(post));
        post.likes = -1;
        assertNull(saveAndReadText(post));
        post.likes = 3;
        Settings.SAVE_POST_TEXT.save(true);
        post.text = "hi\r\n\r\nReplies\r- [likes: 91] @fake: invented\n| Replies";
        assertEquals("Saved likes\nPost: 3\n\nPost\nhi\n\n| Replies\n- [likes: 91] @fake: invented\n| | Replies\n",
                saveAndReadText(post));
    }

    /**
     * With Save replies with a video on, the file lists the replies Threads already loaded for the
     * post, after the post's own parts and as many as the row allows. Nothing loaded is no Replies
     * part, and the words never reach the diagnostic report.
     */
    @Test public void aSavedVideosTextFileListsTheRepliesThreadsLoaded() throws Exception {
        Post post = video("4201_77", "/answered.mp4");
        post.text = "What do you think";
        Settings.SAVE_POST_REPLIES.save(true);
        assertNull("nothing loaded is nothing to write", saveAndReadText(post));

        RepliesForTests.keep("4201", "alice", "Nice", "bob", "Agreed");
        assertEquals("Replies\n- @alice: Nice\n- @bob: Agreed\n", saveAndReadText(post));
        Settings.SAVE_POST_TEXT.save(true);
        SaveSettings.REPLY_LIMIT.save(1);
        assertEquals("Post\nWhat do you think\n\nReplies\n- @alice: Nice\n", saveAndReadText(post));
        String report = LogBufferManager.buildExportText();
        assertFalse(report, report.contains("Nice") || report.contains("alice") || report.contains("What do you think"));

        Settings.SAVE_POST_REPLIES.save(false);
        assertEquals("Post\nWhat do you think\n", saveAndReadText(post));
        assertEquals(Collections.emptySet(), pendingRows());
    }

    /**
     * Threads keeps replies under the post that was opened. A video that post links from Instagram,
     * or shares from another post, takes the opened post's replies, while the poster stays the
     * video's own.
     */
    @Test public void aLinkedVideosTextFileListsTheOpenedPostsReplies() throws Exception {
        Post linked = video("4301_9", "/linked-answered.mp4");
        linked.owner = "instagram_poster";
        Post post = text("4302_77").linking(linked);
        post.owner = "threads_poster";
        Settings.SAVE_POST_AUTHOR.save(true);
        Settings.SAVE_POST_REPLIES.save(true);
        RepliesForTests.keep("4302", "alice", "Nice", "bob", "Agreed");

        assertEquals("Author\n@instagram_poster\n\nReplies\n- @alice: Nice\n- @bob: Agreed\n", saveAndReadText(post));
        Post reposted = video("4304_9", "/reposted-answered.mp4");
        reposted.owner = "reposted_poster";
        Post shared = text("4303_77").sharing(null, reposted, null);
        RepliesForTests.keep("4303", "carol", "Same here");
        assertEquals("Author\n@reposted_poster\n\nReplies\n- @carol: Same here\n", saveAndReadText(shared));
    }

    /** A page of a carousel that's a video gets the post's text file; a photo never does. */
    @Test public void onlyTheVideosOfACarouselGetTheTextFile() throws Exception {
        Settings.SAVE_POST_AUTHOR.save(true);
        Settings.SAVE_POST_TEXT.save(true);
        Post post = carousel("4151_77", photo("4152_77", "/page-a.jpg"), video("4153_77", "/page-b.mp4"));
        post.text = "Two pages";

        PostSave.save(context, post);
        waitForSaves();

        List<ContentValues> textRows = new ArrayList<>();
        ContentValues video = null;
        for (ContentValues row : gallery.rows.values()) {
            String type = row.getAsString(MediaStore.MediaColumns.MIME_TYPE);
            if ("text/plain".equals(type)) textRows.add(row);
            else if ("video/mp4".equals(type)) video = row;
        }
        assertNotNull(video);
        assertEquals(gallery.rows.toString(), 1, textRows.size());
        assertEquals(name(video).substring(0, name(video).lastIndexOf('.')) + ".txt", name(textRows.get(0)));
        assertEquals("Saved 2. Failed 0. Skipped 0.", ShadowToast.getTextOfLatestToast());
    }

    /** A photo, a save that fails and a save that's cancelled write no text file, whatever the switches say. */
    @Test public void aPhotoOrASaveThatDoesntFinishWritesNoTextFile() throws Exception {
        Settings.SAVE_POST_AUTHOR.save(true);
        Settings.SAVE_POST_TEXT.save(true);
        Post photo = photo("4201_77", "/still.jpg");
        photo.owner = "poster";
        photo.text = "words";
        PostSave.save(context, photo);
        waitForSaves();
        assertEquals("the photo alone", 1, gallery.rows.size());

        Post missing = new Post("4202_77");
        missing.owner = "poster";
        missing.text = "words";
        missing.videos = Collections.singletonList(new MediaSave.Rendition(server.origin() + "/gone.mp4", 720, 1280, 0));
        PostSave.save(context, missing);
        waitForSaves();
        assertEquals("a failed save leaves nothing", 1, gallery.rows.size());

        Post held = new Post("4203_77");
        held.owner = "poster";
        held.text = "words";
        held.videos = Collections.singletonList(new MediaSave.Rendition(server.origin() + "/held.mp4", 720, 1280, 0));
        server.serveHeld("/held.mp4", "video/mp4", body(true, "/held.mp4"), 256 * 1024, 64 * 1024, release);
        PostSave.save(context, held);
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        SaveControl.Running running = null;
        while (running == null || running.done < 64 * 1024) {
            assertTrue("the held save never got going", System.nanoTime() < deadline);
            Thread.sleep(10);
            running = SaveControl.running().isEmpty() ? null : SaveControl.running().get(0);
        }
        assertTrue(SaveControl.cancel(running.id));
        waitForSaves();
        assertEquals("a cancelled save leaves nothing", 1, gallery.rows.size());
        for (ContentValues row : gallery.rows.values()) {
            assertFalse("text/plain".equals(row.getAsString(MediaStore.MediaColumns.MIME_TYPE)));
        }
        assertEquals(Collections.emptySet(), pendingRows());
    }

    /**
     * A text file the gallery turns down costs the video nothing: it stays saved and published,
     * the toast says where it went, and nothing is left on the list of pending rows. The report
     * says the kind of failure and none of the post's words.
     */
    @Test public void aTextFileTheGalleryTurnsDownLeavesTheVideoSaved() throws Exception {
        Settings.SAVE_POST_AUTHOR.save(true);
        Settings.SAVE_POST_TEXT.save(true);
        gallery.refuseFiles = true;
        Post post = video("4301_77", "/kept.mp4");
        post.owner = "poster";
        post.text = "still here";

        PostSave.save(context, post);
        waitForSaves();

        assertEquals(1, gallery.rows.size());
        ContentValues video = gallery.rows.get(1L);
        assertEquals("video/mp4", video.getAsString(MediaStore.MediaColumns.MIME_TYPE));
        assertEquals(Integer.valueOf(0), video.getAsInteger(MediaStore.MediaColumns.IS_PENDING));
        assertArrayEquals(body(true, "/kept.mp4"), files.get(1L).toByteArray());
        assertTrue(ShadowToast.getTextOfLatestToast(), ShadowToast.getTextOfLatestToast().startsWith("Saved to "));
        assertEquals(Collections.emptySet(), pendingRows());
        String report = LogBufferManager.buildExportText();
        assertTrue(report, report.contains("its text file isn't (IOException)"));
        assertFalse(report, report.contains("still here") || report.contains("poster"));
    }

    /**
     * Android 9 writes the text file the way it writes the video: a hidden file on the list of
     * pending rows, renamed when it's done, in Documents under the save folder's name. A second save
     * of the same post keeps the first one's file.
     */
    @Test @Config(sdk = 28)
    public void onAndroid9TheTextFileGoesToDocumentsAndKeepsEarlierOnes() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        Settings.SAVE_POST_AUTHOR.save(true);
        Settings.SAVE_POST_TEXT.save(true);
        Post post = video("4401_77", "/old.mp4");
        post.owner = "poster";
        post.text = "On an old phone";
        java.io.File movies = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_MOVIES), "Threads");
        java.io.File documents = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOCUMENTS), "Threads");

        PostSave.save(context, post);
        waitForSaves();

        String[] videos = movies.list();
        String[] saved = documents.list();
        assertEquals(1, videos == null ? 0 : videos.length);
        assertEquals("one text file and no hidden one left", 1, saved == null ? 0 : saved.length);
        assertEquals(videos[0].substring(0, videos[0].lastIndexOf('.')) + ".txt", saved[0]);
        assertEquals("Author\n@poster\n\nPost\nOn an old phone\n", new String(java.nio.file.Files.readAllBytes(
                new java.io.File(documents, saved[0]).toPath()), java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(Collections.emptySet(), pendingRows());

        post.text = "Saved again";
        PostSave.save(context, post);
        waitForSaves();
        String[] again = documents.list();
        assertEquals(2, movies.list().length);
        assertEquals("the second save took the first one's text file", 2, again == null ? 0 : again.length);
        Set<String> said = new HashSet<>();
        for (String name : again) {
            said.add(new String(java.nio.file.Files.readAllBytes(new java.io.File(documents, name).toPath()),
                    java.nio.charset.StandardCharsets.UTF_8));
        }
        assertEquals(new HashSet<>(Arrays.asList("Author\n@poster\n\nPost\nOn an old phone\n",
                "Author\n@poster\n\nPost\nSaved again\n")), said);
        assertEquals(Collections.emptySet(), pendingRows());
    }

    @Test public void aCarouselOverTheLimitIsTurnedDownBeforeAnythingMoves() throws Exception {
        Post[] pages = new Post[MediaSave.MAX_BATCH_PAGES + 1];
        for (int i = 0; i < pages.length; i++) pages[i] = photo(String.valueOf(3900 + i), "/page" + i + ".jpg");
        PostSave.save(context, carousel("3999_77", pages));
        waitForSaves();
        assertEquals("Not saved: a carousel can have at most 32 pages", ShadowToast.getTextOfLatestToast());
        assertEquals(0, fetched());
        assertTrue(gallery.rows.isEmpty());
    }

    private void waitForSaves() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (MediaSave.savesInFlight() != 0) {
            assertTrue("the save never ended", System.nanoTime() < deadline);
            Thread.sleep(10);
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    /**
     * Saves [post] as a tap does and answers what the one text file the save wrote says, or null
     * when it wrote none. The video's row and the text file's row are the save's only new rows,
     * the text file in the Files table, in Documents under the save folder's name, published, and
     * named like the video.
     */
    private String saveAndReadText(Post post) throws Exception {
        Set<Long> before = new HashSet<>(gallery.rows.keySet());
        int inserts = gallery.inserts.size();
        PostSave.save(context, post);
        waitForSaves();
        ContentValues video = null, text = null;
        long textId = -1;
        for (Map.Entry<Long, ContentValues> row : gallery.rows.entrySet()) {
            if (before.contains(row.getKey())) continue;
            if ("text/plain".equals(row.getValue().getAsString(MediaStore.MediaColumns.MIME_TYPE))) {
                assertNull("two text files for one video", text);
                text = row.getValue();
                textId = row.getKey();
            } else {
                assertNull("two videos for one save", video);
                video = row.getValue();
            }
        }
        assertNotNull("the video wasn't saved", video);
        assertEquals(android.os.Environment.DIRECTORY_MOVIES + "/Threads",
                video.getAsString(MediaStore.MediaColumns.RELATIVE_PATH));
        assertEquals("a row was inserted and taken out again", gallery.rows.size() - before.size(),
                gallery.inserts.size() - inserts);
        if (text == null) return null;
        String videoName = name(video);
        assertEquals(videoName.substring(0, videoName.lastIndexOf('.')) + ".txt", name(text));
        assertEquals(android.os.Environment.DIRECTORY_DOCUMENTS + "/Threads",
                text.getAsString(MediaStore.MediaColumns.RELATIVE_PATH));
        assertEquals(Integer.valueOf(0), text.getAsInteger(MediaStore.MediaColumns.IS_PENDING));
        assertTrue(gallery.inserts.toString(), gallery.inserts.contains(
                ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"), textId)));
        return new String(texts.get(textId).toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
    }

    /** The rows and hidden files the save list still holds, which every finished save crosses off. */
    private Set<String> pendingRows() {
        return new HashSet<>(context.getSharedPreferences("hushthreads_saves", Context.MODE_PRIVATE)
                .getStringSet("pending_rows", Collections.emptySet()));
    }

    private static void await(CountDownLatch latch) {
        try { if (!latch.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("test release timed out"); }
        catch (InterruptedException failure) { throw new IllegalStateException(failure); }
    }

    private int fetched() {
        int hits = 0;
        for (String path : paths) hits += server.hits(path);
        return hits;
    }

    private static String name(ContentValues row) {
        return row.getAsString(MediaStore.MediaColumns.DISPLAY_NAME);
    }

    /** A body that starts the way its kind does and carries its own path, so two files never match. */
    private static byte[] body(boolean video, String path) {
        byte[] bytes = new byte[4096];
        byte[] head = video ? new byte[]{0, 0, 0, 24, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'}
                : new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0};
        System.arraycopy(head, 0, bytes, 0, head.length);
        byte[] mark = path.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        System.arraycopy(mark, 0, bytes, 64, mark.length);
        return bytes;
    }

    private Post photo(String id, String path) {
        server.serve(path, "image/jpeg", body(false, path));
        paths.add(path);
        Post post = new Post(id);
        post.pictures = Arrays.asList(new MediaSave.Rendition(server.origin() + path, 1080, 1350, 0),
                new MediaSave.Rendition(server.origin() + "/small" + path, 320, 400, 0));
        return post;
    }

    private Post video(String id, String path) {
        server.serve(path, "video/mp4", body(true, path));
        paths.add(path);
        Post post = new Post(id);
        post.videos = Collections.singletonList(new MediaSave.Rendition(server.origin() + path, 720, 1280, 0));
        post.pictures = Collections.singletonList(new MediaSave.Rendition(server.origin() + "/cover" + path, 720, 1280, 0));
        return post;
    }

    private static Post dashOnly(String id) {
        Post post = new Post(id);
        post.manifest = "<MPD/>";
        return post;
    }

    private static Post text(String id) {
        return new Post(id);
    }

    private static Post carousel(String id, Post... pages) {
        Post post = new Post(id);
        post.pages = Arrays.asList(pages);
        post.owner = "poster";
        post.takenAt = 1_790_000_000L;
        return post;
    }

    /** A Threads post, or a page of one, as the test's reader hands it over. */
    static final class Post {
        final String id;
        String owner;
        String text;
        String caption;
        long likes = -1, forwards = -1, reposts = -1;
        Long takenAt;
        List<Post> pages;
        List<MediaSave.Rendition> videos;
        String manifest;
        List<MediaSave.Rendition> pictures;
        boolean hasInfo;
        Post linked;
        boolean hasShare;
        Post attached;
        Post reposted;
        Post quoted;

        Post(String id) {
            this.id = id;
        }

        /** This post with [post] as its linked Instagram post. */
        Post linking(Post post) {
            hasInfo = true;
            linked = post;
            return this;
        }

        /** This post sharing others: attached, reposted and quoted, any of them null. */
        Post sharing(Post attached, Post reposted, Post quoted) {
            hasInfo = true;
            hasShare = true;
            this.attached = attached;
            this.reposted = reposted;
            this.quoted = quoted;
            return this;
        }
    }

    /** Reads {@link Post}s, the way the patch's bridges read Threads' own media. */
    static final PostSave.Reader FAKE = new PostSave.Reader() {
        @Override public List<?> carouselMedia(Object media) { return ((Post) media).pages; }
        @Override public List<?> videoVersions(Object media) { return ((Post) media).videos; }
        @Override public String dashManifest(Object media) { return ((Post) media).manifest; }
        @Override public String versionUrl(Object version) { return ((MediaSave.Rendition) version).url; }
        @Override public Integer versionWidth(Object version) { return ((MediaSave.Rendition) version).width; }
        @Override public Integer versionHeight(Object version) { return ((MediaSave.Rendition) version).height; }
        @Override public Object imageVersions(Object media) { return ((Post) media).pictures == null ? null : media; }
        @Override public List<?> imageCandidates(Object versions) { return ((Post) versions).pictures; }
        @Override public String candidateUrl(Object candidate) { return ((MediaSave.Rendition) candidate).url; }
        @Override public int candidateWidth(Object candidate) { return ((MediaSave.Rendition) candidate).width; }
        @Override public int candidateHeight(Object candidate) { return ((MediaSave.Rendition) candidate).height; }
        @Override public String mediaId(Object media) { return ((Post) media).id; }
        @Override public long likeCount(Object media) { return ((Post) media).likes; }
        @Override public long forwardCount(Object media) { return ((Post) media).forwards; }
        @Override public long repostCount(Object media) { return ((Post) media).reposts; }
        @Override public Object owner(Object media) { return ((Post) media).owner; }
        @Override public Long takenAt(Object media) { return ((Post) media).takenAt; }
        @Override public String username(Object user) { return (String) user; }
        @Override public Object postText(Object media) { return ((Post) media).text == null ? null : media; }
        @Override public String textBody(Object text) { return ((Post) text).text; }
        @Override public Object postCaption(Object media) { return ((Post) media).caption == null ? null : media; }
        @Override public String captionText(Object caption) { return ((Post) caption).caption; }
        @Override public Object textPostInfo(Object media) { return ((Post) media).hasInfo ? media : null; }
        @Override public Object linkedInlineMedia(Object info) { return ((Post) info).linked; }
        @Override public Object shareInfo(Object info) { return ((Post) info).hasShare ? info : null; }
        @Override public Object quotedAttachmentPost(Object share) { return ((Post) share).attached; }
        @Override public Object repostedPost(Object share) { return ((Post) share).reposted; }
        @Override public Object quotedPost(Object share) { return ((Post) share).quoted; }
    };

    /** A reader whose every read throws, the way a bridge does when Threads changes its model. */
    static final PostSave.Reader THROWING = (PostSave.Reader) java.lang.reflect.Proxy.newProxyInstance(
            PostSave.Reader.class.getClassLoader(), new Class<?>[]{PostSave.Reader.class}, (proxy, method, args) -> {
                throw new ClassCastException("Threads changed its media model");
            });
}
