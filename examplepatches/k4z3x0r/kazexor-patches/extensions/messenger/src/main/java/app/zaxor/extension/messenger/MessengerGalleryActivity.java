package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

/**
 * Translucent non-exported Activity routing chat gallery picks to the phone's system gallery app.
 */
public final class MessengerGalleryActivity extends Activity {
    private static final int REQ_PICK = 0x5A11;

    private boolean instantFrameMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instantFrameMode = getIntent() != null && getIntent().getBooleanExtra("zaxor_instant_frame", false);
        if (savedInstanceState != null) {
            return;
        }
        Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
        if (instantFrameMode) {
            pick.setType("image/*");
        } else {
            pick.setType("*/*");
            pick.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(pick,
                    MessengerI18n.t("Chọn ảnh hoặc video", "Pick photo or video")), REQ_PICK);
        } catch (Throwable t) {
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (instantFrameMode && uri != null) {
                android.graphics.Bitmap bmp = MessengerMediaAndMenusHelpers.decodeOrientedGalleryBitmap(this, uri);
                if (bmp != null) {
                    MessengerMediaAndMenusHelpers.setPendingInstantBitmap(bmp);
                    android.widget.Toast.makeText(this, MessengerI18n.t(
                            "Đã chọn ảnh thư viện cho Quicksnap — bấm chụp để thay khung hình!",
                            "Gallery photo armed for Quicksnap — tap shutter to send it!"),
                            android.widget.Toast.LENGTH_SHORT).show();
                }
                setResult(RESULT_OK);
                finish();
                return;
            }
            if (uri != null && data.getType() == null) {
                try {
                    String mime = getContentResolver().getType(uri);
                    if (mime != null) data.setDataAndType(uri, mime);
                } catch (Throwable ignored) {}
            }
            data.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            setResult(RESULT_OK, data);
        } else {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}
