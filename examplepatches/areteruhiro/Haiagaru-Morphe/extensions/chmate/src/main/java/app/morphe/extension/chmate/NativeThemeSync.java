package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/** Supplies a theme to ChMate's existing loader and lets its native palette cache reload it. */
public final class NativeThemeSync {
    static final String FOLLOW = "themeFollowDevice", BLACK = "themeAmoledBlack";
    private static final String BLACK_DIALOG_EXCLUSION = "themeAmoledPostingDialogExclusionV1";
    private static final String DAY = "themeDeviceDay", NIGHT = "themeDeviceNight";
    private static final String[] BUILTIN = {"day", "night", "ingrs", "gray", "sky", "day3", "night2"};
    private static final String[] NAMES = {"昼", "夜", "Ingress", "グレー", "スカイ", "昼 3", "夜 2"};
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService FILES = Executors.newSingleThreadExecutor();
    private static final WeakHashMap<Activity, String> applied = new WeakHashMap<>();
    private static WeakReference<Activity> foreground = new WeakReference<>(null);
    private static volatile State state;
    private static SharedPreferences prefs;

    private static final class State {
        final android.content.Context app;
        final boolean follow, black;
        final String day, night, blackPath;
        State(android.content.Context app, SharedPreferences prefs) {
            this.app = app;
            follow = prefs.getBoolean(FOLLOW, false);
            black = prefs.getBoolean(BLACK, false);
            day = follow ? resolve(app, prefs.getString(DAY, "day"), "day") : "day";
            night = follow ? resolve(app, prefs.getString(NIGHT, "night"), "night") : "night";
            File palette = black ? file(app) : null;
            blackPath = palette != null && palette.isFile() ? palette.getAbsolutePath() : null;
        }
        String selected(String normal) {
            if (blackPath != null) return blackPath;
            if (!follow) return normal;
            return isNight(app.getResources().getConfiguration().uiMode) ? night : day;
        }
    }

