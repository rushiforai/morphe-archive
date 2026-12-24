package com.inc.eleventh.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Chooser Galeri + Kamera bawaan app untuk alur presensi.
 * Request code chooser = 0x4e9 (1257).
 * Hasil dinormalisasi ke extra "bitmap" + request code 0x3e9 (1001).
 */
public final class PresensiPickerHelper {

    private static final String TAG = "PresensiPickerHelper";
    public static final int REQUEST_CHOOSER = 0x4e9;   // 1257
    public static final int REQUEST_LEGACY  = 0x3e9;   // 1001

    public static final int REQUEST_VERIFY = 0x4ea; // 1258

    /**
     * Overload untuk FaceFame: request code berbeda antara registrasi (0x4e9)
     * dan verifikasi (0x4ea) supaya onActivityResult bisa membedakan
     * handleCaptureResult vs handleVerifyResult.
     */
    public static void showPicker(Activity activity, String nip, boolean isRegistration) {
        if (activity == null) return;
        try {
            Intent gallery = new Intent(Intent.ACTION_GET_CONTENT);
            gallery.setType("image/*");
            Intent camera = new Intent();
            camera.setClassName(
                activity,
                "id.rafly.simpatikmobile.Activity.FaceFame.CameraCaptureActivity"
            );
            camera.putExtra("mode", isRegistration ? "capture" : "verify");
            if (nip != null) {
                camera.putExtra("USER_ID", nip);
            }
            Intent chooser = Intent.createChooser(gallery, "Pilih Sumber Foto");
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Parcelable[]{camera});
            int requestCode = isRegistration ? REQUEST_CHOOSER : REQUEST_VERIFY;
            activity.startActivityForResult(chooser, requestCode);
        } catch (Throwable t) {
            Log.e(TAG, "showPicker(String,boolean) failed", t);
        }
    }

    private PresensiPickerHelper() {}

    public static void showPicker(Activity activity) {
        if (activity == null) return;
        try {
            Intent gallery = new Intent(Intent.ACTION_GET_CONTENT);
            gallery.setType("image/*");

            Intent camera = new Intent();
            camera.setClassName(
                    activity,
                    "id.rafly.simpatikmobile.Activity.FaceFame.CameraCaptureActivity"
            );
            camera.putExtra("mode", "presensi");

            Intent chooser = Intent.createChooser(gallery, "Pilih Sumber Foto");
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Parcelable[]{camera});

            activity.startActivityForResult(chooser, REQUEST_CHOOSER);
        } catch (Throwable t) {
            Log.e(TAG, "showPicker failed", t);
        }
    }

    /**
     * Baca gambar dari Uri galeri, scale max 1024px, compress JPEG 70%.
     * @return byte[] JPEG atau null jika gagal
     */
    public static byte[] processGalleryResult(Context context, Intent data) {
        if (context == null || data == null) return null;
        Uri uri = data.getData();
        if (uri == null) return null;

        try {
            InputStream is = context.getContentResolver().openInputStream(uri);
            if (is == null) return null;
            Bitmap bmp = BitmapFactory.decodeStream(is);
            is.close();
            if (bmp == null) return null;

            int w = bmp.getWidth();
            int h = bmp.getHeight();
            final int max = 1024;
            if (w > max || h > max) {
                float scale = Math.min((float) max / w, (float) max / h);
                int nw = Math.round(w * scale);
                int nh = Math.round(h * scale);
                bmp = Bitmap.createScaledBitmap(bmp, nw, nh, true);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            return baos.toByteArray();
        } catch (Throwable t) {
            Log.e(TAG, "processGalleryResult failed", t);
            return null;
        }
    }
}