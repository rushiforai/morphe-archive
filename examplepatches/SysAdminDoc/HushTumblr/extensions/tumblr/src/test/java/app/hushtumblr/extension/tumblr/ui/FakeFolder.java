/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;

import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;
import java.util.TreeSet;

/** The app behind a folder picked in Android's folder picker, and the finished files Android's download service hands back. */
public final class FakeFolder extends ContentProvider {
    /** The folder a test picks, as the picker names it. */
    public static final Uri PICKED = Uri.parse("content://folder-test/tree/card%3ATumblr");
    private static final int ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    /** The name the folder answers with, or null to answer nothing. */
    public static volatile String name;
    /** Refuses every new file, as a full or removed card does. */
    public static volatile boolean full;
    private static File files, downloads;

    /** Registers the folder and the download service's files, both empty. */
    public static void install() {
        name = "Tumblr";
        full = false;
        File root = new File(RuntimeEnvironment.getApplication().getCacheDir(), "folder-" + System.nanoTime());
        files = new File(root, "folder");
        downloads = new File(root, "downloads");
        if (!files.mkdirs() || !downloads.mkdirs()) throw new IllegalStateException("No folder for the test files");
        Robolectric.setupContentProvider(FakeFolder.class, PICKED.getAuthority());
        Robolectric.setupContentProvider(FakeFolder.class, "downloads");
    }

    /** Lets the app keep writing to the folder, as a pick does. */
    public static void allow(Application app) {
        app.getContentResolver().takePersistableUriPermission(PICKED, ACCESS);
    }

    /** Takes the app's access away, as Android's settings can. */
    public static void refuse(Application app) {
        app.getContentResolver().releasePersistableUriPermission(PICKED, ACCESS);
    }

    /** What download [id] fetched. */
    public static void downloaded(long id, String text) throws IOException {
        try (FileOutputStream out = new FileOutputStream(new File(downloads, String.valueOf(id)))) {
            out.write(text.getBytes("UTF-8"));
        }
    }

    /** The names of the files in the folder. */
    public static Set<String> names() {
        Set<String> names = new TreeSet<>();
        for (String file : files.list()) names.add(file);
        return names;
    }

    public static String read(String file) throws IOException {
        return new String(Files.readAllBytes(new File(files, file).toPath()), "UTF-8");
    }

    public static void put(String file) throws IOException {
        Files.write(new File(files, file).toPath(), new byte[] {1});
    }

    @Override public Bundle call(String method, String arg, Bundle extras) {
        Uri at = extras.getParcelable("uri");
        if (method.equals("android:createDocument")) {
            if (full) throw new IllegalStateException("no room");
            String made = extras.getString(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
            try {
                put(made);
            } catch (IOException failure) {
                throw new IllegalStateException(failure);
            }
            Bundle answer = new Bundle();
            answer.putParcelable("uri", DocumentsContract.buildDocumentUriUsingTree(at, DocumentsContract.getTreeDocumentId(at) + "/" + made));
            return answer;
        }
        if (method.equals("android:deleteDocument") && !fileOf(at).delete()) throw new IllegalStateException("nothing to delete");
        return new Bundle();
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        MatrixCursor rows = new MatrixCursor(projection);
        if (uri.getLastPathSegment().equals("children")) {
            for (String file : names()) {
                Object[] row = new Object[projection.length];
                for (int column = 0; column < projection.length; column++) {
                    row[column] = DocumentsContract.Document.COLUMN_DOCUMENT_ID.equals(projection[column])
                            ? DocumentsContract.getTreeDocumentId(uri) + "/" + file : file;
                }
                rows.addRow(row);
            }
        } else if (name != null) {
            rows.addRow(new Object[] {name});
        }
        return rows;
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(fileOf(uri), ParcelFileDescriptor.parseMode(mode));
    }

    private static File fileOf(Uri uri) {
        String id = uri.getLastPathSegment();
        return "downloads".equals(uri.getAuthority()) ? new File(downloads, id) : new File(files, id.substring(id.lastIndexOf('/') + 1));
    }

    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
