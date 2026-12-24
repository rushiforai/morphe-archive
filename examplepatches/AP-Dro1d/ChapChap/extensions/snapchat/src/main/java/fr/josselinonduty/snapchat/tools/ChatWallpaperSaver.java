package fr.josselinonduty.snapchat.tools;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Chat wallpaper saver: Conversation.<init> hook reads mChatWallpaper, decrypts the encrypted
 * wallpaper payload with the bundled AES-256-CBC key/iv and saves the image to
 * Pictures/SnapTweaks/ChatWallpapers (MediaStore on Android 10+).
 */
public final class ChatWallpaperSaver {
    private static final String TAG = "SnapTweaksWallpaper";
    private static final Set<String> saved = Collections.synchronizedSet(new HashSet<>());

    private ChatWallpaperSaver() {}

    public static void onConversationBuilt(Object conversation) {
        try {
            if (conversation == null || !Prefs.getBool(Prefs.CHAT_WALLPAPER_DOWNLOAD, false)) return;
            Context app = ModOverlay.getAppContext();
            if (app == null) return;
            Object wallpaper = field(conversation, "mChatWallpaper");
            if (wallpaper == null) return;
            byte[] content = (byte[]) field(wallpaper, "mContentObject");
            if (content == null || content.length < 16) return;
            byte[] key = null, iv = null;
            Object enc = field(wallpaper, "mEncryptionInfo");
            if (enc != null) {
                key = (byte[]) field(enc, "mKey");
                iv = (byte[]) field(enc, "mIv");
            }
            byte[] image = content;
            if (key != null && key.length > 0 && iv != null && iv.length > 0) {
                try {
                    Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                    cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
                    image = cipher.doFinal(content);
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "decrypt failed: " + t);
                    return;
                }
            }
            String hash = sha1(image);
            if (!saved.add(hash)) return;
            String mime = detectMime(image);
            String ext = mime.equals("image/png") ? ".png" : mime.equals("image/webp") ? ".webp"
                    : mime.equals("image/gif") ? ".gif" : ".jpg";
            long now = System.currentTimeMillis();
            String name = "chat_wallpaper_" + now + "_" + hash.substring(0, 8) + ext;
            Uri uri = save(app, image, name, mime);
            if (uri != null) {
                Prefs.setString("chat_wallpaper_last_path", uri.toString());
                android.util.Log.i(TAG, "saved wallpaper " + uri + " bytes=" + image.length);
            } else {
                saved.remove(hash);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "save failed: " + t);
        }
    }

    private static Object field(Object owner, String name) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Uri save(Context app, byte[] bytes, String name, String mime) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver res = app.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, mime);
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SnapTweaks/ChatWallpapers");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = res.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try (OutputStream os = res.openOutputStream(uri)) {
                    if (os == null) return null;
                    os.write(bytes);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                res.update(uri, done, null, null);
                return uri;
            }
            File dir = app.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (dir == null) dir = app.getFilesDir();
            File out = new File(dir, name);
            try (FileOutputStream os = new FileOutputStream(out)) {
                os.write(bytes);
            }
            return Uri.fromFile(out);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "save failed: " + t);
            return null;
        }
    }

    private static String detectMime(byte[] b) {
        if (b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F') return "image/gif";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        return "image/jpeg";
    }

    private static String sha1(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] d = md.digest(data);
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (byte x : d) sb.append(String.format(java.util.Locale.US, "%02x", x & 0xff));
            return sb.toString();
        } catch (Throwable t) {
            return Long.toHexString(System.nanoTime());
        }
    }
}
