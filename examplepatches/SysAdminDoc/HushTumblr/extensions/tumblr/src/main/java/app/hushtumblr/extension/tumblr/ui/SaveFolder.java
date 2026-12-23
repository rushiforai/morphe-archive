/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.ContentResolver;
import android.content.Context;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;

import androidx.annotation.Nullable;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/**
 * The folder saved photos and videos go to instead of Downloads, picked in Android's own folder
 * picker. {@link TextSettings#SAVE_FOLDER} holds its address and, on the next line, its name.
 * Android can take the access back at any time, so each save asks whether it's still there and
 * goes to Downloads when it isn't.
 */
public final class SaveFolder {
    private SaveFolder() {}

    /** What {@link TextSettings#SAVE_FOLDER} holds for [folder]. */
    public static String saved(Uri folder, String name) {
        return folder + "\n" + name.replaceAll("\\s+", " ").trim();
    }

    /** The folder's address out of [saved], or null for Downloads. */
    @Nullable
    public static Uri address(String saved) {
        int end = saved.indexOf('\n');
        String address = end < 0 ? saved : saved.substring(0, end);
        return address.isEmpty() ? null : Uri.parse(address);
    }

    /** The folder's name out of [saved], or words that stand in when the phone gave none. */
    public static String name(String saved) {
        int end = saved.indexOf('\n');
        return end < 0 || end == saved.length() - 1 ? L10n.t("your folder") : saved.substring(end + 1);
    }

    /** Whether [folder] is the Download folder itself, where files go without a copy. Android 11 and newer don't offer it. */
    public static boolean isDownloads(Uri folder) {
        String id = DocumentsContract.getTreeDocumentId(folder);
        return id.equals("primary:" + Environment.DIRECTORY_DOWNLOADS) || id.equals("downloads");
    }

    /** Whether Tumblr may still write to [folder]. */
    public static boolean allowed(Context context, Uri folder) {
        for (UriPermission held : context.getContentResolver().getPersistedUriPermissions()) {
            if (held.isWritePermission() && held.getUri().equals(folder)) return true;
        }
        return false;
    }

    /** The folder saves go to now, or null for Downloads. */
    @Nullable
    static Uri now(Context context) {
        if (!Utils.settingsReady() || !PatchFamily.Capability.PHOTO_MENU.installed()) return null;
        Uri folder = address(TextSettings.SAVE_FOLDER.get());
        return folder != null && allowed(context, folder) ? folder : null;
    }

    /** What the folder picker calls [folder], or an empty name when its app won't say. */
    public static String ask(Context context, Uri folder) {
        try (Cursor row = context.getContentResolver().query(document(folder),
                new String[] {DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            String name = row != null && row.moveToFirst() ? row.getString(0) : null;
            return name == null ? "" : name;
        }
    }

    /** The names of the files already in [folder]. */
    static Set<String> files(Context context, Uri folder) {
        Set<String> names = new HashSet<>();
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
        try (Cursor rows = context.getContentResolver().query(children,
                new String[] {DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            while (rows != null && rows.moveToNext()) names.add(rows.getString(0));
        }
        return names;
    }

    /** Copies [from] into a new file in [folder]. A copy that stops halfway is deleted before this throws. */
    static void copyIn(Context context, Uri folder, String name, String mime, InputStream from) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri made = DocumentsContract.createDocument(resolver, document(folder), mime, name);
        if (made == null) throw new FileNotFoundException("the folder made no file");
        boolean whole = false;
        try (OutputStream to = resolver.openOutputStream(made, "w")) {
            if (to == null) throw new FileNotFoundException("the new file can't be written");
            byte[] part = new byte[64 * 1024];
            for (int read; (read = from.read(part)) >= 0; ) to.write(part, 0, read);
            to.flush();
            whole = true;
        } finally {
            if (!whole) DocumentsContract.deleteDocument(resolver, made);
        }
    }

    private static Uri document(Uri folder) {
        return DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
    }
}
