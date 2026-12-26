// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import java.io.InputStream;
import java.io.OutputStream;

/** Photo quality, update prompts and keeping a copy of played voice messages. */
public final class MessengerMedia {
    static final String HD_PHOTOS = "hdphotos";
    static final String NO_UPDATES = "noupdates";
    static final String SAVE_VOICE = "savevoice";
    private static final String FOLDER = "/Messenger voice/";

    private MessengerMedia() {}

    public static boolean fullQualityPhotos() { return MessengerSettings.on(HD_PHOTOS); }
    public static boolean blockUpdatePrompts() { return MessengerSettings.on(NO_UPDATES); }

    /** Called with the file the voice player is about to open. Copies it off the main path; playback never waits. */
    public static void voicePlayed(Uri source) {
        Context context = MessengerSettings.context();
        if (source == null || context == null || !MessengerSettings.on(SAVE_VOICE)
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        String name = fileName(source.getLastPathSegment());
        if (name == null) return;
        new Thread(() -> copy(context.getContentResolver(), source, name), "kzx-voice-copy").start();
    }

    /** A flat audio file name, or null when the source has no usable one. */
    static String fileName(String segment) {
        if (segment == null) return null;
        String safe = segment.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safe.replace(".", "").isEmpty()) return null;
        return safe.contains(".") ? safe : safe + ".m4a";
    }

    private static void copy(ContentResolver resolver, Uri source, String name) {
        Uri collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        Uri target = null;
        try {
            try (Cursor found = resolver.query(collection, new String[] {MediaStore.Audio.Media._ID},
                    MediaStore.Audio.Media.DISPLAY_NAME + "=?", new String[] {name}, null)) {
                if (found != null && found.getCount() > 0) return;
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.Audio.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4");
            values.put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + FOLDER);
            target = resolver.insert(collection, values);
            if (target == null) return;
            try (InputStream in = resolver.openInputStream(source); OutputStream out = resolver.openOutputStream(target)) {
                byte[] buffer = new byte[16 * 1024];
                for (int n; (n = in.read(buffer)) != -1; ) out.write(buffer, 0, n);
            }
        } catch (Exception error) {
            Log.w("KzxMessenger", "voice copy failed: " + error.getClass().getSimpleName());
            if (target != null) resolver.delete(target, null, null);
        }
    }
}
