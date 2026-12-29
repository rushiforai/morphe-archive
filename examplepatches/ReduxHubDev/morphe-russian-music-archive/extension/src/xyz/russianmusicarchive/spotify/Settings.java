package xyz.russianmusicarchive.spotify;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Collections;

/** Настройки: строка на странице Spicetify, а без него — долгое нажатие на иконку Spotify. */
public final class Settings {
    static final String AUTO = "auto";
    private static final String NAME = "Русский музыкальный архив";
    private static final String GUIDE = "https://github.com/ReduxHubDev/morphe-russian-music-archive";
    private static final String EXTRA = "xyz.russianmusicarchive.settings";
    private static final int GRAY = 0xFFB3B3B3;
    private static final int MAX_DB = 6;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean asked;

    private Settings() {}

    // Хранение

    private static SharedPreferences store(Context c) {
        return c.getSharedPreferences("russian_music_archive", Context.MODE_PRIVATE);
    }

    static boolean on(Context c) {
        return store(c).getBoolean("on", true);
    }

    static boolean uncensoredOnly(Context c) {
        return store(c).getBoolean("uncensored", false);
    }

    static int db(Context c) {
        return Math.max(-MAX_DB, Math.min(MAX_DB, store(c).getInt("db", 0)));
    }

    static String server(Context c) {
        return store(c).getString("server", AUTO);
    }

    // Входы. Ошибка в них не должна уронить Spotify.

    /** Вставлено в конец страницы Spicetify. */
    public static void addRow(LinearLayout page) {
        try {
            Context c = page.getContext();
            LinearLayout row = row(c, NAME, on(c) ? "Подмена включена" : "Подмена выключена", null);
            row.setOnClickListener(v -> open(c));
            page.addView(row);
        } catch (RuntimeException e) {
            Log.w(Archive.TAG, "строка настроек", e);
        }
    }

