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

import android.content.ClipData;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

/**
 * Google Lens for the Photos copy installed next to the original.
 *
 * Photos opens Lens by handing the Google app the photo through its "google://lens" activity, and the Google app
 * answers only callers whose package name is on Google's list (com.google.android.apps.photos is, the renamed copy is
 * not): otherwise it shows Photos' own "Install the Google app to use Lens." The Google app's share target
 * (LensShareEntryPointActivity) takes any image from any app and opens the same Lens, so for the renamed copy the
 * bitmap Photos prepared is saved to the cache and shared there. The original package name, or anything that goes
 * wrong, starts Photos' own intent unchanged.
 */
public final class PhotosLens extends ContentProvider {
    private static final String STOCK = "com.google.android.apps.photos";
    private static final String GOOGLE_APP = "com.google.android.googlequicksearchbox";
    private static final String LENS_SHARE = "com.google.android.apps.search.lens.LensShareEntryPointActivity";
    private static final String FILE = "lens.jpg";

    private static volatile String authority;

    /** Replaces Photos' startActivity for its Lens intent. */
    public static void start(Context context, Intent intent) {
        if (!STOCK.equals(context.getPackageName())) {
            try {
                if (viaShare(context, intent)) return;
            } catch (Throwable t) {
                JigarLog.note("photos lens: share route failed, using Photos' own: " + t);
            }
        }
        context.startActivity(intent);
    }

    private static boolean viaShare(Context context, Intent intent) throws Exception {
        String auth = authority;
        if (auth == null) return false;
        Bundle params = intent.getBundleExtra("lens_activity_params");
        Object image = params == null ? null : params.get("postcapture_image");
        Bitmap bitmap = null;
        String step = params == null ? "no lens_activity_params" : image == null ? "no postcapture_image" : "";
        if (image instanceof Parcelable) {
            try {
                bitmap = lensBitmap((Parcelable) image);
            } catch (Throwable t) {
                step = "lens path: " + t;
            }
        }
        if (bitmap == null) bitmap = findBitmap(image, 6);
        if (bitmap == null) {
            JigarLog.note("photos lens: no bitmap in Photos' Lens request (" + step + ")");
            return false;
        }
        File dir = new File(context.getCacheDir(), "jigar-lens");
        if (!dir.isDirectory() && !dir.mkdirs()) return false;
        File out = new File(dir, FILE);
        try (FileOutputStream os = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, os);
        }
        Uri uri = new Uri.Builder().scheme("content").authority(auth).appendPath(FILE)
                .appendQueryParameter("t", String.valueOf(out.lastModified())).build();
        Intent share = new Intent(Intent.ACTION_SEND)
                .setClassName(GOOGLE_APP, LENS_SHARE)
                .setType("image/jpeg")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        share.setClipData(ClipData.newRawUri("lens", uri));
        context.startActivity(share);
        JigarLog.debug("photos lens: opened through the Google app's share target");
        return true;
    }

    /** The Bitmap inside Photos' LensImage, found by type so obfuscated field names do not matter. */
    private static Bitmap findBitmap(Object object, int depth) {
        if (object == null || depth < 0) return null;
        if (object instanceof Bitmap) return (Bitmap) object;
        if (object instanceof Bundle) {
            Bundle bundle = (Bundle) object;
            for (String key : bundle.keySet()) {
                Bitmap found = findBitmap(bundle.get(key), depth - 1);
                if (found != null) return found;
            }
            return null;
        }
        String name = object.getClass().getName();
        if (name.startsWith("java.") || name.startsWith("android.")) return null;
        for (Class<?> type = object.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType().isPrimitive() || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    Bitmap found = findBitmap(field.get(object), depth - 1);
                    if (found != null) return found;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    /**
     * The Lens SDK's own path, by its fixed keys: LensImage writes a Bundle with "BinderBitmap"; BinderBitmap writes a
     * Bundle with the "binder"; that binder answers transaction 1 with a Bundle holding "bitmap". In this process the
     * binder is the local object, so the transaction is a direct call.
     */
    private static Bitmap lensBitmap(Parcelable image) throws Exception {
        Bundle outer = bundleOf(image);
        if (outer == null) throw new IllegalStateException("LensImage wrote no Bundle");
        outer.setClassLoader(image.getClass().getClassLoader());
        Object binderBitmap = outer.get("BinderBitmap");
        if (!(binderBitmap instanceof Parcelable)) throw new IllegalStateException("no BinderBitmap");
        Bundle inner = bundleOf((Parcelable) binderBitmap);
        android.os.IBinder binder = inner == null ? null : inner.getBinder("binder");
        if (binder == null) throw new IllegalStateException("no binder");
        Parcel data = Parcel.obtain(), reply = Parcel.obtain();
        try {
            binder.transact(1, data, reply, 0);
            reply.setDataPosition(0);
            reply.readException();
            Bundle result = reply.readBundle(Bitmap.class.getClassLoader());
            Object bitmap = result == null ? null : result.getParcelable("bitmap");
            if (!(bitmap instanceof Bitmap)) throw new IllegalStateException("no bitmap in the binder's answer");
            return (Bitmap) bitmap;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    /** What a Parcelable that writes one Bundle (LensImage, BinderBitmap) writes. */
    private static Bundle bundleOf(Parcelable value) {
        Parcel parcel = Parcel.obtain();
        try {
            value.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            return parcel.readBundle(value.getClass().getClassLoader());
        } finally {
            parcel.recycle();
        }
    }

    // ---- provider serving the one cached image --------------------------------------------------------------

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) return true;
        try {
            ProviderInfo info = context.getPackageManager().getProviderInfo(new ComponentName(context, PhotosLens.class), 0);
            authority = info.authority.split(";")[0];
        } catch (Throwable t) {
            authority = null;
        }
        return true;
    }

    private File file() {
        return new File(new File(getContext().getCacheDir(), "jigar-lens"), FILE);
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws java.io.FileNotFoundException {
        return ParcelFileDescriptor.open(file(), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        String[] columns = projection != null ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(columns);
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) row[i] = FILE;
            else if (OpenableColumns.SIZE.equals(columns[i])) row[i] = file().length();
        }
        cursor.addRow(row);
        return cursor;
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
}
