package cc.jb.ometv;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Filter {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final String PREFS = "jb_client_filters";
    private static volatile Context context;
    private static WeakReference<Activity> ownerActivity = new WeakReference<>(null);
    private static volatile SharedPreferences preferences;
    private static volatile int selection = 1;
    private static volatile boolean showToasts = true;
    private static long revision;
    private static boolean seen;
    private static long last;
    private static long lastToast;
    private static Toast toast;

    public static synchronized void initialize(Context owner) {
        if (owner instanceof Activity) {
            Activity activity = (Activity) owner;
            ownerActivity = new WeakReference<>(activity);
            if (activity.getIntent().getBooleanExtra("cc.jb.ometv.OPEN_FILTER_SETTINGS", false)) {
                activity.getIntent().removeExtra("cc.jb.ometv.OPEN_FILTER_SETTINGS");
                MAIN.post(() -> show(activity));
            }
        }
        if (context != null) return;
        context = owner.getApplicationContext();
        IO.execute(() -> {
            SharedPreferences loaded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            int saved = loaded.getInt("gender", 1);
            synchronized (Filter.class) {
                preferences = loaded;
                if (revision == 0) {
                    selection = saved >= 0 && saved <= 2 ? saved : 1;
                    showToasts = loaded.getBoolean("skip_toasts", true);
                }
            }
        });
    }

    public static synchronized int decide(int gender, long pair) {
        if (selection == 0) return 0;
        if (gender != 1 && gender != 2) return 2;
        int wanted = selection == 1 ? 2 : 1;
        if (gender == wanted) return 0;
        if (seen && last == pair) return 3;
        seen = true;
        last = pair;
        if (showToasts) feedback(gender == 1 ? "Skipped male match" : "Skipped female match");
        return 1;
    }

    private static void feedback(String text) {
        if (context == null) return;
        MAIN.post(() -> {
            long now = SystemClock.elapsedRealtime();
            if (!showToasts || now - lastToast < 1500) return;
            if (toast != null) toast.cancel();
            toast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
            toast.show();
            lastToast = now;
        });
    }

    private static void save(int gender, boolean notifications) {
        synchronized (Filter.class) {
            selection = gender;
            showToasts = notifications;
            revision++;
            seen = false;
        }
        IO.execute(() -> preferences.edit().putInt("gender", gender)
                .putBoolean("skip_toasts", notifications).apply());
    }

    public static void showCurrent() {
        Activity activity = ownerActivity.get();
        if (activity != null) MAIN.post(() -> show(activity));
    }

    public static void show(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_DayNight);
        dialog.setTitle("Client-side filters");
        Context themed = dialog.getContext();
        LinearLayout body = new LinearLayout(themed);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(themed, 24), dp(themed, 16), dp(themed, 24), dp(themed, 16));
        TextView description = new TextView(themed);
        description.setText("Automatically skip matches using their reported gender.");
        body.addView(description);
        RadioGroup choices = new RadioGroup(themed);
        String[] labels = {"All", "Female", "Male"};
        for (String label : labels) {
            RadioButton choice = new RadioButton(themed);
            choice.setId(View.generateViewId());
            choice.setText(label);
            choice.setMinHeight(dp(themed, 48));
            choices.addView(choice);
        }
        choices.check(choices.getChildAt(selection).getId());
        choices.setOnCheckedChangeListener((group, id) -> {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (group.getChildAt(i).getId() == id) save(i, showToasts);
            }
        });
        body.addView(choices);
        Switch notifications = new Switch(themed);
        notifications.setText("Show skip toasts");
        notifications.setChecked(showToasts);
        notifications.setMinHeight(dp(themed, 48));
        notifications.setOnCheckedChangeListener((button, checked) -> save(selection, checked));
        body.addView(notifications);
        Button close = new Button(themed);
        close.setText("Done");
        close.setOnClickListener(v -> dialog.dismiss());
        body.addView(close);
        dialog.setContentView(body);
        dialog.show();
        dialog.getWindow().setLayout(-1, -2);
    }

    private static int dp(Context owner, int value) {
        return Math.round(value * owner.getResources().getDisplayMetrics().density);
    }
}
