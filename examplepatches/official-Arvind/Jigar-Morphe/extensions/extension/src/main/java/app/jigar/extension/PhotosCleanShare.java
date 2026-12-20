/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clean shares for Google Photos: what Photos sends to another app goes out without metadata, like MIUI's share.
 *
 * Every place Photos starts another app (Context/Activity.startActivity*, Intent.createChooser) is rerouted through
 * the static wrappers below. A send intent (ACTION_SEND / SEND_MULTIPLE, directly or inside a chooser) gets its
 * stream URIs pointed at this provider, which serves a cleaned copy; anything else is started untouched. Only shares
 * are affected: another app picking a photo from Photos reads Photos' own provider and keeps full metadata, and the
 * original file is never changed.
 *
 * JPEG is cleaned without re-encoding: "all" drops EXIF, XMP and comments (keeping only the orientation, so the photo
 * stays upright) and cuts what follows the image (a Motion Photo's video); "location" removes only the GPS tags and
 * XMP. PNG and WebP lose their GPS tags. HEIC and videos go out unchanged. Links in shared text lose tracking
 * parameters.
 */
public final class PhotosCleanShare extends ContentProvider {
    public static final String SWITCH = "photos_clean_share";
    /** "all" (default) or "location". */
    public static final String MODE = "photos_clean_share_mode";

    private static volatile Context app;
    private static volatile String authority;

    // ---- switches ---------------------------------------------------------------------------------------------

    private static boolean on() {
        Context context = app;
        return context != null && JigarSwitches.get(context, SWITCH);
    }

    public static boolean allMetadata(Context context) {
        return !"location".equals(JigarPrefs.store(context).getString(MODE, "all"));
    }

    public static void setAllMetadata(Context context, boolean all) {
        JigarPrefs.store(context).edit().putString(MODE, all ? "all" : "location").apply();
    }

    // ---- call-site wrappers (the patch replaces Photos' own calls with these) ----------------------------------

    public static void startActivity(Context context, Intent intent) {
        context.startActivity(share(intent));
    }

    public static void startActivity(Context context, Intent intent, Bundle options) {
        context.startActivity(share(intent), options);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int request) {
        activity.startActivityForResult(share(intent), request);
    }

    public static void startActivityForResult(Activity activity, Intent intent, int request, Bundle options) {
        activity.startActivityForResult(share(intent), request, options);
    }

    public static Intent createChooser(Intent target, CharSequence title) {
        return Intent.createChooser(share(target), title);
    }

    public static Intent createChooser(Intent target, CharSequence title, IntentSender sender) {
        return Intent.createChooser(share(target), title, sender);
    }

    /** Rewrites a send intent (or the one inside a chooser) to go out clean; returns every other intent untouched. */
    public static Intent share(Intent intent) {
        if (intent == null || !on()) return intent;
        try {
            String action = intent.getAction();
            if (Intent.ACTION_CHOOSER.equals(action)) {
                Intent inner = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                if (inner != null) intent.putExtra(Intent.EXTRA_INTENT, share(inner));
                return intent;
            }
            if (!Intent.ACTION_SEND.equals(action) && !Intent.ACTION_SEND_MULTIPLE.equals(action)) return intent;

            boolean changed = false;
            if (Intent.ACTION_SEND.equals(action)) {
                Uri stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                Uri wrapped = wrap(stream);
                if (wrapped != stream) {
                    intent.putExtra(Intent.EXTRA_STREAM, wrapped);
                    changed = true;
                }
            } else {
                ArrayList<Uri> streams = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (streams != null) {
                    ArrayList<Uri> out = new ArrayList<>(streams.size());
                    for (Uri uri : streams) {
                        Uri wrapped = wrap(uri);
                        changed |= wrapped != uri;
                        out.add(wrapped);
                    }
                    intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, out);
                }
            }
            ClipData clip = intent.getClipData();
            if (clip != null) {
                ClipData clean = null;
                for (int i = 0; i < clip.getItemCount(); i++) {
                    ClipData.Item item = clip.getItemAt(i);
                    Uri uri = wrap(item.getUri());
                    ClipData.Item next = uri == item.getUri() ? item : new ClipData.Item(item.getText(), item.getIntent(), uri);
                    if (clean == null) clean = new ClipData(clip.getDescription(), next);
                    else clean.addItem(next);
                }
                if (clean != null) intent.setClipData(clean);
            }
            CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (text != null) {
                String cleaned = cleanLinks(text.toString());
                if (!cleaned.contentEquals(text)) intent.putExtra(Intent.EXTRA_TEXT, cleaned);
            }
            if (changed) {
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                JigarLog.debug("photos clean share: " + action + " rewritten");
            }
        } catch (Throwable t) {
            // A share must never fail because of us: anything unexpected sends it as Photos built it.
            JigarLog.note("photos clean share skipped: " + t);
        }
        return intent;
    }

    private static Uri wrap(Uri uri) {
        String auth = authority;
        if (uri == null || auth == null) return uri;
        String scheme = uri.getScheme();
        if (!"content".equals(scheme) && !"file".equals(scheme)) return uri;
        if (auth.equals(uri.getAuthority())) return uri;
        String key = Base64.encodeToString(uri.toString().getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        return new Uri.Builder().scheme("content").authority(auth).appendPath("s").appendPath(key).build();
    }

    private static Uri original(Uri uri) {
        String key = uri.getLastPathSegment();
        return Uri.parse(new String(Base64.decode(key, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING),
                StandardCharsets.UTF_8));
    }

    private static final Pattern TRACKING = Pattern.compile(
            "([?&])(utm_[a-z_]+|fbclid|gclid|igsh|igshid|si|mc_cid|mc_eid)=[^&#\\s]*", Pattern.CASE_INSENSITIVE);

    static String cleanLinks(String text) {
        String out = text;
        for (int i = 0; i < 8; i++) {
            Matcher m = TRACKING.matcher(out);
            if (!m.find()) break;
            out = m.replaceAll("$1");
        }
        return out.replaceAll("\\?&+", "?").replaceAll("&{2,}", "&").replaceAll("[?&](?=[#\\s]|$)", "");
    }

    // ---- the provider -----------------------------------------------------------------------------------------

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) return true;
        app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            // Read back, not hard-coded: "Install next to the original" renames every authority.
            ProviderInfo info = context.getPackageManager().getProviderInfo(
                    new ComponentName(context, PhotosCleanShare.class), 0);
            authority = info.authority.split(";")[0];
        } catch (Throwable t) {
            authority = null;
        }
        return true;
    }

    @Override
    public String getType(Uri uri) {
        try {
            return app.getContentResolver().getType(original(uri));
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        String name = "photo";
        try (Cursor c = app.getContentResolver().query(original(uri), new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) name = c.getString(0);
        } catch (Throwable ignored) {
        }
        long size = 0;
        try {
            size = prepare(uri).length();
        } catch (Throwable ignored) {
        }
        String[] columns = projection != null ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(columns);
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) row[i] = name;
            else if (OpenableColumns.SIZE.equals(columns[i])) row[i] = size;
        }
        cursor.addRow(row);
        return cursor;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws java.io.FileNotFoundException {
        try {
            return ParcelFileDescriptor.open(prepare(uri), ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (java.io.FileNotFoundException e) {
            throw e;
        } catch (Throwable t) {
            JigarLog.error(app, "photos clean share", t);
            throw new java.io.FileNotFoundException("clean share failed: " + t);
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }

    // ---- cleaning ---------------------------------------------------------------------------------------------

    /**
     * Reads Photos' own provider as Photos. openFile and query run on a binder thread under the receiving app's
     * identity (Quick Share, WhatsApp...), and Photos' MediaContentProvider refuses that caller ("Permission
     * Denial"). Clearing the calling identity for the read is Android's documented way for a provider to act as
     * itself; the receiving app still only gets this cleaned file, through the grant on Jigar's own URI.
     */
    private static File prepare(Uri uri) throws Exception {
        long identity = android.os.Binder.clearCallingIdentity();
        try {
            return prepareAsPhotos(uri);
        } finally {
            android.os.Binder.restoreCallingIdentity(identity);
        }
    }

    private static synchronized File prepareAsPhotos(Uri uri) throws Exception {
        Context context = app;
        boolean all = allMetadata(context);
        File dir = new File(context.getCacheDir(), "jigar-share");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException("no cache dir");
        sweep(dir);
        String key = uri.getLastPathSegment() + (all ? "a" : "l");
        File out = new File(dir, hex(MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8))));
        if (out.isFile() && out.length() > 0) return out;

        File raw = new File(dir, out.getName() + ".raw");
        try (InputStream in = context.getContentResolver().openInputStream(original(uri));
             OutputStream os = new FileOutputStream(raw)) {
            if (in == null) throw new java.io.FileNotFoundException("original not readable");
            byte[] buffer = new byte[64 * 1024];
            int n;
            while ((n = in.read(buffer)) > 0) os.write(buffer, 0, n);
        }
        byte[] head = new byte[12];
        try (InputStream in = new java.io.FileInputStream(raw)) {
            int read = in.read(head);
            if (read < 4) head = new byte[12];
        }
        if ((head[0] & 0xff) == 0xFF && (head[1] & 0xff) == 0xD8) {
            cleanJpeg(raw, out, all);
        } else if (isPng(head) || isWebp(head)) {
            if (!raw.renameTo(out)) throw new java.io.IOException("rename failed");
            dropTags(out, true);
        } else {
            // HEIC and videos: no lossless way to rewrite their metadata here, so they go out unchanged.
            if (!raw.renameTo(out)) throw new java.io.IOException("rename failed");
        }
        raw.delete();
        return out;
    }

    /** Keeps the image data byte for byte; drops metadata segments and everything after the end of the image. */
    static void cleanJpeg(File in, File out, boolean all) throws Exception {
        byte[] data = readAll(in);
        int orientation = ExifInterface.ORIENTATION_UNDEFINED;
        try {
            orientation = new ExifInterface(in.getAbsolutePath())
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
        } catch (Throwable ignored) {
        }
        ByteArrayOutputStream os = new ByteArrayOutputStream(data.length);
        os.write(0xFF);
        os.write(0xD8);
        int p = 2;
        while (p + 4 <= data.length) {
            if ((data[p] & 0xff) != 0xFF) throw new java.io.IOException("not a JPEG marker at " + p);
            int marker = data[p + 1] & 0xff;
            if (marker == 0xFF) { p++; continue; }
            if (marker == 0xDA) {
                // Start of scan: copy the entropy-coded data up to and including the end-of-image marker, then stop.
                int end = eoi(data, p);
                os.write(data, p, end - p);
                break;
            }
            int length = ((data[p + 2] & 0xff) << 8) | (data[p + 3] & 0xff);
            int next = p + 2 + length;
            if (next > data.length) throw new java.io.IOException("truncated JPEG");
            if (keep(data, p, marker, all)) os.write(data, p, next - p);
            p = next;
        }
        try (FileOutputStream fos = new FileOutputStream(out)) {
            os.writeTo(fos);
        }
        if (all && orientation != ExifInterface.ORIENTATION_UNDEFINED && orientation != ExifInterface.ORIENTATION_NORMAL) {
            ExifInterface exif = new ExifInterface(out.getAbsolutePath());
            exif.setAttribute(ExifInterface.TAG_ORIENTATION, String.valueOf(orientation));
            exif.saveAttributes();
        }
        if (!all) dropTags(out, true);
    }

    private static boolean keep(byte[] data, int p, int marker, boolean all) {
        if (marker == 0xFE) return !all;                        // comment
        if (marker == 0xE1) return !all && !startsWith(data, p + 4, "http://ns.adobe.com/xap/1.0/"); // EXIF / XMP
        if (marker == 0xE2) return startsWith(data, p + 4, "ICC_PROFILE");  // colour profile; drops MPF (gain map)
        if (marker == 0xEE) return true;                        // Adobe colour transform
        if (marker >= 0xE3 && marker <= 0xEF) return !all;      // other application segments
        return true;                                            // JFIF and every coding segment
    }

    private static int eoi(byte[] data, int from) {
        for (int i = from + 2; i + 1 < data.length; i++) {
            if ((data[i] & 0xff) == 0xFF && (data[i + 1] & 0xff) == 0xD9) return i + 2;
        }
        return data.length;
    }

    /** Removes every GPS tag (and, for location-only, XMP, which can carry the place too). */
    private static void dropTags(File file, boolean xmp) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            for (Field field : ExifInterface.class.getFields()) {
                if (field.getType() == String.class && field.getName().startsWith("TAG_GPS_")) {
                    exif.setAttribute((String) field.get(null), null);
                }
            }
            if (xmp) exif.setAttribute("Xmp", null);
            exif.saveAttributes();
        } catch (Throwable t) {
            JigarLog.note("photos clean share: tags kept for " + file.getName() + ": " + t);
        }
    }

    private static boolean startsWith(byte[] data, int at, String text) {
        byte[] bytes = text.getBytes(StandardCharsets.US_ASCII);
        if (at + bytes.length > data.length) return false;
        for (int i = 0; i < bytes.length; i++) if (data[at + i] != bytes[i]) return false;
        return true;
    }

    private static boolean isPng(byte[] h) {
        return (h[0] & 0xff) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
    }

    private static boolean isWebp(byte[] h) {
        return h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F' && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
    }

    private static byte[] readAll(File file) throws Exception {
        try (InputStream in = new java.io.FileInputStream(file)) {
            ByteArrayOutputStream os = new ByteArrayOutputStream((int) Math.min(file.length(), Integer.MAX_VALUE));
            byte[] buffer = new byte[64 * 1024];
            int n;
            while ((n = in.read(buffer)) > 0) os.write(buffer, 0, n);
            return os.toByteArray();
        }
    }

    /** Cleaned copies live a day at most. */
    private static void sweep(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - 24L * 60 * 60 * 1000;
        for (File file : files) if (file.lastModified() < cutoff) file.delete();
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format(Locale.ROOT, "%02x", b));
        return out.toString();
    }
}