    static void install(Context context) {
        try {
            ShortcutManager shortcuts = context.getSystemService(ShortcutManager.class);
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (shortcuts == null || launch == null || !(context instanceof Application)) return;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK).putExtra(EXTRA, true);
            shortcuts.addDynamicShortcuts(Collections.singletonList(new ShortcutInfo.Builder(context, "russian_music_archive")
                    .setShortLabel("Архив").setLongLabel("Настройки архива")
                    .setIcon(Icon.createWithResource(context, context.getApplicationInfo().icon))
                    .setIntent(launch).build()));
            ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) {
                    if (a.getIntent() != null && a.getIntent().getBooleanExtra(EXTRA, false)) {
                        a.getIntent().removeExtra(EXTRA);
                        asked = true;
                    }
                    // Первый экран Spotify может сразу закрыться: ждём тот, который остался.
                    if (asked) MAIN.postDelayed(() -> {
                        if (!asked || a.isFinishing() || a.isDestroyed() || !a.hasWindowFocus()) return;
                        asked = false;
                        open(a);
                    }, 700);
                }
                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        } catch (RuntimeException e) {
            Log.w(Archive.TAG, "ярлык настроек", e);
        }
    }

    // Экран

    private static void open(Context base) {
        // Своя тема: Spotify перекрашивает системные переключатели.
        Context c = new ContextThemeWrapper(base, android.R.style.Theme_Material_NoActionBar);
        Dialog dialog = new Dialog(c, android.R.style.Theme_Material_NoActionBar);
        LinearLayout page = column(c);
        page.setPadding(0, 0, 0, dp(c, 24));

        TextView status = text(c, "", 14, GRAY, false);
        status.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(status);
        Runnable refresh = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                String now = Archive.active() ? "Сейчас играет запись из архива" : "Сейчас играет звук Spotify";
                if (!now.contentEquals(status.getText())) {
                    status.setText(now);
                    status.setTextColor(Archive.active() ? accent() : GRAY);
                }
                MAIN.postDelayed(this, 500);
            }
        };

        toggle(page, "Подменять песни", "Играть записи из архива вместо звука Spotify", on(c), "on");
        toggle(page, "Только без цензуры", "Подменять только песни, проверенные на цензуру", uncensoredOnly(c), "uncensored");

        TextView value = text(c, "", 14, GRAY, false);
        LinearLayout volume = row(c, "Громкость архива", null, value);
        volume.setBackground(null);
        page.addView(volume);
        SeekBar bar = new SeekBar(c);
        bar.setMax(MAX_DB * 2);
        bar.setProgress(db(c) + MAX_DB);
        bar.setProgressTintList(ColorStateList.valueOf(accent()));
        bar.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        bar.setContentDescription("Громкость архива");
        bar.setMinimumHeight(dp(c, 48));
        value.setText(level(db(c)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar b, int progress, boolean user) {
                value.setText(level(progress - MAX_DB));
                if (!user) return;
                store(c).edit().putInt("db", progress - MAX_DB).apply();
                Archive.volumeChanged();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        page.addView(bar);

        TextView server = text(c, "Сервер", 16, Color.WHITE, true);
        server.setPadding(dp(c, 16), dp(c, 20), dp(c, 16), dp(c, 4));
        page.addView(server);
        String[][] servers = {
                {AUTO, "Автоматически", "Выбирает тот, что работает быстрее"},
                {"main", "Основной", "Прямой адрес, лучше для России"},
                {"global", "Глобальный", "Через Cloudflare, нужен за некоторыми VPN"}};
        RadioButton[] marks = new RadioButton[servers.length];
        for (int i = 0; i < servers.length; i++) {
            String id = servers[i][0];
            RadioButton mark = marks[i] = new RadioButton(c);
            mark.setClickable(false);
            mark.setFocusable(false);
            mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            mark.setButtonTintList(checkedTint(GRAY));
            mark.setChecked(id.equals(server(c)));
            LinearLayout row = row(c, servers[i][1], servers[i][2], mark);
            row.setSelected(mark.isChecked());
            row.setOnClickListener(v -> {
                store(c).edit().putString("server", id).apply();
                for (RadioButton m : marks) {
                    m.setChecked(m == mark);
                    ((View) m.getParent()).setSelected(m == mark);
                }
                Archive.settingsChanged();
            });
            page.addView(row);
        }

        LinearLayout guide = row(c, "Гайд и обновления", "Страница патча на GitHub", null);
        guide.setOnClickListener(v -> {
            try {
                c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GUIDE)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException e) {
                Log.w(Archive.TAG, "нет браузера", e);
            }
        });
        page.addView(guide);

        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = new ImageView(c);
        android.content.res.TypedArray icon = dialog.getContext().obtainStyledAttributes(new int[] {android.R.attr.homeAsUpIndicator});
        back.setImageDrawable(icon.getDrawable(0));
        icon.recycle();
        back.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription("Назад");
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, null));
        back.setOnClickListener(v -> dialog.dismiss());
        head.addView(back, new LinearLayout.LayoutParams(dp(c, 48), dp(c, 48)));
        TextView title = text(c, NAME, 16, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setAccessibilityHeading(true);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(new View(c), new LinearLayout.LayoutParams(dp(c, 48), 1));

        ScrollView scroll = new ScrollView(c);
        scroll.addView(page);
        LinearLayout screen = column(c);
        screen.setBackgroundColor(style("background", 0xFF121212));
        screen.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 56)));
        screen.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        screen.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        dialog.setContentView(screen);
        dialog.setTitle(NAME);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(style("background", 0xFF121212)));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
        refresh.run();
    }

    private static void toggle(LinearLayout page, String title, String about, boolean checked, String key) {
        Context c = page.getContext();
        Switch mark = new Switch(c);
        mark.setChecked(checked);
        mark.setClickable(false);
        mark.setFocusable(false);
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        mark.setTrackTintList(checkedTint(0xFF727272));
        mark.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        Row row = row(c, title, about, mark);
        row.say(checked);
        row.setOnClickListener(v -> {
            mark.setChecked(!mark.isChecked());
            row.say(mark.isChecked());
            store(c).edit().putBoolean(key, mark.isChecked()).apply();
            Archive.settingsChanged();
        });
        page.addView(row);
    }

    private static final class Row extends LinearLayout {
        Row(Context c) {
            super(c);
        }

        void say(boolean on) {
            if (android.os.Build.VERSION.SDK_INT >= 30) setStateDescription(on ? "Включено" : "Выключено");
        }
    }

    private static Row row(Context c, String title, String about, View end) {
        Row row = new Row(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(c, 56));
        row.setPadding(dp(c, 16), dp(c, 10), dp(c, 16), dp(c, 10));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22FFFFFF), null, new ColorDrawable(Color.WHITE)));
        LinearLayout labels = column(c);
        labels.addView(text(c, title, 16, Color.WHITE, false));
        if (about != null) {
            TextView small = text(c, about, 14, GRAY, false);
            small.setPadding(0, dp(c, 2), 0, 0);
            labels.addView(small);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (end != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.leftMargin = dp(c, 16);
            row.addView(end, params);
        }
        return row;
    }

    private static LinearLayout column(Context c) {
        LinearLayout column = new LinearLayout(c);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private static TextView text(Context c, String value, int size, int color, boolean bold) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return view;
    }

    private static String level(int db) {
        return db == 0 ? "Как в Spotify" : (db > 0 ? "+" : "−") + Math.abs(db) + " дБ";
    }

    private static ColorStateList checkedTint(int off) {
        return new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}}, new int[] {accent(), off});
    }

    private static int accent() {
        return style("accent", 0xFF1ED760);
    }

    /** Цвет темы Spicetify, если он установлен. */
    private static int style(String name, int fallback) {
        try {
            java.lang.reflect.Method method = Class.forName("app.spicetify.extension.spotify.settings.SpotifyStyle").getDeclaredMethod(name);
            method.setAccessible(true);
            return (int) method.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return fallback;
        }
    }

    private static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }
}
