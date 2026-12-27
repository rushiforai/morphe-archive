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
            a.getWindow().setBackgroundDrawable(new ColorDrawable(0xff000000));
            if (Build.VERSION.SDK_INT >= 29 && !react) root.setForceDarkAllowed(false);
            int flags = a.getWindow().getDecorView().getSystemUiVisibility();
            a.getWindow().getDecorView().setSystemUiVisibility(flags &
                    ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        }
        boolean automatic = react && Build.VERSION.SDK_INT >= 29 && night;
        Observer o = new Observer(root, vi, dark && !automatic, mini, dark);
        active.put(a, o);
        root.getViewTreeObserver().addOnGlobalLayoutListener(o);
        // The first layout may already contain a live WebView.
        o.run();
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
        private void lightIcons() {
            View decor = root.getRootView();
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller == null) return;
                int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                if ((controller.getSystemBarsAppearance() & mask) != 0)
                    controller.setSystemBarsAppearance(0, mask);
            } else {
                int flags = decor.getSystemUiVisibility();
                if ((flags & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0)
                    decor.setSystemUiVisibility(flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
        final boolean vi, dark, mini, darkControls;
        boolean running = true, queued;
        long last;
        final long start = SystemClock.uptimeMillis();
        final WeakHashMap<WebView, Long> probes = new WeakHashMap<>();
        Observer(View root, boolean vi, boolean dark, boolean mini, boolean darkControls) {
            this.root = root;
            this.vi = vi;
            this.dark = dark;
            this.mini = mini;
            this.darkControls = darkControls;
        }

        public void onGlobalLayout() {
            if (!running || queued) return;
            queued = true;
            root.removeCallbacks(this);
            long now = SystemClock.uptimeMillis();
            if (now - start < 600 && now - last >= 16) run();
            else root.postDelayed(this, Math.max(0, last + 64 - now));
        }

        public void run() {
            if (!running) return;
            queued = false;
            last = SystemClock.uptimeMillis();
            if (dark) lightIcons();
            apply(root);
            // Probe during startup even if the renderer never requests another layout.
            long age = last - start;
            if (running && !queued) root.postDelayed(this, age < 600 ? 48 : age < 2400 ? 160 : 900);
        }

        private void apply(View view) {
            if (view.getVisibility() != View.VISIBLE || view instanceof EditText) return;
            if (view instanceof WebView) {
                WebView page = (WebView)view;
                Long next = probes.get(page);
                if (next == null || last >= next) {
                    probes.put(page, last + 48);
                    installDocument(page, vi, dark, mini, result -> {
                        if (running && "true".equals(result))
                            probes.put(page, SystemClock.uptimeMillis() + (page.getProgress() < 100 ? 80 : 850));
                    });
                }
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
            if (darkControls && tintSwitch(view)) return;
            if (dark) tint(view, mini);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup)view;
                for (int i = 0; i < group.getChildCount(); i++) apply(group.getChildAt(i));
            }
        }
    }

    private static void installDocument(WebView web, boolean vi, boolean dark, boolean mini,
                                        android.webkit.ValueCallback<String> ready) {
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
            web.evaluateJavascript("(" + script + ")(" + vi + "," + dark + "," + mini + ")", ready);
        } catch (IOException | RuntimeException ignored) { /* detached or already destroyed */ }
    }

    private static boolean neutral(int color) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.alpha(color) >= 180 && Math.max(r, Math.max(g,b)) - Math.min(r, Math.min(g,b)) < 42;
    }

    private static int surface(int color) {
        if (!neutral(color) || Color.red(color) < 198) return color;
        return Color.red(color) >= 252 ? 0xff1b1b1b : 0xff000000;
    }

    // A mini-app may put its native title on top of a WebView or a bitmap.
    // Leave the original ink alone unless a dark surface is known.
    private static boolean darkBehind(View v) {
        while (v != null && v.getId() != android.R.id.content) {
            Drawable bg = v.getBackground();
            if (bg instanceof ColorDrawable) {
                int c = ((ColorDrawable)bg).getColor();
                if (Color.alpha(c) >= 200)
                    return Math.max(Color.red(c), Math.max(Color.green(c), Color.blue(c))) < 120;
            } else if (bg != null) return false;
            v = v.getParent() instanceof View ? (View)v.getParent() : null;
        }
        return false;
    }

    private static final ColorStateList ARROW = ColorStateList.valueOf(0xffefefef);
    private static final ColorStateList TRACK = new ColorStateList(
            new int[][]{{android.R.attr.state_checked}, {}}, new int[]{0xff23865c, 0xff5b5b60});
    private static final ColorStateList THUMB = new ColorStateList(
            new int[][]{{android.R.attr.state_checked}, {}}, new int[]{Color.WHITE, Color.WHITE});

    private static boolean tintSwitch(View view) {
        if (!(view instanceof android.widget.CompoundButton)) return false;
        if (view instanceof android.widget.Switch) {
            if (Build.VERSION.SDK_INT >= 29 && view.isForceDarkAllowed()) view.setForceDarkAllowed(false);
            android.widget.Switch toggle = (android.widget.Switch)view;
            if (toggle.getTrackTintList() != TRACK) toggle.setTrackTintList(TRACK);
            if (toggle.getThumbTintList() != THUMB) toggle.setThumbTintList(THUMB);
            return true;
        }
        // ReactSwitch inherits SwitchCompat. Keep the host's drawable geometry and listeners.
        Class<?> type = view.getClass();
        while (type != null && !type.getSimpleName().equals("SwitchCompat") &&
                !type.getSimpleName().equals("ReactSwitch")) type = type.getSuperclass();
        if (type == null) return false;
        try {
            for (String part : new String[]{"Track", "Thumb"}) {
                ColorStateList colors = part.equals("Track") ? TRACK : THUMB;
                if (type.getMethod("get" + part + "TintList").invoke(view) != colors)
                    type.getMethod("set" + part + "TintList", ColorStateList.class).invoke(view, colors);
            }
            if (Build.VERSION.SDK_INT >= 29 && view.isForceDarkAllowed()) view.setForceDarkAllowed(false);
            return true;
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return false;
        }
    }

    private static void tint(View view, boolean mini) {
        if (view instanceof android.widget.ImageView && view.getId() > 0 && view.getWidth() > 0
                && view.getWidth() <= 52 * view.getResources().getDisplayMetrics().density) {
            try {
                String id = view.getResources().getResourceEntryName(view.getId());
                if (id.matches("(^|.*_)(back|back_btn|back_icon|arrow_left|arrow_right|chevron|iv_back)$")) {
                    android.widget.ImageView icon = (android.widget.ImageView)view;
                    if (icon.getImageTintList() != ARROW) icon.setImageTintList(ARROW);
                }
            } catch (android.content.res.Resources.NotFoundException ignored) {}
        }
        Drawable bg = view.getBackground();
        if (bg != null) tintDrawable(bg, 0);
        if (view instanceof TextView) {
            TextView text = (TextView)view;
            int ink = text.getCurrentTextColor();
            if ((!mini || darkBehind(view)) && text.isEnabled() && neutral(ink) && Color.red(ink) < 145)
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
