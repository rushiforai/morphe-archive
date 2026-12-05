package app.template.extension.zalo.messages;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

public final class FoldArtworkPicker extends Fragment {
    public static final String IMAGE = "fold_empty_artwork";
    private static final String TAG = "zen_fold_artwork_picker";

    public static void pick(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null) return;
        android.app.FragmentManager manager = activity.getFragmentManager();
        if (!manager.isStateSaved() && manager.findFragmentByTag(TAG) == null) {
            manager.beginTransaction().add(new FoldArtworkPicker(), TAG).commit();
        }
    }

    public static void reset(Context context) {
        setImage(context, null);
    }

    private static void setImage(Context context, String uri) {
        android.content.SharedPreferences preferences = ZenPrefs.of(context);
        String previous = preferences.getString(IMAGE, null);
        preferences.edit().putString(IMAGE, uri).putString(ChatWallpaper.MODE,
            uri == null ? ChatWallpaper.DOODLE : ChatWallpaper.CUSTOM).apply();
        if (previous != null && !previous.equals(uri)) {
            try {
                context.getContentResolver().releasePersistableUriPermission(Uri.parse(previous),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) { }
        }
    }

    static Bitmap decode(Context context, Uri uri) throws java.io.IOException {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri),
            (decoder, info, source) -> {
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                int edge = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                if (edge > 1600) decoder.setTargetSampleSize((edge + 1599) / 1600);
            });
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        try {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1);
        } catch (android.content.ActivityNotFoundException failure) {
            finishPicker();
        }
    }

    @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 1) return;
        Activity activity = getActivity();
        try {
            if (activity != null && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                Uri uri = data.getData();
                Bitmap image = decode(activity, uri);
                image.recycle();
                activity.getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                setImage(activity, uri.toString());
            }
        } catch (java.io.IOException | RuntimeException failure) {
            Toast.makeText(activity, "Không mở được ảnh đã chọn", Toast.LENGTH_SHORT).show();
        } finally {
            finishPicker();
        }
    }

    private void finishPicker() {
        if (getFragmentManager() != null) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
    }
}
