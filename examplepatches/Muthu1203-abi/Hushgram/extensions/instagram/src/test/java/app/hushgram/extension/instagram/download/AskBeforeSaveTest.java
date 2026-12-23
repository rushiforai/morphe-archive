/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.download;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Environment;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.InetAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.settings.BaseSettings;
import app.hushgram.extension.shared.settings.PauseForTests;

/** The box Ask before each save shows, and the name and folder a real loopback save ends up with. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, shadows = CarouselSaveTest.LocalCandidates.class)
public class AskBeforeSaveTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private Context context;
    private LocalServer server;
    private MediaSaveTest.Gallery gallery;
    private ActivityController<Activity> screen;

    @Before public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        context.getApplicationInfo().targetSdkVersion = 37;
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        BaseSettings.SAFE_MODE.save(false);
        server = new LocalServer();
        CarouselSaveTest.LocalCandidates.origin = server.origin();
        MediaSave.policyForTests = new MediaUrlPolicy(host -> new InetAddress[]{InetAddress.getByName("10.9.8.7")}) {
            @Override Refusal refusal(URL url) {
                return url.toString().startsWith(server.origin() + "/") ? null : super.refusal(url);
            }
        };
        gallery = Robolectric.setupContentProvider(MediaSaveTest.Gallery.class, MediaStore.AUTHORITY);
        for (int id = 1; id <= 4; id++) {
            for (android.net.Uri collection : Arrays.asList(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)) {
                Shadows.shadowOf(context.getContentResolver()).registerOutputStream(
                        ContentUris.withAppendedId(collection, id), new ByteArrayOutputStream());
            }
        }
        SaveLeftovers.forgetSweepForTests();
        AskBeforeSave.forgetForTests(context);
        resetSettings();
        screen = Robolectric.buildActivity(Activity.class).setup();
        Utils.setActivity(screen.get());
        Settings.ASK_BEFORE_SAVE.save(true);
    }

    @After public void tearDown() throws Exception {
        AskBeforeSave.forgetForTests(context);
        for (SaveControl.Running save : SaveControl.running()) SaveControl.cancel(save.id);
        waitForSaves();
        screen.close();
        server.close();
        MediaSave.policyForTests = null;
        resetSettings();
        Utils.awaitBackgroundTasksForTests();
        SaveLeftovers.forgetSweepForTests();
    }

    private static void resetSettings() {
        Settings.ASK_BEFORE_SAVE.resetToDefault();
        Settings.ASK_FOR_VIDEOS.resetToDefault();
        Settings.ASK_FOR_PHOTOS.resetToDefault();
        Settings.ASK_FOR_AUDIO.resetToDefault();
        Settings.ASK_ONLY_WHEN_HELD.resetToDefault();
        Settings.SAVE_FOLDER.resetToDefault();
        Settings.SAVE_NAME_BY_POST.resetToDefault();
        Settings.SAVE_FOLDER_PER_ACCOUNT.resetToDefault();
        Settings.FILENAME_TEMPLATE.resetToDefault();
    }

    private static void waitForSaves() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (MediaSave.savesInFlight() != 0) {
            assertTrue("a save never ended", System.nanoTime() < deadline);
            Thread.sleep(10);
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static byte[] body(boolean video) {
        byte[] bytes = new byte[4096];
        byte[] head = video ? new byte[]{0, 0, 0, 24, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'}
                : new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0};
        System.arraycopy(head, 0, bytes, 0, head.length);
        return bytes;
    }

    private String serve(boolean video, String path) {
        server.serve(path, video ? "video/mp4" : "image/jpeg", body(video));
        return server.origin() + path;
    }

    private boolean video(PostDetails details) {
        return MediaSave.saveVideo(context, SavesForTests.renditions(serve(true, "/clip.mp4")), null, details);
    }

    private boolean photo(PostDetails details) {
        return MediaSave.savePhoto(context, SavesForTests.renditions(serve(false, "/photo.jpg")), details);
    }

    private MediaSave.Item page(boolean video, String path) {
        return new MediaSave.Item(video, SavesForTests.renditions(serve(video, path)), null, PostDetails.of("42"));
    }

    private static AlertDialog box() {
        AlertDialog box = AskBeforeSave.boxForTests();
        assertNotNull("no box asked for the name", box);
        assertTrue(box.isShowing());
        return box;
    }

    private static <V extends View> List<V> all(View view, Class<V> kind) {
        List<V> found = new ArrayList<>();
        if (kind.isInstance(view)) found.add(kind.cast(view));
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) found.addAll(all(group.getChildAt(i), kind));
        }
        return found;
    }

    private static EditText name(AlertDialog box) {
        return all(box.getWindow().getDecorView(), EditText.class).get(0);
    }

    private static EditText newFolder(AlertDialog box) {
        return all(box.getWindow().getDecorView(), EditText.class).get(1);
    }

    private static List<String> folders(AlertDialog box) {
        List<String> folders = new ArrayList<>();
        for (RadioButton choice : all(box.getWindow().getDecorView(), RadioButton.class)) folders.add(choice.getText().toString());
        return folders;
    }

    private static void pick(AlertDialog box, String folder) {
        RadioGroup group = all(box.getWindow().getDecorView(), RadioGroup.class).get(0);
        for (RadioButton choice : all(group, RadioButton.class)) {
            if (folder.contentEquals(choice.getText())) group.check(choice.getId());
        }
    }

    private static void press(AlertDialog box, int button) {
        box.getButton(button).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private String saved(long id, String column) {
        ContentValues row = gallery.rows.get(id);
        assertNotNull("nothing was saved as " + id, row);
        assertEquals(Integer.valueOf(0), row.getAsInteger(MediaStore.MediaColumns.IS_PENDING));
        return row.getAsString(column);
    }

    private String nameOf(long id) {
        return saved(id, MediaStore.MediaColumns.DISPLAY_NAME);
    }

    private String folderOf(long id) {
        return saved(id, MediaStore.MediaColumns.RELATIVE_PATH);
    }

    @Test public void offByDefaultASaveStartsAtOnce() throws Exception {
        Settings.ASK_BEFORE_SAVE.resetToDefault();
        assertFalse(Settings.ASK_BEFORE_SAVE.get());
        assertTrue(video(PostDetails.NONE));
        assertNull(AskBeforeSave.boxForTests());
        waitForSaves();
        assertTrue(nameOf(1), nameOf(1).matches("IG_VID_\\d{8}_\\d{6}\\.mp4"));
        assertEquals("Movies/Instagram", folderOf(1));
    }

    /** The typed name and a new folder hold for this save alone, cleaned, and the folder is offered next time. */
    @Test public void aTypedNameAndANewFolderAreForThatSaveOnly() throws Exception {
        assertTrue(video(PostDetails.of("42")));
        assertEquals("a save started before the answer", 0, MediaSave.savesInFlight());
        AlertDialog box = box();
        assertTrue(name(box).getText().toString(), name(box).getText().toString().matches("IG_VID_\\d{8}_\\d{6}"));
        assertEquals(Arrays.asList("Instagram", "New folder"), folders(box));
        assertEquals(View.GONE, newFolder(box).getVisibility());

        name(box).setText(" My cat / 1.mp4 ");
        pick(box, "New folder");
        assertEquals(View.VISIBLE, newFolder(box).getVisibility());
        press(box, DialogInterface.BUTTON_POSITIVE);
        assertTrue("the box closed without a folder name", box.isShowing());
        newFolder(box).setText("../Cats");
        press(box, DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertFalse(box.isShowing());
        assertEquals("My cat _ 1.mp4", nameOf(1));
        assertEquals("Movies/" + SaveFolder.cleanName("../Cats"), folderOf(1));
        assertFalse(folderOf(1), folderOf(1).contains(".."));
        assertEquals("the setting moved", "Instagram", Settings.SAVE_FOLDER.get());

        assertTrue(photo(PostDetails.of("43")));
        box = box();
        String cats = SaveFolder.cleanName("../Cats");
        assertEquals(Arrays.asList("Instagram", cats, "New folder"), folders(box));
        name(box).setText("");
        press(box, DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertTrue(nameOf(2), nameOf(2).matches("IG_IMG_\\d{8}_\\d{6}\\.jpg"));
        assertEquals("Pictures/Instagram", folderOf(2));

        assertTrue(photo(PostDetails.of("44")));
        pick(box(), cats);
        press(box(), DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertEquals("Pictures/" + cats, folderOf(3));
    }

    @Test public void cancelSavesNothing() throws Exception {
        assertTrue(video(PostDetails.NONE));
        press(box(), DialogInterface.BUTTON_NEGATIVE);
        waitForSaves();
        assertNull(AskBeforeSave.boxForTests());
        assertTrue(gallery.rows.isEmpty());
        assertEquals(0, server.hits("/clip.mp4"));
    }

    /** A post's pages ask once, and a story reel's second batch joins the same box and counts on. */
    @Test public void pagesAskOnceAndAreNumbered() throws Exception {
        assertTrue(MediaSave.saveBatch(context, Arrays.asList(page(false, "/1.jpg"), page(true, "/2.mp4")), null));
        AlertDialog box = box();
        assertTrue(MediaSave.saveBatch(context, Collections.singletonList(page(false, "/3.jpg")), null));
        assertSame(box, box());
        name(box).setText("trip");
        press(box, DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertEquals(3, gallery.rows.size());
        assertEquals("trip_1.jpg", nameOf(1));
        assertEquals("trip_2.mp4", nameOf(2));
        assertEquals("trip_3.jpg", nameOf(3));
    }

    /** A second tap that lands before the box took the screen doesn't save the reel twice. */
    @Test public void aSecondTapDoesntSaveTwice() throws Exception {
        assertTrue(video(PostDetails.of("42")));
        AlertDialog box = box();
        assertTrue(video(PostDetails.of("42")));
        assertSame(box, box());
        press(box, DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertEquals(1, gallery.rows.size());
    }

    /** A song starts with its artist and title, stays an M4A in the audio files and keeps its own folders. */
    @Test public void audioHasItsOwnNameAndFolders() throws Exception {
        byte[] bytes = new byte[4096];
        bytes[3] = 0x18;
        System.arraycopy("ftypM4A ".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, bytes, 4, 8);
        server.serve("/song.mp4", "video/mp4", bytes);
        assertTrue(MediaSave.saveAudio(context, server.origin() + "/song.mp4", PostDetails.of(null, "Anirudh - Hukum", null)));
        AlertDialog box = box();
        assertEquals("Anirudh - Hukum", name(box).getText().toString());
        pick(box, "New folder");
        newFolder(box).setText("Songs");
        press(box, DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertEquals("Anirudh - Hukum.m4a", nameOf(1));
        assertEquals(Environment.DIRECTORY_RECORDINGS + "/Songs", folderOf(1));
        assertEquals(Collections.singletonList("Songs"), AskBeforeSave.folders(context, AskBeforeSave.Kind.AUDIO));
        assertTrue(AskBeforeSave.folders(context, AskBeforeSave.Kind.VIDEO).isEmpty());
    }

    @Test public void theNameStartsFromWhatTheSaveKnows() {
        Date now = new Date(1_790_000_000_000L);
        Date posted = new Date(1_780_000_000_000L);
        String stamp = FileNameTemplate.stamp(posted);
        PostDetails known = PostDetails.of("42", "someone", posted).onPage(3);
        assertEquals("someone_" + stamp, AskBeforeSave.suggested(AskBeforeSave.Kind.AUDIO, false, known.onPage(0), now));
        assertEquals("someone_" + stamp, AskBeforeSave.suggested(AskBeforeSave.Kind.PHOTO, true, known, now));
        assertEquals("IG_AUD_" + FileNameTemplate.stamp(now),
                AskBeforeSave.suggested(AskBeforeSave.Kind.AUDIO, false, PostDetails.NONE, now));
        assertEquals("IG_VID_" + FileNameTemplate.stamp(now),
                AskBeforeSave.suggested(AskBeforeSave.Kind.VIDEO, false, known, now));
        Settings.SAVE_NAME_BY_POST.save(true);
        assertEquals("someone_" + stamp + "_3", AskBeforeSave.suggested(AskBeforeSave.Kind.VIDEO, false, known, now));
    }

    @Test public void eachKindHasItsOwnSwitch() throws Exception {
        Settings.ASK_FOR_PHOTOS.save(false);
        assertTrue(photo(PostDetails.NONE));
        assertNull(AskBeforeSave.boxForTests());
        waitForSaves();
        assertEquals(1, gallery.rows.size());
        assertTrue(video(PostDetails.NONE));
        box();
    }

    /** With Ask only when you hold Download on, a tap and a menu save at once and one held press asks once. */
    @Test public void onlyAHeldIconAsks() throws Exception {
        Settings.ASK_ONLY_WHEN_HELD.save(true);
        assertTrue(video(PostDetails.NONE));
        assertNull(AskBeforeSave.boxForTests());
        waitForSaves();

        assertTrue(AskBeforeSave.held(() -> assertTrue(video(PostDetails.NONE))));
        press(box(), DialogInterface.BUTTON_POSITIVE);
        waitForSaves();
        assertTrue(video(PostDetails.NONE));
        assertNull("the hold counted twice", AskBeforeSave.boxForTests());
        waitForSaves();

        AskBeforeSave.held();
        AskBeforeSave.tapped();
        assertTrue(video(PostDetails.NONE));
        assertNull("a tap after a hold asked", AskBeforeSave.boxForTests());
        waitForSaves();
        assertEquals(4, gallery.rows.size());

        Settings.ASK_ONLY_WHEN_HELD.save(false);
        assertFalse("an icon's hold was taken with every save asking", AskBeforeSave.held(() -> fail("ran")));
    }

    /** With no screen to ask on, and for a profile picture, the save goes on as it always did. */
    @Test public void aSaveNobodyCanAnswerGoesOn() throws Exception {
        assertTrue(photo(PostDetails.profilePicture("someone")));
        assertNull(AskBeforeSave.boxForTests());
        waitForSaves();
        screen.get().finish();
        assertTrue(video(PostDetails.NONE));
        assertNull(AskBeforeSave.boxForTests());
        waitForSaves();
        assertEquals(2, gallery.rows.size());
        assertEquals("Movies/Instagram", folderOf(2));
    }

    /** A name that's already in the folder gets the time on the end; the first file keeps its bytes. */
    @Test @Config(sdk = 28, shadows = CarouselSaveTest.LocalCandidates.class)
    public void aTakenNameIsNeverWrittenOver() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Twice");
        try {
            for (int save = 1; save <= 2; save++) {
                assertTrue(video(PostDetails.NONE));
                AlertDialog box = box();
                name(box).setText("same");
                if (save == 1) {
                    pick(box, "New folder");
                    newFolder(box).setText("Twice");
                } else {
                    pick(box, "Twice");
                }
                press(box, DialogInterface.BUTTON_POSITIVE);
                waitForSaves();
            }
            String[] files = folder.list();
            assertNotNull(files);
            Arrays.sort(files);
            assertEquals(Arrays.toString(files), 2, files.length);
            assertEquals("same.mp4", files[0]);
            assertTrue(files[1], files[1].matches("same_\\d{6}\\.mp4"));
        } finally {
            File[] files = folder.listFiles();
            if (files != null) for (File file : files) assertTrue(file.delete());
            folder.delete();
        }
    }

    @Test public void aTypedNameIsCleanedAndLeavesRoom() {
        assertEquals("song", FileNameTemplate.typed("song.m4a"));
        assertEquals("", FileNameTemplate.typed(" .. "));
        StringBuilder wordy = new StringBuilder();
        for (int i = 0; i < 100; i++) wordy.append("\u0ba4");
        int bytes = FileNameTemplate.typed(wordy.toString()).getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        assertTrue(String.valueOf(bytes), bytes > 150 && bytes <= FileNameTemplate.MAX_NAME_BYTES - 10);
    }
}
