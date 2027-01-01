package app.notknownn.extension.smartlauncher;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Locale;

/**
 * Smart Launcher dual light/dark wallpaper mod.
 *
 * Hooks (6.6 build 034 names; 031 used ce0/App/WallpaperSelectorActivity):
 *  - te0.invokeSuspend (before WallpaperManager.getInstance/setBitmap): onApplied(ctx, bitmap, which)
 *  - App.onConfigurationChanged: onConfigurationChanged(ctx, newConfig)  (applies immediately)
 *  - App.onCreate: onProcessStart(ctx)
 *  - WallpaperSelectorActivity.onResume: attachUi(activity)
 *      -> wraps the Compose content in a vertical LinearLayout: elevated card header on top,
 *         Compose content (host, weight 1) below, so the card occupies real layout space instead
 *         of floating over the scrolling list.
 */
public final class DualWallpaper {
    private static final String TAG = "DualWallpaper";
    private static final String PREFS = "mod_dual_wallpaper";
    private static final String KEY_LAST = "last_mode";       // last seen device mode: 0 light, 1 dark
    private static final String KEY_MODE = "which";           // WallpaperManager flag used when set (1 home, 2 lock, 3 both)
    private static final String KEY_LIGHT = "light_saved";
    private static final String KEY_DARK = "dark_saved";
    private static final String KEY_ENABLED = "enabled";      // switch in the Wallpaper screen (default true)
    private static final int ORANGE = 0xFFFF8A00;
    private static final int GRAY = 0xFF9E9E9E;

    private static final String TAGW = "mod_dualpw_wrapper";
    private static final String TAGC = "mod_dualpw_card";
    private static final String TAGT = "mod_dualpw_text";
    private static final String TAGS = "mod_dualpw_sw";
    private static final String TAGR = "mod_dualpw_reload";
    private static final String TAGR_LABEL = "mod_dualpw_reload_text";

    // Reload button under the switch card (raw px, same scale convention as the 150px band).
    private static final int RELOAD_H = 84;
    private static final int RELOAD_GAP = 12;

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static boolean enabled(Context c) {
        return prefs(c).getBoolean(KEY_ENABLED, true);
    }

    private static File slot(Context c, boolean dark) {
        File d = new File(c.getApplicationContext().getFilesDir(), "dual_wallpaper");
        if (!d.exists()) {
            d.mkdirs();
        }
        return new File(d, dark ? "dark.jpg" : "light.jpg");
    }

