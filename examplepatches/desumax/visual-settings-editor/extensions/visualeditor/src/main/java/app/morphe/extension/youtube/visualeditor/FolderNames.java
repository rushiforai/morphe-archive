/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * The folders picked for Morphe's settings, said by their name. Morphe writes a folder's document id
 * into its texts (DocumentTree.getLabel): a path on the internal storage, but only Android's own number
 * when the folder was picked under "Downloads" (Auto-export settings: "Saves to msd/59126").
 */
final class FolderNames {

    private static final Map<String, String> NAMES = new ConcurrentHashMap<>();

    private FolderNames() {
    }

    /** The text with the ids of picked folders replaced by the folders' names. */
    static String readable(String text) {
        try {
            for (Setting<?> s : Setting.allLoadedSettings()) {
                if (!(s instanceof StringSetting setting)) continue;
                String tree = setting.get();
                if (tree == null || !tree.startsWith("content://")) continue;
                Uri uri = Uri.parse(tree);
                if (!DocumentsContract.isTreeUri(uri)) continue;
                String id = DocumentsContract.getTreeDocumentId(uri);
                int colon = id.indexOf(':');
                if (colon < 0 || id.startsWith("primary:")) continue; // a path, or a word, already
                String said = id.substring(0, colon) + "/" + id.substring(colon + 1);
                if (!text.contains(said)) continue;
                String name = NAMES.get(tree);
                if (name == null && (name = nameOf(uri, id, colon)) != null) NAMES.put(tree, name);
                if (name != null) text = text.replace(said, name);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Visual editor: could not name a folder", ex);
        }
        return text;
    }

    @Nullable
    private static String nameOf(Uri tree, String id, int colon) {
        Context context = Utils.getContext();
        String volume = id.substring(0, colon), path = id.substring(colon + 1);
        if (volume.equals("raw")) return path.replaceFirst("^/storage/emulated/\\d+/", "");
        if ("com.android.externalstorage.documents".equals(tree.getAuthority())) {
            for (StorageVolume v : context.getSystemService(StorageManager.class).getStorageVolumes()) {
                if (volume.equalsIgnoreCase(v.getUuid())) return v.getDescription(context) + (path.isEmpty() ? "" : "/" + path);
            }
            return null;
        }
        try (Cursor c = context.getContentResolver().query(DocumentsContract.buildDocumentUriUsingTree(tree, id),
                new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            if (c == null || !c.moveToFirst() || c.getString(0) == null) return null;
            // (where under Downloads the folder is, Android does not say)
            return c.getString(0) + ("com.android.providers.downloads.documents".equals(tree.getAuthority()) ? " (Downloads)" : "");
        }
    }
}
