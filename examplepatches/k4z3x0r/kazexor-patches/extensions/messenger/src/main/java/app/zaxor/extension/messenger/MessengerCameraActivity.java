package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Translucent non-exported Activity launching the phone's native camera app and returning the capture URI.
 */
public final class MessengerCameraActivity extends Activity {
    private static final int REQ_CAPTURE = 0x5A12;
    private static final String STATE_OUTPUT_URI = "zaxor_camera_output_uri";
    private static final String STATE_FILE_NAME = "zaxor_camera_file_name";
    private Uri outputUri;
    private String outputFileName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            outputUri = savedInstanceState.getParcelable(STATE_OUTPUT_URI);
            outputFileName = savedInstanceState.getString(STATE_FILE_NAME);
            return;
        }
        try {
            File dir = new File(getCacheDir(), "zaxor_camera");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            outputFileName = "IMG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date())
                    + "_" + (System.nanoTime() & 0xFFFFL) + ".jpg";
            outputUri = Uri.parse("content://" + getPackageName() + ".zaxor.camera/" + outputFileName);
            Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cam.putExtra(MediaStore.EXTRA_OUTPUT, outputUri);
            cam.setClipData(ClipData.newRawUri("", outputUri));
            cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(cam, REQ_CAPTURE);
        } catch (Throwable t) {
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (outputUri != null) outState.putParcelable(STATE_OUTPUT_URI, outputUri);
        if (outputFileName != null) outState.putString(STATE_FILE_NAME, outputFileName);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        boolean captured = false;
        if (requestCode == REQ_CAPTURE && resultCode == RESULT_OK && outputUri != null && outputFileName != null) {
            File capturedFile = new File(new File(getCacheDir(), "zaxor_camera"), outputFileName);
            if (capturedFile.isFile() && capturedFile.length() > 0L) {
                captured = true;
                MessengerMediaAndMenusHelpers.setLastCapturedCameraUri(outputUri);
                Intent res = new Intent();
                res.setDataAndType(outputUri, "image/jpeg");
                res.setClipData(ClipData.newRawUri("", outputUri));
                res.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                setResult(RESULT_OK, res);
            }
        }
        if (!captured) {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}
