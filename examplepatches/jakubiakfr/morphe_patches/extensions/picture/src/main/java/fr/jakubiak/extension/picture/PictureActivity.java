package fr.jakubiak.extension.picture;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Asks for a picture from the camera, the gallery or the app's document scanner and leaves it in the
 * cache directory, where the document page picks it up when the app returns to the foreground.
 */
public final class PictureActivity extends Activity {
    private static final String TAG = "PicturePatch";

    private static final String SCANNER = "com.remarkable.mobile.DocumentScannerActivity";

    /** Read by the QML that the patch adds to the document page, numbered from 0 without gaps. */
    private static final String RESULT_PREFIX = "fr_picture_";
    private static final String CAMERA_FILE = "fr_camera.jpg";

    private static final int REQUEST_CAMERA = 1;
    private static final int REQUEST_GALLERY = 2;
    private static final int REQUEST_SCAN = 3;

    /** Long side of a stored photo. Photos are far larger than a page needs. */
    private static final int PHOTO_SIZE = 1400;

    /** Long side of a stored scan, larger to keep small print readable. */
    private static final int SCAN_SIZE = 2000;

    private static final String STATE_WAITING = "waiting";

    /** Whether the camera, gallery or scanner was opened and its result is still to come. */
    private boolean waiting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Recreated while another app is open: only its result is still to come.
        waiting = savedInstanceState != null && savedInstanceState.getBoolean(STATE_WAITING);
        if (waiting) return;

        // A cancelled request must not leave the previous pictures to be inserted again.
        deleteResults();

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Add picture")
                .setItems(new String[]{"Take photo", "Choose from gallery", "Scan documents"}, (dialog, item) -> {
                    if (item == 0) openCamera();
                    else if (item == 1) openGallery();
                    else open(new Intent().setClassName(this, SCANNER), REQUEST_SCAN);
                })
                .setOnCancelListener(dialog -> finish())
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(STATE_WAITING, waiting);
    }

    private void openCamera() {
        file(CAMERA_FILE).delete();
        Uri target = cameraUri();
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                .putExtra(MediaStore.EXTRA_OUTPUT, target)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        // The permission grant follows the clip data, not the extra.
        intent.setClipData(ClipData.newRawUri(null, target));
        open(intent, REQUEST_CAMERA);
    }

    private void openGallery() {
        Intent intent = Build.VERSION.SDK_INT >= 33
                ? new Intent(MediaStore.ACTION_PICK_IMAGES)
                : new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE);
        open(intent.setType("image/*"), REQUEST_GALLERY);
    }

    private void open(Intent intent, int request) {
        try {
            startActivityForResult(intent, request);
            waiting = true;
        } catch (RuntimeException e) {
            fail(e);
            finish();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        Uri source;
        if (request == REQUEST_CAMERA) {
            source = cameraUri();
        } else if (data == null) {
            source = null;
        } else if (request == REQUEST_SCAN) {
            // The scanner returns all pages as one PDF.
            String path = data.getStringExtra("filepath");
            source = path == null ? null : Uri.parse(path);
        } else {
            source = data.getData();
        }
        if (result != RESULT_OK || source == null) {
            file(CAMERA_FILE).delete();
            finish();
            return;
        }
        // Finishing only afterwards guarantees the files exist when the document page looks for them.
        new Thread(() -> {
            try {
                if (request == REQUEST_SCAN) storeScan(source);
                else storePhoto(source);
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                // Some of the pages would look like a complete scan.
                deleteResults();
                runOnUiThread(() -> fail(e));
            }
            file(CAMERA_FILE).delete();
            runOnUiThread(this::finish);
        }).start();
    }

    /** Scales the picture down, applies its orientation and writes it as an opaque JPEG. */
    private void storePhoto(Uri source) throws IOException {
        Bitmap picture = ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(getContentResolver(), source),
                (decoder, info, unused) -> {
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    int width = info.getSize().getWidth();
                    int height = info.getSize().getHeight();
                    float scale = (float) PHOTO_SIZE / Math.max(width, height);
                    if (scale < 1) {
                        decoder.setTargetSize(
                                Math.max(1, Math.round(width * scale)),
                                Math.max(1, Math.round(height * scale)));
                    }
                });

        Bitmap opaque = Bitmap.createBitmap(picture.getWidth(), picture.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(opaque);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(picture, 0, 0, null);

        store(opaque, 0);
    }

    /** Draws every page of the scan on white. */
    private void storeScan(Uri scan) throws IOException {
        try (ParcelFileDescriptor file = getContentResolver().openFileDescriptor(scan, "r")) {
            if (file == null) throw new IOException("Could not open the scan");
            try (PdfRenderer pdf = new PdfRenderer(file)) {
                for (int index = 0; index < pdf.getPageCount(); index++) {
                    try (PdfRenderer.Page page = pdf.openPage(index)) {
                        float scale = (float) SCAN_SIZE / Math.max(page.getWidth(), page.getHeight());
                        Bitmap picture = Bitmap.createBitmap(
                                Math.max(1, Math.round(page.getWidth() * scale)),
                                Math.max(1, Math.round(page.getHeight() * scale)),
                                Bitmap.Config.ARGB_8888);
                        picture.eraseColor(Color.WHITE);
                        page.render(picture, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                        store(picture, index);
                        picture.recycle();
                    }
                }
            }
        }
    }

    private void store(Bitmap picture, int index) throws IOException {
        try (OutputStream out = new FileOutputStream(file(RESULT_PREFIX + index + ".jpg"))) {
            if (!picture.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                throw new IOException("Could not encode the picture");
            }
        }
    }

    private void deleteResults() {
        File[] results = getCacheDir().listFiles((directory, name) -> name.startsWith(RESULT_PREFIX));
        if (results != null) {
            for (File result : results) result.delete();
        }
    }

    private File file(String name) {
        return new File(getCacheDir(), name);
    }

    /** The app's own file provider already shares its cache directory under the name "share". */
    private Uri cameraUri() {
        return Uri.parse("content://" + getPackageName() + ".provider/share/" + CAMERA_FILE);
    }

    private void fail(Throwable error) {
        Log.e(TAG, "Adding a picture failed", error);
        Toast.makeText(this, "Could not add the picture", Toast.LENGTH_LONG).show();
    }
}