    private static boolean isNight(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    // ------------------------------------------------------------------ UI

    /** True when the app's current resource locale is any Spanish variant (es, es-ES, es-MX, ...). */
    private static boolean isSpanish(Context c) {
        try {
            android.content.res.Configuration cfg = c.getResources().getConfiguration();
            if (cfg.getLocales() != null && !cfg.getLocales().isEmpty()) {
                Locale l = cfg.getLocales().get(0);
                if (l != null) {
                    return "es".equalsIgnoreCase(l.getLanguage());
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            return "es".equalsIgnoreCase(Locale.getDefault().getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String labelFor(Context c, boolean en) {
        boolean es = isSpanish(c);
        if (!en) {
            return es
                    ? "El fondo seleccionado se aplicará en modo claro y oscuro con normalidad"
                    : "Selected wallpaper will apply in both light and dark mode normally";
        }
        if (es) {
            return "El fondo seleccionado se aplicará solo cuando el dispositivo esté en modo "
                    + (isNight(c) ? "oscuro" : "claro");
        }
        return "Selected wallpaper will apply only when device is on "
                + (isNight(c) ? "dark" : "light") + " mode";
    }

    private static String reloadLabel(Context c) {
        return isSpanish(c) ? "Recargar fondos" : "Reload wallpapers";
    }

    private static void tintSwitch(Switch sw, boolean en) {
        try {
            ColorStateList cs = ColorStateList.valueOf(en ? ORANGE : GRAY);
            sw.setThumbTintList(cs);
            sw.setTrackTintList(cs);
        } catch (Throwable ignored) {
        }
    }

    /** Rounded card background matching the current theme (white in light, dark grey in dark). */
    private static void applyCardBackground(View v, boolean darkMode) {
        try {
            float d = v.getResources().getDisplayMetrics().density;
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(14f * d);
            bg.setColor(darkMode ? 0xFF2B2B2B : 0xFFFFFFFF);
            bg.setStroke(Math.max(1, (int) d), darkMode ? 0xFF3C3C3C : 0xFFEBEBEB);
            v.setBackground(bg);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Wraps the WallpaperSelectorActivity content so the card becomes a real layout header
     * (no longer floating over the scrolling Compose list). Idempotent.
     */
    public static void attachUi(final Activity a) {
        try {
            if (a == null) {
                return;
            }
            View contentView = a.findViewById(android.R.id.content);
            if (!(contentView instanceof ViewGroup)) {
                return;
            }
            final ViewGroup content = (ViewGroup) contentView;
            final boolean darkMode = isNight(a);
            final boolean en = enabled(a);
            final String label = labelFor(a, en);
            final int textColor = en ? ORANGE : GRAY;
            final int pageBg = darkMode ? 0xFF22252A : 0xFFFFFFFF;

            View wrapperExisting = content.findViewWithTag(TAGW);
            if (wrapperExisting != null) {
                wrapperExisting.setBackgroundColor(pageBg);
                TextView tv = (TextView) wrapperExisting.findViewWithTag(TAGT);
                Switch sw = (Switch) wrapperExisting.findViewWithTag(TAGS);
                View card = wrapperExisting.findViewWithTag(TAGC);
                if (sw != null) {
                    sw.setChecked(en);
                    tintSwitch(sw, en);
                }
                if (tv != null) {
                    tv.setText(label);
                    tv.setTextColor(textColor);
                }
                if (card != null) {
                    applyCardBackground(card, darkMode);
                }
                View reload = wrapperExisting.findViewWithTag(TAGR);
                if (reload != null) {
                    applyCardBackground(reload, darkMode);
                }
                TextView reloadTv = (TextView) wrapperExisting.findViewWithTag(TAGR_LABEL);
                if (reloadTv != null) {
                    reloadTv.setText(reloadLabel(a));
                }
                return;
            }
            // drop a legacy bare overlay card if one is still attached
            View legacy = content.findViewWithTag("mod_dualpw_row");
            if (legacy != null) {
                content.removeView(legacy);
            }

            float d = a.getResources().getDisplayMetrics().density;

            LinearLayout card = new LinearLayout(a);
            card.setTag(TAGC);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setElevation(3.5f * d);
            card.setPadding((int) (14 * d), (int) (3 * d), (int) (8 * d), (int) (3 * d));
            applyCardBackground(card, darkMode);

            // long left box: description (wraps up to 2 lines)
            FrameLayout leftBox = new FrameLayout(a);
            final TextView tv = new TextView(a);
            tv.setTag(TAGT);
            tv.setText(label);
            tv.setTextColor(textColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setLineSpacing(0f, 0.85f);
            leftBox.addView(tv, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER_VERTICAL));
            LinearLayout.LayoutParams tlp =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tlp.setMarginEnd((int) (6 * d));
            card.addView(leftBox, tlp);

            // small right box: the switch indicator
            FrameLayout rightBox = new FrameLayout(a);
            final Switch sw = new Switch(a);
            sw.setTag(TAGS);
            sw.setChecked(en);
            tintSwitch(sw, en);
            sw.setScaleX(0.78f);
            sw.setScaleY(0.78f);
            rightBox.addView(sw, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, (int) (22 * d), Gravity.CENTER_VERTICAL));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            card.addView(rightBox, rlp);

            // whole card is clickable: any tap on the card toggles the switch
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    try {
                        sw.toggle();
                    } catch (Throwable ignored) {
                    }
                }
            });

            sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton b, boolean checked) {
                    try {
                        SharedPreferences.Editor ed = prefs(a).edit().putBoolean(KEY_ENABLED, checked);
                        if (checked) {
                            ed.putInt(KEY_LAST, isNight(a) ? 1 : 0);
                        }
                        ed.commit();
                        tv.setText(labelFor(a, checked));
                        tv.setTextColor(checked ? ORANGE : GRAY);
                        tintSwitch(sw, checked);
                        Log.d(TAG, "switch -> " + checked);
                    } catch (Throwable ignored) {
                    }
                }
            });

            // compute the real status bar height (WindowInsets first, dimen fallback)
            int statusBar = 0;
            try {
                android.view.WindowInsets wi = a.getWindow().getDecorView().getRootWindowInsets();
                if (wi != null) {
                    statusBar = wi.getInsets(android.view.WindowInsets.Type.statusBars()).top;
                }
            } catch (Throwable ignored) {
            }
            if (statusBar <= 0) {
                try {
                    int resid = a.getResources().getIdentifier("status_bar_height", "dimen", "android");
                    if (resid > 0) {
                        statusBar = a.getResources().getDimensionPixelSize(resid);
                    }
                } catch (Throwable ignored) {
                }
            }
            Log.d(TAG, "attachUi statusBar=" + statusBar);

            // header band: 150px below the status bar -> Compose content keeps starting at
            // statusBar + 150 (unchanged). The card (80% of the band) is vertically centred
            // between the status bar and the visible app content: move it down by the status
            // bar height (2 * statusBar + bandGap), overlapping only the Compose top padding.
            // The reload button sits below the card (small gap, right aligned); the band grows
            // by gap + button height so the card + button stack stays centred with the same
            // top/bottom margins.
            int bandPx = 150;
            int cardH = (int) (bandPx * 0.8f);
            int bandGap = (bandPx - cardH) / 2;
            int cardTop = statusBar + bandGap + statusBar;
            int reloadH = RELOAD_H;
            int reloadGap = RELOAD_GAP;
            int headerTop = statusBar + bandPx + reloadGap + reloadH;

            FrameLayout wrapper = new FrameLayout(a);
            wrapper.setTag(TAGW);
            wrapper.setBackgroundColor(pageBg);

            FrameLayout host = new FrameLayout(a);
            host.setPadding(0, headerTop, 0, 0);
            while (content.getChildCount() > 0) {
                View ch = content.getChildAt(0);
                content.removeViewAt(0);
                FrameLayout.LayoutParams hlp;
                ViewGroup.LayoutParams old = ch.getLayoutParams();
                if (old != null) {
                    hlp = new FrameLayout.LayoutParams(old.width, old.height);
                } else {
                    hlp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
                }
                host.addView(ch, hlp);
            }
            wrapper.addView(host, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, cardH);
            clp.gravity = Gravity.TOP;
            int side = (int) (18 * d);
            clp.leftMargin = side;
            clp.rightMargin = side;
            clp.topMargin = cardTop;
            wrapper.addView(card, clp);

            // reload button: label + icon inside one rounded box below the card, aligned with
            // the card's right edge. Relaunches the activity so the wallpaper list is fetched
            // again (fresh ViewModel).
            LinearLayout reloadBox = new LinearLayout(a);
            reloadBox.setTag(TAGR);
            reloadBox.setOrientation(LinearLayout.HORIZONTAL);
            reloadBox.setGravity(Gravity.CENTER_VERTICAL);
            reloadBox.setElevation(3.5f * d);
            reloadBox.setClickable(true);
            reloadBox.setFocusable(true);
            reloadBox.setPadding((int) (14 * d), 0, (int) (10 * d), 0);
            applyCardBackground(reloadBox, darkMode);
            TextView reloadTv = new TextView(a);
            reloadTv.setTag(TAGR_LABEL);
            reloadTv.setText(reloadLabel(a));
            reloadTv.setTextColor(ORANGE);
            reloadTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            reloadTv.setSingleLine(true);
            reloadBox.addView(reloadTv, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            ImageView reloadIcon = new ImageView(a);
            reloadIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int iconPx = (int) (22 * d);
            reloadIcon.setImageBitmap(makeReloadIcon(iconPx, ORANGE));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconPx, iconPx);
            ilp.setMarginStart((int) (8 * d));
            reloadBox.addView(reloadIcon, ilp);
            reloadBox.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    reloadActivity(a);
                }
            });
            FrameLayout.LayoutParams rlp2 = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, reloadH);
            rlp2.gravity = Gravity.TOP | Gravity.END;
            rlp2.rightMargin = side;
            rlp2.topMargin = cardTop + cardH + reloadGap;
            wrapper.addView(reloadBox, rlp2);

            content.addView(wrapper, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            Log.d(TAG, "attachUi failed: " + t);
        }
    }

    /** Reload the wallpaper screen: restart the activity so a fresh ViewModel fetches the list again. */
    private static void reloadActivity(Activity a) {
        try {
            Intent i = a.getIntent();
            if (i == null) {
                a.recreate();
                return;
            }
            Log.d(TAG, "reload tapped");
            Intent relaunch = new Intent(i);
            a.startActivity(relaunch);
            try {
                a.overridePendingTransition(0, 0);
            } catch (Throwable ignored) {
            }
            a.finish();
        } catch (Throwable t) {
            Log.d(TAG, "reload failed: " + t);
            try {
                a.recreate();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Draws a circular reload arrow (clockwise arc + arrowhead) as a bitmap icon. */
    private static Bitmap makeReloadIcon(int sizePx, int color) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sizePx * 0.11f);
        p.setStrokeCap(Paint.Cap.ROUND);
        float cx = sizePx / 2f;
        float cy = sizePx / 2f;
        float r = sizePx * 0.32f;
        RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
        float start = 30f;   // degrees, 0 = 3 o'clock, clockwise
        float sweep = 300f;  // gap at the right/top-right for the arrowhead
        cv.drawArc(oval, start, sweep, false, p);
        double endRad = Math.toRadians(start + sweep);
        float ex = cx + r * (float) Math.cos(endRad);
        float ey = cy + r * (float) Math.sin(endRad);
        float tx = (float) -Math.sin(endRad);   // clockwise tangent
        float ty = (float) Math.cos(endRad);
        float nx = (float) Math.cos(endRad);
        float ny = (float) Math.sin(endRad);
        float len = sizePx * 0.22f;
        float half = sizePx * 0.16f;
        Path tri = new Path();
        tri.moveTo(ex + tx * len, ey + ty * len);
        tri.lineTo(ex + nx * half, ey + ny * half);
        tri.lineTo(ex - nx * half, ey - ny * half);
        tri.close();
        p.setStyle(Paint.Style.FILL);
        p.setStrokeCap(Paint.Cap.BUTT);
        cv.drawPath(tri, p);
        return bmp;
    }

    // ------------------------------------------------------------- capture

    /** Called right before the app applies a wallpaper via WallpaperManager.setBitmap. */
    public static void onApplied(final Context c, final Bitmap bmp, final int which) {
        if (c == null || bmp == null) {
            return;
        }
        try {
            if (!enabled(c)) {
                return;
            }
            final boolean dark = isNight(c);
            final Context app = c.getApplicationContext();
            prefs(app).edit().putInt(KEY_LAST, dark ? 1 : 0).commit();
            new Thread(new Runnable() {
                public void run() {
                    try {
                        File f = slot(app, dark);
                        File tmp = new File(f.getAbsolutePath() + ".tmp");
                        FileOutputStream out = new FileOutputStream(tmp);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 95, out);
                        out.flush();
                        out.close();
                        if (f.exists()) {
                            f.delete();
                        }
                        tmp.renameTo(f);
                        prefs(app).edit()
                                .putBoolean(dark ? KEY_DARK : KEY_LIGHT, true)
                                .putInt(KEY_MODE, which)
                                .commit();
                        Log.d(TAG, "captured slot " + (dark ? "dark" : "light") + " bytes=" + f.length());
                    } catch (Throwable t) {
                        Log.d(TAG, "capture failed " + t);
                    }
                }
            }, "DualWallpaperCapture").start();
        } catch (Throwable t) {
            Log.d(TAG, "onApplied failed " + t);
        }
    }

    // ------------------------------------------------------- mode flipping

    /** Called from Application.onConfigurationChanged with the new configuration. */
    public static void onConfigurationChanged(Context c, Configuration cfg) {
        if (c == null || cfg == null) {
            return;
        }
        try {
            boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            handleMode(c, dark);
        } catch (Throwable t) {
            Log.d(TAG, "onConfigurationChanged failed " + t);
        }
    }

    /** Called from Application.onCreate: catch a flip that happened while the process was dead. */
    public static void onProcessStart(Context c) {
        if (c == null) {
            return;
        }
        try {
            handleMode(c, isNight(c));
        } catch (Throwable t) {
            Log.d(TAG, "onProcessStart failed " + t);
        }
    }

    private static void handleMode(Context c, boolean dark) {
        SharedPreferences sp = prefs(c);
        int now = dark ? 1 : 0;
        int last = sp.getInt(KEY_LAST, -1);
        if (last == now) {
            return;
        }
        sp.edit().putInt(KEY_LAST, now).commit();
        if (!sp.getBoolean(KEY_ENABLED, true)) {
            return;
        }
        if (!sp.getBoolean(dark ? KEY_DARK : KEY_LIGHT, false)) {
            return;
        }
        File f = slot(c, dark);
        if (!f.exists()) {
            return;
        }
        int which = sp.getInt(KEY_MODE, WallpaperManager.FLAG_SYSTEM);
        if (which == 0) {
            which = WallpaperManager.FLAG_SYSTEM;
        }
        Log.d(TAG, "mode flip -> " + (dark ? "dark" : "light") + ", applying " + f.getAbsolutePath() + " which=" + which);
        new Thread(new DualWallpaperApply(c.getApplicationContext(), f.getAbsolutePath(), which),
                "DualWallpaper").start();
    }

    static void apply(Context c, String path, int which) {
        try {
            Bitmap bm = BitmapFactory.decodeFile(path);
            if (bm == null) {
                return;
            }
            WallpaperManager wm = WallpaperManager.getInstance(c);
            Rect r = new Rect(0, 0, bm.getWidth(), bm.getHeight());
            int res = wm.setBitmap(bm, r, true, which);
            bm.recycle();
            Log.d(TAG, "apply result=" + res + " which=" + which);
        } catch (Throwable t) {
            Log.d(TAG, "apply failed " + t);
        }
    }
}