    static boolean isNight(int uiMode) {
        return (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static void initialize(android.content.Context app) {
        if (prefs != null || !supported(app)) return;
        prefs = FeatureSwitches.prefs(app);
        MaterialYouThemes.initialize(app);
        state = new State(app, prefs);
        prefs.registerOnSharedPreferenceChangeListener(Options.LISTENER);
        app.registerComponentCallbacks(new android.content.ComponentCallbacks() {
            @Override public void onConfigurationChanged(Configuration configuration) { refreshSoon(); }
            @Override public void onLowMemory() {}
        });
        if (state.black && (state.blackPath == null || !prefs.getBoolean(BLACK_DIALOG_EXCLUSION, false)))
            prepareBlackPalette(app, prefs);
    }

    private static final class Options {
        static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (settings, key) -> {
            if (key != null && !FOLLOW.equals(key) && !BLACK.equals(key) && !DAY.equals(key) && !NIGHT.equals(key)) return;
            State previous = state;
            if (previous == null) return;
            State next = new State(previous.app, settings);
            state = next;
            if (next.black && (next.blackPath == null || !settings.getBoolean(BLACK_DIALOG_EXCLUSION, false)))
                prepareBlackPalette(next.app, settings);
            refreshSoon();
        };
    }

    private static void prepareBlackPalette(android.content.Context app, SharedPreferences settings) {
        FILES.execute(() -> {
            try {
                writeBlack(app);
                settings.edit().putBoolean(BLACK_DIALOG_EXCLUSION, true).apply();
                state = new State(app, settings);
                refreshSoon();
            } catch (Exception e) {
                android.util.Log.w("Haiagaru", "Cannot prepare AMOLED palette", e);
            }
        });
    }

    public static String selected(String fallback) {
        String material = MaterialYouThemes.selected();
        if (material != null) return material;
        State current = state;
        if (current == null) return fallback;
        // ChMate uses the same preference palette for the posting window.
        // Keep that screen on its native palette even while the surrounding UI
        // uses the AMOLED palette.
        if (current.blackPath != null && postingThemeLookup()) return fallback;
        return current.selected(fallback);
    }

    private static boolean postingThemeLookup() {
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String name = frame.getClassName();
            if (name.equals("jp.syoboi.a2chMate.activity.ResEditActivity")
                    || name.startsWith("jp.syoboi.a2chMate.activity.ResEditActivity$")) return true;
        }
        return false;
    }

    private static boolean postingActivity(Activity activity) {
        return activity != null && activity.getClass().getName().startsWith("jp.syoboi.a2chMate.activity.ResEditActivity");
    }

    static void created(Activity activity) {
        if (state == null) return;
        if (postingActivity(activity)) {
            applied.remove(activity);
            return;
        }
        applied.put(activity, selected(""));
        blackBars(activity);
        MaterialYouAppearance.window(activity);
    }

    static void paused(Activity activity) {
        if (foreground.get() == activity) foreground = new WeakReference<>(null);
    }

    static void resumed(Activity activity) {
        if (state == null) return;
        foreground = new WeakReference<>(activity);
        if (postingActivity(activity)) return;
        refreshSoon();
    }

    static void materialPaletteChanged() { refreshSoon(); }

    private static void refreshSoon() {
        MAIN.removeCallbacks(REFRESH);
        MAIN.postDelayed(REFRESH, 160);
    }

    private static final Runnable REFRESH = () -> {
        Activity activity = foreground.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (postingActivity(activity)) return;
        String previous = applied.get(activity);
        String current = selected("");
        if (previous != null && !previous.equals(current)) {
            applied.put(activity, current);
            activity.recreate();
        } else {
            blackBars(activity);
            MaterialYouAppearance.window(activity);
        }
    };

    private static void blackBars(Activity activity) {
        State current = state;
        if (MaterialYouThemes.selected() != null || current == null || current.blackPath == null || postingActivity(activity)) return;
        Window window = activity.getWindow();
        window.setBackgroundDrawableResource(android.R.color.black);
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(decor.getSystemUiVisibility()
                & ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
    }

    static boolean supported(android.content.Context context) {
        String version = RuntimeVersion.get(context);
        return "0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                || "0.8.10.242 dev".equals(version);
    }

    static void addControls(Activity activity, LinearLayout options, LiveSettings live) {
        SharedPreferences settings = FeatureSwitches.prefs(activity);
        android.widget.Switch follow = Haiagaru.addSwitch(options, activity,
                "テーマを端末のライト／ダーク設定と同期", settings.getBoolean(FOLLOW, false));
        follow.setTag(SettingLinkEntry.KEY_TAG, FOLLOW);
        live.toggle(follow, FOLLOW);
        for (boolean night : new boolean[]{false,true}) {
            Button button = new Button(activity);
            String key = night ? NIGHT : DAY;
            Runnable label = () -> button.setText((night ? "夜用テーマ" : "昼用テーマ")
                    + "　" + name(settings.getString(key, night ? "night" : "day")));
            label.run();
            button.setOnClickListener(view -> choose(activity, key, label));
            options.addView(button);
        }
        android.widget.Switch black = Haiagaru.addSwitch(options, activity,
                "ツールバーなどのUIをAMOLEDブラックにする", settings.getBoolean(BLACK, false));
        black.setTag(SettingLinkEntry.KEY_TAG, BLACK);
        black.setOnCheckedChangeListener((button, on) -> {
            if (!on) {
                settings.edit().putBoolean(BLACK, false).apply();
                return;
            }
            black.setEnabled(false);
            FILES.execute(() -> {
                try {
                    writeBlack(activity.getApplicationContext());
                    settings.edit().putBoolean(BLACK, true).putBoolean(BLACK_DIALOG_EXCLUSION, true).apply();
                } catch (Exception e) {
                    activity.runOnUiThread(() -> {
                        black.setChecked(false);
                        Toast.makeText(activity,"AMOLEDテーマを準備できませんでした",Toast.LENGTH_LONG).show();
                    });
                } finally {
                    activity.runOnUiThread(() -> black.setEnabled(true));
                }
            });
        });
        android.widget.TextView help = new android.widget.TextView(activity);
        help.setText("端末の外観に応じて、選んだ昼用／夜用テーマに切り替えます。AMOLEDブラックを有効にすると、ツールバー・一覧・スレ本文の背景を黒にします。投稿画面やダイアログは標準テーマの配色を保ちます。両方とも初期オフです。");
        options.addView(help);
    }

    private static void choose(Activity activity, String key, Runnable updated) {
        FILES.execute(() -> {
            ArrayList<String> values = new ArrayList<>(java.util.Arrays.asList(BUILTIN));
            try {
                File theme = new File(HaiagaruSyncSnapshot.externalRoot(activity), "theme").getCanonicalFile();
                for (ImportedThemes.Entry entry : ImportedThemes.list(theme)) {
                    values.add("custom:" + entry.relativePath);
                }
            } catch (IOException e) { android.util.Log.w("Haiagaru", "Cannot list custom themes", e); }
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                SharedPreferences settings = FeatureSwitches.prefs(activity);
                String current = settings.getString(key, NIGHT.equals(key) ? "night" : "day");
                String[] names = new String[values.size()];
                for (int i = 0; i < names.length; i++) names[i] = name(values.get(i));
                new HaiagaruDialog.Builder(activity).setTitle(NIGHT.equals(key) ? "夜用テーマ" : "昼用テーマ")
                        .setSingleChoiceItems(names, values.indexOf(current), (dialog, index) -> {
                            settings.edit().putString(key, values.get(index)).apply();
                            updated.run();
                            dialog.dismiss();
                        }).setNegativeButton(android.R.string.cancel, null).show();
            });
        });
    }

