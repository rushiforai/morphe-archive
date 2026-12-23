/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.download;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.MediaStore.MediaColumns;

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

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import app.morphe.extension.shared.SettingsContextRule;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SavedVideosTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private Context context;
    private Library library;
    private String owner;
    private static final String STEM = "TH_VID_20260615_142513";
    private static final String WORDS = "Post\nArchived locally\n";
    private long time;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        owner = context.getPackageName();
        time = java.time.LocalDateTime.of(2026, 6, 15, 14, 25, 13).atZone(java.time.ZoneId.systemDefault()).toEpochSecond();
        SaveSettings.SAVE_FOLDER.save("Archive");
    }

    /** Saves a video named [id] and, unless they're null, its text file's [words], the way Android 9 and older do. */
    public static void saveForTests(Context context, String id, String words) throws Exception {
        PostDetails post = PostDetails.of(id);
        MediaStoreWriter writer = new MediaStoreWriter(context, true, words == null ? post : post.withTextFile(words));
        writer.open("video/mp4").write(1);
        writer.commit();
    }

    @After public void tearDown() {
        SaveSettings.SAVE_FOLDER.resetToDefault();
        SaveSettings.FILENAME_TEMPLATE.resetToDefault();
        if (library != null) library.db.close();
    }

    @Test @Config(sdk = 28) public void legacyWriterKeepsActualSidecarAcrossCollisionAndFolderChange() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        SaveSettings.FILENAME_TEMPLATE.save("{video_id}");
        File docs = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Archive");
        docs.mkdirs();
        Files.write(new File(docs, "123.txt").toPath(), "Unrelated".getBytes(StandardCharsets.UTF_8));
        MediaStoreWriter writer = new MediaStoreWriter(context, true, PostDetails.of("123").withTextFile(WORDS));
        writer.open("video/mp4").write(1);
        SaveSettings.SAVE_FOLDER.save("Elsewhere");
        writer.commit();

        List<SavedVideos.Entry> list = SavedVideos.list(context);
        assertEquals(1, list.size());
        SavedVideos.Entry entry = list.get(0);
        assertEquals("123.mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
        File numbered = new File(docs, "123 (1).txt");
        assertTrue(numbered.delete());
        assertNull("never borrow the older unnumbered sidecar", SavedVideos.text(context, entry));
        Files.write(numbered.toPath(), "Replacement, not my sidecar".getBytes(StandardCharsets.UTF_8));
        assertNull(SavedVideos.text(context, entry));
        assertTrue(new File(entry.video.getPath()).delete());
        assertTrue(SavedVideos.list(context).isEmpty());
    }

    @Test public void recordedUrisWinAcrossCustomNamesFoldersAndIndependentNumbering() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Previous/", "My day (1).mp4", owner, time);
        text("Documents/Previous/", "My day (1).txt", owner, time, "Wrong");
        Uri right = text("Documents/Previous/", "My day (1) (2).txt", owner, time, WORDS);
        SavedVideos.record(context, video, right);
        SavedVideos.Entry entry = only();
        assertEquals("My day (1).mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
        library.delete(right, null, null);
        assertNull(SavedVideos.text(context, entry));
        library.delete(video, null, null);
        assertTrue(SavedVideos.list(context).isEmpty());
    }

    /** An Android or media update changes MediaStore's version and keeps every ID, so what was saved stays listed. */
    @Test public void aNewMediaStoreVersionKeepsWhatWasSaved() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Previous/", "My day.mp4", owner, time);
        Uri words = text("Documents/Previous/", "My day.txt", owner, time, WORDS);
        SavedVideos.record(context, video, words);
        library.version = "volume-version-2";
        SavedVideos.Entry entry = only();
        assertEquals("My day.mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
        library.version = "volume-version-3";
        library.db.execSQL("UPDATE files SET _display_name='Another.txt', _size=9 WHERE _id=" + ContentUris.parseId(words));
        assertNull("another file has the text's ID", SavedVideos.text(context, entry));
        library.db.execSQL("UPDATE files SET date_added=date_added+9 WHERE _id=" + ContentUris.parseId(video));
        assertTrue("another video has its ID", SavedVideos.list(context).isEmpty());
    }

    /** Renamed in the gallery, a video and its text keep their IDs, and the next new version doesn't lose them. */
    @Test public void aRenamedVideoStaysAfterANewMediaStoreVersion() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Previous/", "My day.mp4", owner, time);
        Uri words = text("Documents/Previous/", "My day.txt", owner, time, WORDS);
        SavedVideos.record(context, video, words);
        library.db.execSQL("UPDATE files SET _display_name='Beach.mp4' WHERE _id=" + ContentUris.parseId(video));
        library.db.execSQL("UPDATE files SET _display_name='Beach.txt' WHERE _id=" + ContentUris.parseId(words));
        assertEquals("Beach.mp4", only().name);
        library.version = "volume-version-2";
        assertEquals("Beach.mp4", only().name);
        library.db.execSQL("UPDATE files SET _display_name='Sand.mp4' WHERE _id=" + ContentUris.parseId(video));
        assertEquals("Sand.mp4", only().name);
        library.version = "volume-version-3";
        SavedVideos.Entry entry = only();
        assertEquals("Sand.mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
    }

    /** The same with nobody opening the list in between: the time added and the size still tell the two apart. */
    @Test public void aVideoRenamedSinceItWasListedStaysAfterANewMediaStoreVersion() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Previous/", "My day.mp4", owner, time);
        Uri words = text("Documents/Previous/", "My day.txt", owner, time, WORDS);
        SavedVideos.record(context, video, words);
        library.db.execSQL("UPDATE files SET _display_name='Beach.mp4' WHERE _id=" + ContentUris.parseId(video));
        library.db.execSQL("UPDATE files SET _display_name='Beach.txt' WHERE _id=" + ContentUris.parseId(words));
        library.version = "volume-version-2";
        SavedVideos.Entry entry = only();
        assertEquals("Beach.mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
        // Edited in the gallery, it keeps the name the last listing wrote down.
        library.db.execSQL("UPDATE files SET _size=77 WHERE _id=" + ContentUris.parseId(video));
        library.version = "volume-version-3";
        assertEquals("Beach.mp4", only().name);
        // A row MediaStore has no size for is known by its name alone.
        library.db.execSQL("UPDATE files SET _size=0, _display_name='Other.mp4' WHERE _id=" + ContentUris.parseId(video));
        only();
        library.version = "volume-version-4";
        library.db.execSQL("UPDATE files SET _display_name='Third.mp4' WHERE _id=" + ContentUris.parseId(video));
        assertTrue(SavedVideos.list(context).isEmpty());
    }

    /** A new version that comes with another file under the text's ID never makes that file the video's text. */
    @Test public void aListedVideoDoesntVouchForAnotherFilesText() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Previous/", "My day.mp4", owner, time);
        Uri words = text("Documents/Previous/", "My day.txt", owner, time, WORDS);
        SavedVideos.record(context, video, words);
        library.version = "volume-version-2";
        library.db.execSQL("UPDATE files SET _display_name='Another.txt', _size=9 WHERE _id=" + ContentUris.parseId(words));
        assertEquals("My day.mp4", only().name);
        assertNull(SavedVideos.text(context, only()));
    }

    /** After the IDs are renumbered, a receipt says nothing about the video that has its ID now. */
    @Test public void aRenumberedVideoIsFoundByItsNameAgain() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Archive/", "My day.mp4", owner, time);
        SavedVideos.record(context, video, null);
        library.db.execSQL("UPDATE files SET _size=9, _display_name='" + STEM + ".mp4', date_added=" + time + ", date_modified=" + time);
        text("Documents/Archive/", STEM + ".txt", owner, time, WORDS);
        library.version = "volume-version-2";
        SavedVideos.Entry entry = only();
        assertEquals(STEM + ".mp4", entry.name);
        assertEquals(WORDS, SavedVideos.text(context, entry));
    }

    /** Trimmed in place with another app, a video is still in the folder, so it stays on the list. */
    @Test @Config(sdk = 28) public void aVideoEditedInPlaceOnAndroidNineStaysListed() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        MediaStoreWriter writer = new MediaStoreWriter(context, true, PostDetails.of("123").withTextFile(WORDS));
        writer.open("video/mp4").write(1);
        writer.commit();
        SavedVideos.Entry entry = only();
        Files.write(new File(entry.video.getPath()).toPath(), new byte[] {1, 2, 3});
        assertEquals(entry.name, only().name);
        assertNull("its receipt was for the file before", SavedVideos.text(context, only()));
    }

    /** The same for a video named by a template, saved to a folder that isn't the save folder now. */
    @Test @Config(sdk = 28) public void anEditedVideoWithItsOwnNameAndFolderStaysListedOnAndroidNine() throws Exception {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        SaveSettings.FILENAME_TEMPLATE.save("{video_id}");
        MediaStoreWriter writer = new MediaStoreWriter(context, true, PostDetails.of("123").withTextFile(WORDS));
        writer.open("video/mp4").write(1);
        writer.commit();
        SaveSettings.SAVE_FOLDER.save("Elsewhere");
        SavedVideos.Entry entry = only();
        assertEquals("123.mp4", entry.name);
        Files.write(new File(entry.video.getPath()).toPath(), new byte[] {1, 2, 3});
        assertEquals("123.mp4", only().name);
        assertNull("its receipt was for the file before", SavedVideos.text(context, only()));
        assertTrue(new File(entry.video.getPath()).delete());
        assertTrue(SavedVideos.list(context).isEmpty());
    }

    @Test public void oldTextNeedsOneContemporaneousSameOwnerPairAndAnUnindexedVideo() throws Exception {
        gallery();
        Uri video = add("video/mp4", "Movies/Archive/", STEM + ".mp4", owner, time);
        Uri right = text("Documents/Archive/", STEM + ".txt", owner, time + 1, WORDS);
        add("video/mp4", "Movies/Threads/", STEM + ".webm", "other.package", time);
        add("video/mp4", "Movies/Personal/", STEM + ".mp4", owner, time);
        add("video/mp4", "Movies/Archive/", "just-a-video.mp4", owner, time);
        text("Documents/Archive/", STEM + " (1).txt", "other.package", time, "Wrong owner");
        assertEquals(WORDS, SavedVideos.text(context, only()));
        Uri duplicate = text("Documents/Archive/", STEM + " (1).txt", owner, time, "Ambiguous");
        assertNull(SavedVideos.text(context, only()));
        library.delete(duplicate, null, null);
        SavedVideos.record(context, video, null);
        assertNull("an explicit no-text receipt is final", SavedVideos.text(context, only()));
        library.delete(video, null, null);
        add("video/mp4", "Movies/Archive/", STEM + ".mp4", owner, time);
        assertNull("a deleted video's same-name sidecar must not be reused", SavedVideos.text(context, only()));
        library.delete(right, null, null);
        text("Documents/Archive/", STEM + ".txt", owner, time + 60, WORDS);
        assertNull("a later file with even the adjacent ID is not the same save", SavedVideos.text(context, only()));
    }

    @Test @Config(sdk = 29) public void androidTenDoesNotGuessHistoricalTextWithoutOwnership() throws Exception {
        gallery();
        add("video/mp4", "Movies/Threads/", STEM + ".mp4", owner, time);
        text("Documents/Threads/", STEM + ".txt", owner, time, WORDS);
        assertNull(SavedVideos.text(context, only()));
    }

    private SavedVideos.Entry only() throws Exception {
        List<SavedVideos.Entry> list = SavedVideos.list(context);
        assertEquals(1, list.size());
        return list.get(0);
    }

    private void gallery() {
        library = Robolectric.setupContentProvider(Library.class, MediaStore.AUTHORITY);
    }

    private Uri text(String path, String name, String owner, long date, String words) {
        Uri row = add("text/plain", path, name, owner, date);
        Shadows.shadowOf(context.getContentResolver()).registerInputStream(row,
                new ByteArrayInputStream(words.getBytes(StandardCharsets.UTF_8)));
        return row;
    }

    private Uri add(String mime, String path, String name, String owner, long date) {
        ContentValues values = new ContentValues();
        values.put(MediaColumns.MIME_TYPE, mime);
        values.put(MediaColumns.RELATIVE_PATH, path);
        values.put(MediaColumns.DISPLAY_NAME, name);
        values.put(MediaColumns.OWNER_PACKAGE_NAME, owner);
        values.put(MediaColumns.DATE_ADDED, date);
        values.put(MediaColumns.DATE_MODIFIED, date);
        values.put(MediaColumns.SIZE, 1000 + name.length());
        Uri table = mime.startsWith("video/") ? MediaStore.Video.Media.getContentUri("external_primary")
                : MediaStore.Files.getContentUri("external_primary");
        return library.insert(table, values);
    }

    /** A volume's Files and Videos views share IDs. Execute the real query selections. */
    public static final class Library extends ContentProvider {
        SQLiteDatabase db;
        String version = "volume-version";
        @Override public boolean onCreate() {
            db = SQLiteDatabase.create(null);
            db.execSQL("CREATE TABLE files (_id INTEGER PRIMARY KEY AUTOINCREMENT, _display_name TEXT, "
                    + "mime_type TEXT, relative_path TEXT, owner_package_name TEXT, date_added INTEGER, "
                    + "date_modified INTEGER, _size INTEGER, is_pending INTEGER DEFAULT 0, is_trashed INTEGER DEFAULT 0)");
            return true;
        }
        @Override public Bundle call(String method, String arg, Bundle extras) {
            Bundle answer = new Bundle();
            answer.putString(Intent.EXTRA_TEXT, version);
            return answer;
        }
        @Override public Uri insert(Uri uri, ContentValues values) {
            return ContentUris.withAppendedId(uri, db.insertOrThrow("files", null, values));
        }
        @Override public Cursor query(Uri uri, String[] columns, String selection, String[] args, String sort) {
            String scope = uri.getPathSegments().contains("video") ? "mime_type LIKE 'video/%'" : "1";
            if (uri.getLastPathSegment().matches("[0-9]+")) scope += " AND _id=" + ContentUris.parseId(uri);
            return db.query("files", columns, selection == null ? scope : scope + " AND (" + selection + ")",
                    args, null, null, sort);
        }
        @Override public int delete(Uri uri, String where, String[] args) {
            return db.delete("files", "_id=?", new String[] {uri.getLastPathSegment()});
        }
        @Override public int update(Uri uri, ContentValues values, String where, String[] args) {
            throw new UnsupportedOperationException();
        }
        @Override public String getType(Uri uri) { return null; }
    }
}
