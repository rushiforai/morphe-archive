package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import cv.nguoiquanli.nqlpatches.extension.tuya.shared.Features;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.TextView;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.WeakHashMap;

/** Observe only device activities. One observer handles both independently selected patches. */
public final class DeviceSettings implements Application.ActivityLifecycleCallbacks {
    private static final DeviceSettings INSTANCE = new DeviceSettings();
    private static boolean registered, labels, theme;
    private static String script;
    private final WeakHashMap<Activity, Observer> active = new WeakHashMap<>();
    private DeviceSettings() {}

    public static void translate(Application app) { labels = true; register(app); }
    public static void theme(Application app) { theme = true; register(app); }
    public static void translate(Activity a) { translate(a.getApplication()); }
    public static void theme(Activity a) { theme(a.getApplication()); }

    private static synchronized void register(Application app) {
        if (!registered) {
            Features.attachBaseContext(app);
            app.registerActivityLifecycleCallbacks(INSTANCE);
            registered = true;
        }
    }

    static boolean device(String name) {
        if (name.startsWith("com.gzl.smart.gzlminiapp.core.view.GZL")
                || name.startsWith("com.gzl.smart.gzlminiapp.core.view.render.ui.GZLContainer"))
            return !name.contains("Privacy") && !name.contains("Loading");
        if (!name.startsWith("com.thingclips.")) return false;
        for (String path : new String[]{".device_detail.", ".device.base.info.", ".device.info.",
                ".device.net.", ".device.restart.", ".device.sharedevice.", ".sharedevice.",
                ".ota.", ".panel.newota.", ".netdiagnosis.panel.", ".timer.ui.activity.",
                ".panel.base.activity.", ".panel.react_native.", ".panel.webview.", ".panel_webview.",
                ".ipc.panelmore.", ".ipc.old.panelmore.", ".device.list.management.panel.",
                ".control.activity.DevMulti", ".light.group.device."})
            if (name.contains(path)) return true;
        return false;
    }

