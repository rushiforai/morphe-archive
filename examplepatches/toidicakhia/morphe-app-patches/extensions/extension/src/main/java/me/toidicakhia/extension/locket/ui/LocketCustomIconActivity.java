package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.io.InputStream;
import me.toidicakhia.extension.locket.LocketStrings;

public final class LocketCustomIconActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state == null) {
            ShortcutManager manager = getSystemService(ShortcutManager.class);
            if (!manager.isRequestPinShortcutSupported()) {
                fail();
                return;
            }
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), 1);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1 || result != RESULT_OK || data == null || data.getData() == null) {
            finish();
            return;
        }
        Uri uri = data.getData();
        new Thread(() -> {
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    BitmapFactory.decodeStream(input, null, options);
                }
                if (options.outWidth <= 0 || options.outHeight <= 0) throw new IllegalArgumentException();
                options.inSampleSize = 1;
                while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1024) {
                    options.inSampleSize *= 2;
                }
                options.inJustDecodeBounds = false;
                Bitmap source;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    source = BitmapFactory.decodeStream(input, null, options);
                }
                if (source == null) throw new IllegalArgumentException();
                int side = Math.min(source.getWidth(), source.getHeight());
                Bitmap cropped = Bitmap.createBitmap(source, (source.getWidth() - side) / 2,
                        (source.getHeight() - side) / 2, side, side);
                Bitmap icon = Bitmap.createScaledBitmap(cropped, 256, 256, true);
                Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (launch == null) throw new IllegalStateException();
                ShortcutInfo shortcut = new ShortcutInfo.Builder(this, "locket_custom_icon")
                        .setShortLabel("Locket").setIcon(Icon.createWithBitmap(icon))
                        .setIntent(launch).build();
                runOnUiThread(() -> {
                    try {
                        ShortcutManager manager = getSystemService(ShortcutManager.class);
                        manager.updateShortcuts(java.util.Collections.singletonList(shortcut));
                        if (!manager.requestPinShortcut(shortcut, null)) fail();
                        else finish();
                    } catch (RuntimeException error) {
                        fail();
                    }
                });
            } catch (Exception error) {
                runOnUiThread(this::fail);
            }
        }, "locket-custom-icon").start();
    }

    private void fail() {
        Toast.makeText(this, LocketStrings.t("locket.custom_icon_failed"), Toast.LENGTH_LONG).show();
        finish();
    }
}
