package app.template.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;

/** The home page's logo and name, when the person has changed either. */
public final class Header {
    private Header() {}

    static String name(SharedPreferences prefs) {
        String own = prefs.getString("header_name", "").trim();
        return own.isEmpty() ? "Firefox" : own;
    }

    /** No name of one's own, or just "Firefox": Firefox's real lettering is used. */
    private static boolean usualName(SharedPreferences prefs) {
        return name(prefs).equalsIgnoreCase("Firefox");
    }

    private static int shift() {
        try {
            return Reflect.app().getSharedPreferences("firefox_mods", 0).getInt("search_offset", 0);
        } catch (Exception e) {
            return 0;
        }
    }

    /** The space above the header: it, the search bar and the shortcuts move together. */
    public static float top() {
        return Math.max(0, 8 + shift());
    }

    /** The space under the header, used up only once there is none left above it. */
    public static float bottom() {
        return Math.max(0, 40 + Math.min(0, shift() + 8));
    }

    /** A picture the theme names, such as Firefox's logo or lettering. */
    static Drawable themed(Context context, String name) {
        int attr = firefox("attr", name);
        if (attr == 0) {
            attr = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        }
        android.util.TypedValue found = new android.util.TypedValue();
        if (attr == 0 || !context.getTheme().resolveAttribute(attr, found, true)
                || found.resourceId == 0) {
            return null;
        }
        return context.getDrawable(found.resourceId);
    }

    /** A number from Firefox's own resource list, the one its code uses. */
    private static int firefox(String kind, String name) {
        try {
            return Class.forName("org.mozilla.fenix.R$" + kind).getField(name).getInt(null);
        } catch (Exception e) {
            return 0;
        }
    }

    /** Called where Firefox draws its wordmark. False leaves Firefox's own in place. */
    public static boolean draw(Object color, Object modifier, Object composer) {
        try {
            Application app = Reflect.app();
            SharedPreferences prefs = app.getSharedPreferences("firefox_mods", 0);
            if (prefs.getBoolean("header_logo", true)
                    && usualName(prefs)
                    && prefs.getInt("header_size", 40) == 40
                    && prefs.getInt("header_round", 0) == 0) {
                return false;
            }
            int text = packed(color, Reflect.night(app) ? 0xFFFBFBFE : 0xFF15141A);
            Compose.view(composer, context -> {
                LinearLayout row = new LinearLayout(context) {
                    /** Rebuilt on the way back from settings. */
                    @Override
                    public void onWindowFocusChanged(boolean focused) {
                        super.onWindowFocusChanged(focused);
                        if (!focused) return;
                        removeAllViews();
                        fill(this, prefs, text);
                    }
                };
                fill(row, prefs, text);
                return row;
            });
            return true;
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not draw the header", e);
            return false;
        }
    }

    /** Compose keeps a color as a long with the usual ARGB number in its upper half. */
    private static int packed(Object color, int usual) throws IllegalAccessException {
        if (color == null) return usual;
        for (Field field : color.getClass().getDeclaredFields()) {
            if (field.getType() != long.class
                    || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            int argb = (int) (field.getLong(color) >>> 32);
            return argb >>> 24 == 0 ? usual : argb;
        }
        return usual;
    }

    private static void fill(LinearLayout row, SharedPreferences prefs, int color) {
        Context context = row.getContext();
        float dp = context.getResources().getDisplayMetrics().density;
        row.setGravity(Gravity.CENTER);
        if (prefs.getBoolean("header_logo", true)) {
            Drawable logo = themed(context, "fenixWordmarkLogo");
            if (logo == null) logo = context.getApplicationInfo().loadIcon(context.getPackageManager());
            ImageView icon = new ImageView(context);
            icon.setImageDrawable(logo);
            int side = (int) (prefs.getInt("header_size", 40) * dp);
            float radius = side * prefs.getInt("header_round", 0) / 100f;
            if (radius > 0) {
                icon.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View v, android.graphics.Outline outline) {
                        outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                    }
                });
                icon.setClipToOutline(true);
            }
            LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(side, side);
            at.rightMargin = (int) (8 * dp);
            row.addView(icon, at);
        }
        if (usualName(prefs)) {
            Drawable lettering = themed(context, "fenixWordmarkText");
            if (lettering != null) {
                ImageView picture = new ImageView(context);
                picture.setImageDrawable(lettering);
                picture.setColorFilter(color);
                picture.setAdjustViewBounds(true);
                // The height Firefox itself gives its lettering.
                int id = firefox("dimen", "wordmark_text_height");
                int high = id != 0 ? context.getResources().getDimensionPixelSize(id)
                        : (int) (28 * dp);
                row.addView(picture, new LinearLayout.LayoutParams(-2, high));
                return;
            }
        }
        TextView name = new TextView(context);
        name.setText(name(prefs));
        name.setTextSize(36);
        name.setTypeface(Font.wordmark(context));
        name.setTextColor(color);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setMaxWidth((int) (240 * dp));
        row.addView(name);
    }
}
