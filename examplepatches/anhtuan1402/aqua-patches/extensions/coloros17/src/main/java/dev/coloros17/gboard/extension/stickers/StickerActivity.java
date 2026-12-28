package dev.coloros17.gboard.extension.stickers;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.util.LinkedHashSet;

/** Only mediates the system document picker. All library interaction stays inside the IME. */
public final class StickerActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            if (state.getBoolean("saving")) finish();
            return;
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            try {
                startActivityForResult(new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES)
                        .setType("image/*").putExtra(android.provider.MediaStore.EXTRA_PICK_IMAGES_MAX,
                                Math.min(50, android.provider.MediaStore.getPickImagesMaxLimit())), 42);
                return;
            } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException unavailable) {
                // Some system images ship without a compatible photo picker.
            }
        }
        try {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*")
                    .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true), 42);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, vietnamese() ? "Không có trình chọn ảnh" : "Image picker unavailable",
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private boolean saving;

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putBoolean("saving", saving);
        super.onSaveInstanceState(out);
    }

    private boolean vietnamese() {
        return "vi".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 42 && result == RESULT_OK && data != null) {
            LinkedHashSet<Uri> images = new LinkedHashSet<>();
            if (data.getData() != null) images.add(data.getData());
            ClipData clips = data.getClipData();
            if (clips != null) {
                for (int i = 0; i < clips.getItemCount(); i++) images.add(clips.getItemAt(i).getUri());
            }
            Context app = getApplicationContext();
            String prefix = vietnamese() ? "Đã lưu " : "Saved ";
            // Keep the picker grant only while copying. No persistent media permissions.
            saving = true;
            android.widget.ProgressBar progress = new android.widget.ProgressBar(this);
            int size = StickerTray.dp(this, 48);
            setContentView(progress, new android.widget.FrameLayout.LayoutParams(size, size, android.view.Gravity.CENTER));
            StickerStore.IO.execute(() -> {
                int saved = 0;
                for (Uri image : images) if (StickerStore.add(app, image)) saved++;
                int imported = saved;
                StickerStore.MAIN.post(() -> {
                    if (!isDestroyed() && !isFinishing()) {
                        StickerPanel.pickerDone();
                        finish();
                    }
                    StickerPanel.refresh();
                    if (images.size() != 1 || imported != 1)
                        Toast.makeText(app, prefix + imported + "/" + images.size(), Toast.LENGTH_SHORT).show();
                });
            });
            return;
        }
        StickerPanel.pickerDone();
        finish();
    }
}
