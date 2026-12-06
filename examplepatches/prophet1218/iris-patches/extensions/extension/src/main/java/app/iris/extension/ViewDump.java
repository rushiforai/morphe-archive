package app.iris.extension;

import android.app.Activity;
import android.content.ContentValues;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Writes the screen's view tree to Download/iris_instagram_views.txt, so the patch can be tuned
 * to how this Instagram version builds its screen.
 */
final class ViewDump {
    private ViewDump() {}

    static void write(Activity a, View root, String extra) {
        write(a, root, extra, "iris_instagram_views.txt");
    }

    static void write(Activity a, View root, String extra, String fileName) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Iris glass view dump\n").append(extra).append("\n\n");
            walk(a.getResources(), root, 0, sb);
            if (Build.VERSION.SDK_INT < 29) return;
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            v.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/");
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return;
            try (OutputStream os = a.getContentResolver().openOutputStream(uri)) {
                if (os != null) os.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void walk(Resources res, View v, int depth, StringBuilder sb) {
        if (depth > 60) return;
        for (int i = 0; i < depth; i++) sb.append("  ");
        sb.append(v.getClass().getName());
        int id = v.getId();
        if (id != View.NO_ID) {
            try { sb.append(" #").append(res.getResourceEntryName(id)); } catch (Throwable t) { sb.append(" #").append(id); }
        }
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        sb.append(" [").append(loc[0]).append(',').append(loc[1]).append(' ')
            .append(v.getWidth()).append('x').append(v.getHeight()).append(']');
        if (v.getVisibility() != View.VISIBLE) sb.append(v.getVisibility() == View.GONE ? " GONE" : " INVISIBLE");
        if (v.getAlpha() < 1f) sb.append(" a=").append(v.getAlpha());
        if (v.getTranslationY() != 0f) sb.append(" ty=").append(v.getTranslationY());
        if (v.isSelected()) sb.append(" SELECTED");
        if (v.isClickable()) sb.append(" clickable");
        CharSequence cd = v.getContentDescription();
        if (cd != null) sb.append(" \"").append(cd).append('"');
        sb.append('\n');
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(res, g.getChildAt(i), depth + 1, sb);
        }
    }
}