    public void onActivityResumed(Activity a) {
        String name = a.getClass().getName();
        if (!device(name)) return;
        stop(a);
        boolean vi = labels && (OptionsActivity.vietnamese(a) || OptionsActivity.vietnamese(a.getApplication()));
        boolean mini = name.startsWith("com.gzl.");
        boolean night = (a.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        boolean dark = theme && Switches.darkPanels(a)
                && (OptionsActivity.readAppDark(a) || OptionsActivity.readAppDark(a.getApplication())
                    || (mini && night));
        if (!vi && !dark) return;
        View root = a.findViewById(android.R.id.content);
        if (root == null) return;
        boolean react = name.contains("ThingRCTSmartPanel");
        if (dark) {
            a.getWindow().setBackgroundDrawable(new ColorDrawable(0xff101114));
            if (Build.VERSION.SDK_INT >= 29 && !react) root.setForceDarkAllowed(false);
            int flags = a.getWindow().getDecorView().getSystemUiVisibility();
            a.getWindow().getDecorView().setSystemUiVisibility(flags &
                    ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        }
        boolean automatic = react && Build.VERSION.SDK_INT >= 29 && night;
        Observer o = new Observer(root, vi, dark && !automatic, mini);
        active.put(a, o);
        root.getViewTreeObserver().addOnGlobalLayoutListener(o);
        root.post(o);
    }

    private void stop(Activity a) {
        Observer o = active.remove(a);
        if (o == null) return;
        o.running = false;
        o.root.removeCallbacks(o);
        ViewTreeObserver tree = o.root.getViewTreeObserver();
        if (tree.isAlive()) tree.removeOnGlobalLayoutListener(o);
    }

    public void onActivityPaused(Activity a) { stop(a); }
    public void onActivityDestroyed(Activity a) { stop(a); }
    public void onActivityCreated(Activity a, Bundle saved) {}
    public void onActivityStarted(Activity a) {}
    public void onActivityStopped(Activity a) {}
    public void onActivitySaveInstanceState(Activity a, Bundle saved) {}

    private static final class Observer implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        final View root;
        final boolean vi, dark, mini;
        boolean running = true, queued;
        long last, web;
        Observer(View root, boolean vi, boolean dark, boolean mini) {
            this.root = root;
            this.vi = vi;
            this.dark = dark;
            this.mini = mini;
        }

        public void onGlobalLayout() {
            if (!running || queued) return;
            queued = true;
            root.removeCallbacks(this);
            root.postDelayed(this, Math.max(0, last + 160 - SystemClock.uptimeMillis()));
        }

        public void run() {
            if (!running) return;
            queued = false;
            last = SystemClock.uptimeMillis();
            if (root.isShown()) {
                boolean inject = last >= web;
                if (inject) web = last + 1400;
                apply(root, inject);
            }
            // Some downloaded panels repaint or replace their document without an Android layout.
            if (running && !queued) root.postDelayed(this, 1500);
        }

        private void apply(View view, boolean inject) {
            if (view.getVisibility() != View.VISIBLE || view instanceof EditText) return;
            if (view instanceof WebView) {
                if (inject) installDocument((WebView)view, vi, dark, mini);
                return;
            }
            if (vi && view instanceof TextView) {
                TextView text = (TextView)view;
                CharSequence raw = text.getText();
                String translated = raw == null ? null : DeviceLabels.translate(raw.toString());
                if (translated != null && !translated.contentEquals(raw)) {
                    text.setText(translated);
                    if ("Cập nhật phần mềm".equals(translated)) text.setMaxLines(2);
                }
            }
            if (dark) tint(view);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup)view;
                for (int i = 0; i < group.getChildCount(); i++) apply(group.getChildAt(i), inject);
            }
        }
    }

    private static void installDocument(WebView web, boolean vi, boolean dark, boolean mini) {
        try {
            if (!web.getSettings().getJavaScriptEnabled()) return;
            if (script == null) {
                try (InputStream in = web.getContext().getAssets().open("nql-tuya-panel.js");
                     ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                    script = out.toString(StandardCharsets.UTF_8.name());
                }
            }
            web.evaluateJavascript("(" + script + ")(" + vi + "," + dark + "," + mini + ")", null);
        } catch (IOException | RuntimeException ignored) { /* detached or already destroyed */ }
    }

    private static boolean neutral(int color) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.alpha(color) >= 180 && Math.max(r, Math.max(g,b)) - Math.min(r, Math.min(g,b)) < 42;
    }

    private static int surface(int color) {
        if (!neutral(color) || Color.red(color) < 198) return color;
        return Color.red(color) >= 252 ? 0xff212226 : 0xff101114;
    }

    private static void tint(View view) {
        Drawable bg = view.getBackground();
        if (bg != null) tintDrawable(bg, 0);
        if (view instanceof TextView) {
            TextView text = (TextView)view;
            int ink = text.getCurrentTextColor();
            if (text.isEnabled() && neutral(ink) && Color.red(ink) < 145)
                text.setTextColor(Color.red(ink) < 65 ? 0xfff1f2f4 : 0xffbec0c6);
        }
    }

    private static void tintDrawable(Drawable bg, int depth) {
        if (bg == null || depth > 5) return;
        if (bg instanceof ColorDrawable) {
            int c = ((ColorDrawable)bg).getColor();
            if (surface(c) != c) ((ColorDrawable)bg.mutate()).setColor(surface(c));
        } else if (bg instanceof GradientDrawable) {
            GradientDrawable g = (GradientDrawable)bg;
            ColorStateList fill = g.getColor();
            if (fill != null && !fill.isStateful()) {
                int c = fill.getDefaultColor();
                if (surface(c) != c) ((GradientDrawable)g.mutate()).setColor(surface(c));
            } else if (Build.VERSION.SDK_INT >= 29) {
                int[] colors = g.getColors();
                if (colors == null || colors.length < 2) return;
                for (int c : colors) if (surface(c) == c) return;
                for (int i = 0; i < colors.length; i++) colors[i] = surface(colors[i]);
                ((GradientDrawable)g.mutate()).setColors(colors);
            }
        } else if (bg instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable)bg;
            for (int i = 0; i < layers.getNumberOfLayers(); i++)
                if (layers.getId(i) != android.R.id.mask) tintDrawable(layers.getDrawable(i), depth + 1);
        } else if (bg instanceof InsetDrawable) {
            tintDrawable(((InsetDrawable)bg).getDrawable(), depth + 1);
        } else if (bg instanceof StateListDrawable && bg.getCurrent() != bg) {
            tintDrawable(bg.getCurrent(), depth + 1);
        }
    }
}
