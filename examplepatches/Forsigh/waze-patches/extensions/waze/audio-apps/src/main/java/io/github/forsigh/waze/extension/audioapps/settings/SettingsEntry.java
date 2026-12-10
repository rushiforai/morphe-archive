package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.forsigh.waze.extension.audioapps.Brand;

/**
 * The "Forsigh Patches" entry of Waze 5.29's settings page, right below Voice & sound.
 *
 * <p>The entry is one of Waze's own settings nodes (built by {@link #newPage}), so Waze draws it in
 * its own style, language-independent position and theme, and it scrolls with the list like every
 * other row. Its tap is replaced in {@link #decorate} so it opens the panel instead of an empty page.
 */
public final class SettingsEntry {

    private static final String TAG = "ForsighEntry";
    /** The node id Waze tags the entry's view with. */
    static final String ENTRY_ID = "forsigh_patches";
    private static final String MAIN_PAGE_ID = "settings_main";
    private static final String VOICE_ID = "voice";
    private static final String PANEL =
            "io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity";

    private static Drawable icon;

    private SettingsEntry() {
    }

    /**
     * Builds Waze's settings page entry (id, title, icon, rows): a row with an icon, like Voice &
     * sound. A null icon draws none. Body written by the patch.
     */
    private static Object newPage(String id, String title, Drawable icon, List<?> rows) {
        throw new UnsupportedOperationException();
    }

    /** A settings node's id, null for anything else. Body written by the patch. */
    private static String nodeId(Object node) {
        return null;
    }

    /**
     * Settings group hook: Waze is building a page or section from its rows. On the main page the
     * entry goes right after Voice & sound. Returns the list to use; never throws.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List children(String pageId, List rows) {
        if (!MAIN_PAGE_ID.equals(pageId) || rows == null) {
            return rows;
        }
        try {
            List result = new ArrayList(rows);
            int at = -1;
            for (int i = 0; i < result.size(); i++) {
                String id = nodeId(result.get(i));
                if (ENTRY_ID.equals(id)) {
                    return rows; // already there
                }
                if (VOICE_ID.equals(id)) {
                    at = i + 1;
                }
            }
            if (at < 0) {
                // 5.29 splits Voice & sound into its own page, so its id never appears among the main
                // page's children. Index 3 is where the row reads naturally (after the first rows);
                // log at debug, because otherwise every settings build prints a warning.
                at = Math.min(3, result.size());
                Log.d(TAG, "Voice & sound is a sibling page on this build; entry goes at " + at);
            }
            Context context = ForsighSettings.appContext();
            result.add(at, newPage(ENTRY_ID, Brand.NAME, context == null ? null : icon(context),
                    Collections.emptyList()));
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "Could not add the settings entry", t);
            return rows;
        }
    }

    /** Settings row view hook: Waze tags each row view with its node id; ours opens the panel. */
    public static void decorate(View view) {
        if (view == null || !ENTRY_ID.equals(view.getTag())) {
            return;
        }
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(v);
            }
        });
    }

    private static void open(View row) {
        try {
            Context context = row.getContext();
            Intent intent = new Intent();
            if (context instanceof Activity) {
                // The panel paints itself with the colours of the row it was opened from.
                View list = row.getParent() instanceof View ? (View) row.getParent() : null;
                intent = Brand.carry(intent, Brand.paletteFor((Activity) context, list, row, firstText(row)));
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            intent.setClassName(context, PANEL);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Could not open the panel", t);
        }
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = firstText(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** The avatar cut to a disc, sized like the Voice & sound icon beside it. */
    private static synchronized Drawable icon(Context context) {
        if (icon != null) {
            return icon;
        }
        try {
            Bitmap avatar = Brand.avatar(context);
            if (avatar == null) {
                return null;
            }
            android.content.res.Resources res = context.getResources();
            int reference = res.getIdentifier("setting_icon_sound", "drawable", context.getPackageName());
            int size = reference != 0 ? res.getDrawable(reference, context.getTheme()).getIntrinsicWidth() : 0;
            if (size <= 0) {
                size = Math.round(36 * res.getDisplayMetrics().density);
            }
            Bitmap scaled = Bitmap.createScaledBitmap(avatar, size, size, true);
            Bitmap disc = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            new Canvas(disc).drawCircle(size / 2f, size / 2f, size / 2f, paint);
            icon = new BitmapDrawable(res, disc);
            return icon;
        } catch (Throwable t) {
            Log.w(TAG, "Entry icon unavailable", t);
            return null;
        }
    }
}