    private static String name(String value) {
        for (int i = 0; i < BUILTIN.length; i++) if (BUILTIN[i].equals(value)) return NAMES[i];
        return value.startsWith("custom:") ? value.substring(7) : value;
    }

    private static String resolve(android.content.Context app, String value, String fallback) {
        for (String name : BUILTIN) if (name.equals(value)) return name;
        if (!value.startsWith("custom:")) return fallback;
        try {
            File root = new File(HaiagaruSyncSnapshot.externalRoot(app), "theme").getCanonicalFile();
            File selected = ThemeImportFiles.child(root, value.substring(7));
            if (ThemeImportFiles.theme(selected.getName()) && selected.isFile()) return selected.getAbsolutePath();
        } catch (IOException | IllegalArgumentException ignored) {
            // Removed and unavailable custom themes fall back to the matching built-in theme.
        }
        return fallback;
    }

    private static File file(android.content.Context app) {
        return new File(app.getFilesDir(), "haiagaru-amoled.night.txt");
    }

    private static void writeBlack(android.content.Context app) throws Exception {
        JSONObject json = new JSONObject();
        for (String key : new String[]{"windowBackgroundColor","actionBarBackgroundColor",
                "listBackgroundColor","listPopupBackgroundColor","resHeaderBackgroundColor","editBackgroundColor",
                "editBackgroundShadowColor","resBodyBackgroundColor","resReplyBackgroundColor"})
            json.put(key, Color.BLACK);
        for (String prefix : new String[]{"toolbar","tabbar","titlebar","listCategory","resCategory"})
            for (String suffix : new String[]{"LightColor","DarkColor","HighlightColor","ShadowColor","TopBorderColor","BottomBorderColor"})
                json.put(prefix + suffix, Color.BLACK);
        for (String key : new String[]{"windowBackground","toolbarBackground","toolbarBackgroundV","titlebarBackground"})
            json.put(key, "");
        android.util.AtomicFile file = new android.util.AtomicFile(file(app));
        FileOutputStream out = file.startWrite();
        try {
            out.write(json.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
        } catch (IOException e) {
            file.failWrite(out);
            throw e;
        }
    }

    private NativeThemeSync() {}
}
