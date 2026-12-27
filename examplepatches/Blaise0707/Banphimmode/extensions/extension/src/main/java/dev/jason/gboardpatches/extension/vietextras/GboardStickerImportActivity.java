package dev.jason.gboardpatches.extension.vietextras;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.util.LinkedHashSet;
import java.util.Set;

/** Adds stickers, either from the image picker or from another app's share sheet. */
public final class GboardStickerImportActivity extends Activity {
    private static final String TAG = "GboardStickers";
    private static final int REQUEST_PICK = 1;
    private static final int MAX_IMAGES = 500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String action = intent == null ? null : intent.getAction();
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action)
                || Intent.ACTION_VIEW.equals(action)) {
            if (savedInstanceState == null) importAll(collect(intent));
            else finish();
            return;
        }
        if (savedInstanceState != null) return; // The picker is already open.
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*")
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(pick, REQUEST_PICK);
        } catch (RuntimeException e) {
            Log.w(TAG, "No image picker", e);
            Toast.makeText(this, "Không mở được trình chọn ảnh", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK || resultCode != RESULT_OK || data == null) {
            finish();
            return;
        }
        importAll(collect(data));
    }

    @SuppressWarnings("deprecation")
    private static Set<Uri> collect(Intent intent) {
        Set<Uri> uris = new LinkedHashSet<>();
        try {
            if (Intent.ACTION_SEND_MULTIPLE.equals(intent.getAction())) {
                java.util.ArrayList<Uri> streams =
                        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (streams != null) uris.addAll(streams);
            } else if (Intent.ACTION_SEND.equals(intent.getAction())) {
                uris.add(intent.getParcelableExtra(Intent.EXTRA_STREAM));
            } else {
                uris.add(intent.getData());
            }
            ClipData clip = intent.getClipData();
            for (int i = 0; clip != null && i < clip.getItemCount(); i++) {
                uris.add(clip.getItemAt(i).getUri());
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Malformed import intent", e);
        }
        uris.remove(null);
        return uris;
    }

    private void importAll(Set<Uri> uris) {
        if (uris.size() != 1) {
            importPictures(uris);
            return;
        }
        Uri only = uris.iterator().next();
        new Thread(() -> {
            boolean pack = BackupScreens.isZip(this, only);
            runOnUiThread(() -> {
                if (pack) BackupScreens.offer(this, only, this::finish);
                else importPictures(uris);
            });
        }, "sticker-look").start();
    }

    private void importPictures(Set<Uri> uris) {
        Context app = getApplicationContext();
        if (uris.size() > 5) {
            Toast.makeText(app, "Đang thêm " + uris.size() + " ảnh, đợi chút",
                    Toast.LENGTH_SHORT).show();
        }
        // Finish only afterwards: the read grants last as long as this activity.
        new Thread(() -> {
            int added = 0;
            int seen = 0;
            for (Uri uri : uris) {
                if (++seen > MAX_IMAGES) break;
                try {
                    StickerStore.add(app, uri);
                    added++;
                } catch (Exception | OutOfMemoryError e) {
                    Log.w(TAG, "Import failed", e);
                }
            }
            int count = added;
            int skipped = Math.max(0, uris.size() - MAX_IMAGES);
            int failed = uris.size() - skipped - added;
            runOnUiThread(() -> {
                String message = "Đã thêm " + count + " sticker"
                        + (failed > 0 ? ", lỗi " + failed + " ảnh" : "")
                        + (skipped > 0 ? ". Mỗi lần tối đa " + MAX_IMAGES + ", còn "
                                + skipped + " ảnh chưa thêm" : "");
                Toast.makeText(app, message, Toast.LENGTH_SHORT).show();
                finish();
            });
        }, "sticker-import").start();
    }
}
