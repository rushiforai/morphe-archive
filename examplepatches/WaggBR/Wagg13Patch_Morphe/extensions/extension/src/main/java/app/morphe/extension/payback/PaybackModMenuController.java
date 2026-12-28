package app.morphe.extension.payback;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import dev.xzyyysh.an0nmods.mod.NativeBridge;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * In-app mod menu overlay for Payback 3 (no system overlay, no app obfuscated-class references).
 *
 * <p>Installed from {@link PaybackModMenuInitProvider}. On the first resumed Activity it loads
 * liban0nmods.so, calls nativeInit() and re-applies the saved toggle/slider state, then attaches a
 * small "MOD" button to the Activity content. Tapping the button opens a dialog listing
 * {@link PaybackModules}. Every native/UI call is guarded: a failure only logs under
 * "PaybackModMenu" and never crashes the game.
 */
public final class PaybackModMenuController implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "PaybackModMenu";
    private static final String PREFS = "payback_modmenu";
    private static final String BUTTON_TAG = "payback_modmenu_button";
    private static final String KEY_ON_PREFIX = "on_";
    private static final String KEY_VAL_PREFIX = "val_";
    private static final String KEY_FPS_X_DP = "fps_x_dp";
    private static final String KEY_FPS_Y_DP = "fps_y_dp";
    private static final int FPS_VIEWER_ID = 20;
    private static final int GOD_MODE_ID = 17;
    private static final int REAPPLY_MAX_ATTEMPTS = 25;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static volatile WeakReference<Activity> foreground = new WeakReference<>(null);
    private static volatile boolean nativeInited = false;
    private static volatile boolean godNativeActive = false;

    private final Handler fpsHandler = new Handler(Looper.getMainLooper());
    private final Set<Integer> reapplyPending = new HashSet<>();
    private int reapplyAttempts;
    private boolean reapplyScheduled;
    private final Runnable reapplyRetry = new Runnable() {
        @Override
        public void run() {
            reapplyScheduled = false;
            Activity activity = foreground.get();
            if (activity == null || !nativeInited) {
                if (!reapplyPending.isEmpty()) {
                    scheduleReapplyRetry();
                }
                return;
            }
            retryPendingReapply(activity);
            if (reapplyPending.isEmpty()) {
                reapplyAttempts = 0;
            } else {
                scheduleReapplyRetry();
            }
        }
    };
    private TextView fpsView;
    private FrameLayout.LayoutParams fpsLp;
    private ViewGroup fpsRoot;
    private Activity fpsActivity;
    private boolean fpsVisible;
    private boolean fpsPositioned;
    private float fpsDownX;
    private float fpsDownY;
    private int fpsStartLeft;
    private int fpsStartTop;
    private boolean fpsDragging;

    private final Runnable fpsTick = new Runnable() {
        @Override
        public void run() {
            if (!fpsVisible) {
                return;
            }
            TextView view = fpsView;
            if (view == null) {
                return;
            }
            float fps = 0f;
            try {
                fps = NativeBridge.INSTANCE.nativeGetFps();
            } catch (Throwable t) {
                fps = 0f;
            }
            view.setText(fps > 0f ? Math.round(fps) + " FPS" : "0 FPS");
            fpsHandler.postDelayed(this, 250L);
        }
    };

    static Activity currentActivity() {
        return foreground.get();
    }

    private PaybackModMenuController() {
    }

    static void install(Application app) {
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }
        try {
            app.registerActivityLifecycleCallbacks(new PaybackModMenuController());
            Log.i(TAG, "overlay controller installed");
        } catch (Throwable t) {
            Log.e(TAG, "install failed", t);
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (activity == null) {
            return;
        }
        foreground = new WeakReference<>(activity);
        try {
            if (!nativeInited && NativeBridge.load()) {
                nativeInited = true;
                NativeBridge.INSTANCE.nativeInit();
                Log.i(TAG, "nativeInit called");
                reapply(activity);
            }
        } catch (Throwable t) {
            Log.e(TAG, "native init failed", t);
        }
        try {
            attach(activity);
        } catch (Throwable t) {
            Log.e(TAG, "overlay attach failed", t);
        }
    }

    private void reapply(Context ctx) {
        reapplyPending.clear();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (PaybackModules.Mod m : PaybackModules.ALL) {
            try {
                if (m.kind == PaybackModules.KIND_TOGGLE) {
                    boolean on = m.locked || prefs.getBoolean(KEY_ON_PREFIX + m.id, false);
                    boolean ok = true;
                    if (on) {
                        ok = NativeBridge.INSTANCE.nativeSetModuleEnabled(m.id, true);
                        if (!ok && !m.locked) {
                            reapplyPending.add(m.id);
                        }
                    }
                    syncGodGuard(m.id, on, ok);
                } else if (m.kind == PaybackModules.KIND_SLIDER) {
                    int value = prefs.getInt(KEY_VAL_PREFIX + m.id, m.def);
                    if (!NativeBridge.INSTANCE.nativeSetModuleValue(m.id, value)) {
                        reapplyPending.add(m.id);
                    }
                } else if (m.kind == PaybackModules.KIND_CUSTOM_MONEY) {
                    boolean on = prefs.getBoolean(KEY_ON_PREFIX + m.id, false);
                    PaybackMoney.setEnabled(on);
                }
            } catch (Throwable t) {
                Log.e(TAG, "reapply module " + m.id, t);
            }
        }
        if (!reapplyPending.isEmpty()) {
            // Native modules like God Mode validate the game context, which is not ready on the
            // first resume; retry until the game initializes instead of silently leaving them off.
            Log.i(TAG, "reapply pending=" + reapplyPending);
            reapplyAttempts = 0;
            scheduleReapplyRetry();
        }
    }

    private void retryPendingReapply(Context ctx) {
        if (reapplyPending.isEmpty()) {
            return;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean changed = false;
        Iterator<Integer> it = reapplyPending.iterator();
        while (it.hasNext()) {
            int id = it.next();
            PaybackModules.Mod m = findModule(id);
            if (m == null) {
                it.remove();
                continue;
            }
            try {
                if (m.kind == PaybackModules.KIND_TOGGLE) {
                    boolean on = m.locked || prefs.getBoolean(KEY_ON_PREFIX + id, false);
                    if (!on) {
                        it.remove();
                        changed = true;
                        syncGodGuard(id, false, false);
                    } else if (NativeBridge.INSTANCE.nativeSetModuleEnabled(id, true)) {
                        it.remove();
                        changed = true;
                        syncGodGuard(id, true, true);
                    }
                } else if (m.kind == PaybackModules.KIND_SLIDER) {
                    int value = prefs.getInt(KEY_VAL_PREFIX + id, m.def);
                    if (NativeBridge.INSTANCE.nativeSetModuleValue(id, value)) {
                        it.remove();
                        changed = true;
                    }
                } else {
                    it.remove();
                    changed = true;
                }
            } catch (Throwable t) {
                Log.e(TAG, "retry module " + id, t);
            }
        }
        if (changed || reapplyPending.isEmpty()) {
            Log.i(TAG, "reapply retry left=" + reapplyPending);
        }
    }

    private void scheduleReapplyRetry() {
        if (reapplyScheduled || reapplyPending.isEmpty() || reapplyAttempts >= REAPPLY_MAX_ATTEMPTS) {
            return;
        }
        long delay = Math.min(500L << Math.min(reapplyAttempts, 3), 4000L);
        reapplyAttempts++;
        reapplyScheduled = true;
        fpsHandler.postDelayed(reapplyRetry, delay);
    }

    private void retryModule(int id) {
        reapplyPending.add(id);
        reapplyAttempts = 0;
        scheduleReapplyRetry();
    }

    private static void syncGodGuard(int id, boolean on, boolean nativeOk) {
        if (id != GOD_MODE_ID) {
            return;
        }
        boolean active = on && nativeOk;
        godNativeActive = active;
        try {
            PaybackGodGuard.setEnabled(active);
        } catch (Throwable t) {
            Log.e(TAG, "god guard sync failed", t);
        }
    }

    private static PaybackModules.Mod findModule(int id) {
        for (PaybackModules.Mod m : PaybackModules.ALL) {
            if (m.id == id) {
                return m;
            }
        }
        return null;
    }

    private void attach(final Activity activity) {
        ViewGroup parent = null;
        View content = activity.findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            parent = (ViewGroup) content;
        } else {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                parent = (ViewGroup) decor;
            }
        }
        if (parent == null) {
            return;
        }
        try {
            attachFps(activity);
        } catch (Throwable t) {
            Log.e(TAG, "fps overlay attach failed", t);
        }
        if (parent.findViewWithTag(BUTTON_TAG) != null) {
            return;
        }

        float density = activity.getResources().getDisplayMetrics().density;
        int pad = dp(density, 12);

        TextView button = new TextView(activity);
        button.setTag(BUTTON_TAG);
        button.setText("MOD");
        button.setTextColor(Color.WHITE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(density, 12), dp(density, 8), dp(density, 12), dp(density, 8));
        button.setClickable(true);
        button.setElevation(dp(density, 8));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.argb(210, 25, 118, 210));
        background.setCornerRadius(dp(density, 20));
        button.setBackground(background);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMenu(activity);
            }
        });

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.END;
        params.setMargins(pad, pad, pad, dp(density, 96));
        parent.addView(button, params);
    }

    /**
     * FPS Viewer (id 20): the native side only counts frames (Dobby hook on vkQueuePresentKHR);
     * the badge itself is drawn by this Java overlay, same as the reference mod's FpsOverlay.
     */
    private void attachFps(final Activity activity) {
        if (activity == null) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        if (fpsView != null && fpsView.getParent() != null && fpsView.getParent() != root) {
            if (fpsView.getParent() instanceof ViewGroup) {
                ((ViewGroup) fpsView.getParent()).removeView(fpsView);
            }
            fpsView = null;
            fpsLp = null;
        }
        fpsActivity = activity;
        if (fpsRoot != root) {
            fpsRoot = root;
            fpsPositioned = false;
        }
        if (fpsView == null) {
            float density = activity.getResources().getDisplayMetrics().density;
            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.RECTANGLE);
            background.setColor(0xD916161A);
            background.setCornerRadius(0f);
            background.setStroke(Math.max(Math.round(density), 1), 0xFF9A9AA0);

            TextView badge = new TextView(activity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    dp(density, 84), dp(density, 28));
            lp.gravity = Gravity.TOP | Gravity.START;
            badge.setLayoutParams(lp);
            badge.setGravity(Gravity.CENTER);
            badge.setText("0 FPS");
            badge.setTextColor(0xFFE6E6E8);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setSingleLine(true);
            badge.setBackground(background);
            badge.setVisibility(View.GONE);
            setupFpsDrag(badge, lp);
            fpsView = badge;
            fpsLp = lp;
            root.addView(badge, lp);
        }
        boolean want = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_ON_PREFIX + FPS_VIEWER_ID, false);
        if (want && nativeInited) {
            showFps();
        } else {
            hideFps();
        }
    }

    private void showFps() {
        if (fpsView == null) {
            return;
        }
        fpsVisible = true;
        fpsPositioned = false;
        ensureFpsPosition();
        fpsView.setVisibility(View.VISIBLE);
        fpsHandler.removeCallbacks(fpsTick);
        fpsTick.run();
    }

    private void hideFps() {
        if (!fpsVisible) {
            return;
        }
        saveFpsPosition();
        fpsHandler.removeCallbacks(fpsTick);
        fpsVisible = false;
        fpsPositioned = false;
        if (fpsView != null) {
            fpsView.setVisibility(View.GONE);
        }
    }

    private void detachFps() {
        hideFps();
        fpsHandler.removeCallbacks(fpsTick);
        if (fpsView != null && fpsView.getParent() instanceof ViewGroup) {
            ((ViewGroup) fpsView.getParent()).removeView(fpsView);
        }
        fpsView = null;
        fpsLp = null;
        fpsRoot = null;
        fpsActivity = null;
        fpsPositioned = false;
    }

    private void ensureFpsPosition() {
        final TextView view = fpsView;
        final FrameLayout.LayoutParams lp = fpsLp;
        final ViewGroup root = fpsRoot;
        if (root == null || view == null || lp == null || fpsPositioned) {
            return;
        }
        if (root.getWidth() <= 0 || root.getHeight() <= 0) {
            root.post(new Runnable() {
                @Override
                public void run() {
                    if (fpsVisible && !fpsPositioned) {
                        ensureFpsPosition();
                    }
                }
            });
            return;
        }
        float density = view.getResources().getDisplayMetrics().density;
        SharedPreferences prefs = view.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int maxLeft = Math.max(root.getWidth() - lp.width, 0);
        int maxTop = Math.max(root.getHeight() - lp.height, 0);
        if (prefs.contains(KEY_FPS_X_DP) && prefs.contains(KEY_FPS_Y_DP)) {
            lp.leftMargin = clamp(Math.round(prefs.getFloat(KEY_FPS_X_DP, 0f) * density), 0, maxLeft);
            lp.topMargin = clamp(Math.round(prefs.getFloat(KEY_FPS_Y_DP, 0f) * density), 0, maxTop);
        } else {
            lp.leftMargin = clamp((root.getWidth() - lp.width) / 2, 0, maxLeft);
            lp.topMargin = clamp(dp(density, 32), 0, maxTop);
        }
        view.setLayoutParams(lp);
        fpsPositioned = true;
    }

    private void saveFpsPosition() {
        TextView view = fpsView;
        FrameLayout.LayoutParams lp = fpsLp;
        if (view == null || lp == null) {
            return;
        }
        float density = view.getResources().getDisplayMetrics().density;
        view.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putFloat(KEY_FPS_X_DP, lp.leftMargin / density)
                .putFloat(KEY_FPS_Y_DP, lp.topMargin / density)
                .apply();
    }

    private void setupFpsDrag(final View view, final FrameLayout.LayoutParams lp) {
        final float threshold = view.getResources().getDisplayMetrics().density * 6f;
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                ViewGroup root = fpsRoot;
                if (root == null) {
                    return false;
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    fpsDownX = event.getRawX();
                    fpsDownY = event.getRawY();
                    fpsStartLeft = lp.leftMargin;
                    fpsStartTop = lp.topMargin;
                    fpsDragging = false;
                    return true;
                }
                if (action == MotionEvent.ACTION_MOVE) {
                    float dx = event.getRawX() - fpsDownX;
                    float dy = event.getRawY() - fpsDownY;
                    if (!fpsDragging && dx * dx + dy * dy > threshold * threshold) {
                        fpsDragging = true;
                    }
                    if (fpsDragging) {
                        int maxLeft = Math.max(root.getWidth() - view.getWidth(), 0);
                        int maxTop = Math.max(root.getHeight() - view.getHeight(), 0);
                        lp.leftMargin = clamp(fpsStartLeft + (int) dx, 0, maxLeft);
                        lp.topMargin = clamp(fpsStartTop + (int) dy, 0, maxTop);
                        view.setLayoutParams(lp);
                    }
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (fpsDragging && action == MotionEvent.ACTION_UP) {
                        saveFpsPosition();
                    }
                    fpsDragging = false;
                    return true;
                }
                return false;
            }
        });
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }

    private void showMenu(Activity activity) {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            ScrollView scroll = new ScrollView(activity);
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setPadding(dp(activity.getResources().getDisplayMetrics().density, 12), 0, 0, 0);
            scroll.addView(column);

            String currentCategory = null;
            final Button[] clearWantedHolder = new Button[1];
            for (PaybackModules.Mod m : PaybackModules.ALL) {
                if (!m.category.equals(currentCategory)) {
                    currentCategory = m.category;
                    TextView header = new TextView(activity);
                    header.setText(currentCategory);
                    header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    header.setTypeface(Typeface.DEFAULT_BOLD);
                    header.setPadding(0, dp(activity.getResources().getDisplayMetrics().density, 12), 0,
                            dp(activity.getResources().getDisplayMetrics().density, 4));
                    column.addView(header);
                }
                View row = null;
                if (m.kind == PaybackModules.KIND_TOGGLE || m.kind == PaybackModules.KIND_CUSTOM_MONEY) {
                    row = buildToggle(activity, prefs, m);
                } else if (m.kind == PaybackModules.KIND_SLIDER) {
                    row = buildSlider(activity, prefs, m);
                } else if (m.kind == PaybackModules.KIND_BUTTON) {
                    row = buildButton(activity, m);
                } else if (m.kind == PaybackModules.KIND_CLEAR_WANTED) {
                    row = buildWantedButton(activity, m, clearWantedHolder);
                }
                if (row != null) {
                    column.addView(row);
                }
            }

            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle("Payback 3 mod menu by WAGG13")
                    .setView(scroll)
                    .setNegativeButton("Close", null)
                    .show();
            final Handler wantedHandler = new Handler(Looper.getMainLooper());
            final Runnable wantedRefresh = new Runnable() {
                @Override
                public void run() {
                    Button b = clearWantedHolder[0];
                    if (b != null) {
                        try {
                            int lvl = PaybackPolice.getWantedLevel();
                            b.setEnabled(lvl > 0);
                            b.setText(lvl > 0 ? b.getTag() + " (\u2605" + lvl + ")" : String.valueOf(b.getTag()));
                        } catch (Throwable t) {
                            b.setEnabled(false);
                        }
                    }
                    wantedHandler.postDelayed(this, 500L);
                }
            };
            wantedHandler.post(wantedRefresh);
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    wantedHandler.removeCallbacks(wantedRefresh);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "open menu failed", t);
        }
    }

    private View buildToggle(Context ctx, final SharedPreferences prefs, final PaybackModules.Mod m) {
        CheckBox cb = new CheckBox(ctx);
        cb.setText(m.name);
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        boolean on = m.locked || prefs.getBoolean(KEY_ON_PREFIX + m.id, false);
        cb.setChecked(on);
        if (m.locked) {
            cb.setEnabled(false);
        } else {
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    prefs.edit().putBoolean(KEY_ON_PREFIX + m.id, isChecked).apply();
                    try {
                        if (m.kind == PaybackModules.KIND_CUSTOM_MONEY) {
                            PaybackMoney.setEnabled(isChecked);
                            Log.i(TAG, "unlimited money " + isChecked);
                        } else {
                            boolean ok = NativeBridge.INSTANCE.nativeSetModuleEnabled(m.id, isChecked);
                            Log.i(TAG, "toggle " + m.id + "=" + isChecked + " -> " + ok);
                            syncGodGuard(m.id, isChecked, ok);
                            if (!isChecked) {
                                reapplyPending.remove(m.id);
                            } else if (ok) {
                                reapplyPending.remove(m.id);
                            } else if (!m.locked) {
                                retryModule(m.id);
                            }
                            if (m.id == FPS_VIEWER_ID) {
                                if (isChecked) {
                                    showFps();
                                } else {
                                    hideFps();
                                }
                            }
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "toggle module " + m.id, t);
                    }
                }
            });
        }
        return cb;
    }

    private View buildSlider(Context ctx, final SharedPreferences prefs, final PaybackModules.Mod m) {
        float density = ctx.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(density, 4), 0, dp(density, 4));

        final TextView label = new TextView(ctx);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        int initial = prefs.getInt(KEY_VAL_PREFIX + m.id, m.def);
        initial = Math.max(m.min, Math.min(m.max, initial));
        label.setText(m.name + ": " + initial);
        row.addView(label);

        final SeekBar bar = new SeekBar(ctx);
        bar.setMax(Math.max(0, m.max - m.min));
        bar.setProgress(initial - m.min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int value = m.min + progress;
                label.setText(m.name + ": " + value);
                if (fromUser) {
                    prefs.edit().putInt(KEY_VAL_PREFIX + m.id, value).apply();
                    try {
                        boolean ok = NativeBridge.INSTANCE.nativeSetModuleValue(m.id, value);
                        Log.i(TAG, "setValue " + m.id + "=" + value + " -> " + ok);
                        if (!ok) {
                            retryModule(m.id);
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "slider module " + m.id, t);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        row.addView(bar);
        return row;
    }

    private View buildWantedButton(Context ctx, final PaybackModules.Mod m, final Button[] holder) {
        Button b = new Button(ctx);
        b.setAllCaps(false);
        b.setTag(m.name);
        int lvl = 0;
        try {
            lvl = PaybackPolice.getWantedLevel();
        } catch (Throwable t) {
            Log.e(TAG, "getWantedLevel failed", t);
        }
        b.setText(lvl > 0 ? m.name + " (\u2605" + lvl + ")" : m.name);
        b.setEnabled(lvl > 0);
        holder[0] = b;
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    int before = PaybackPolice.getWantedLevel();
                    if (before <= 0) {
                        v.setEnabled(false);
                        return;
                    }
                    boolean ok = PaybackPolice.clearWanted();
                    Log.i(TAG, "clear wanted before=" + before + " -> " + ok);
                    int after = PaybackPolice.getWantedLevel();
                    Button bb = (Button) v;
                    bb.setEnabled(after > 0);
                    bb.setText(after > 0 ? m.name + " (\u2605" + after + ")" : m.name);
                } catch (Throwable t) {
                    Log.e(TAG, "clear wanted failed", t);
                }
            }
        });
        return b;
    }

    private View buildButton(Context ctx, final PaybackModules.Mod m) {
        Button b = new Button(ctx);
        b.setText(m.name);
        b.setAllCaps(false);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // The native God Mode DobbyHook overwrites the first bytes of libpayback3+0x2b109c,
                // which kill_bots/destroy_cars (and maybe other triggers) validate before running.
                // Disable God Mode around the trigger and re-enable it right after.
                boolean wrapGod = godNativeActive;
                if (wrapGod) {
                    try {
                        NativeBridge.INSTANCE.nativeSetModuleEnabled(GOD_MODE_ID, false);
                    } catch (Throwable t) {
                        Log.e(TAG, "god off for trigger failed", t);
                        wrapGod = false;
                    }
                }
                try {
                    boolean ok = NativeBridge.INSTANCE.nativeTriggerModule(m.id);
                    Log.i(TAG, "trigger " + m.id + " -> " + ok);
                } catch (Throwable t) {
                    Log.e(TAG, "button module " + m.id, t);
                }
                if (wrapGod) {
                    try {
                        boolean re = NativeBridge.INSTANCE.nativeSetModuleEnabled(GOD_MODE_ID, true);
                        Log.i(TAG, "godmode reenable after " + m.id + " -> " + re);
                        syncGodGuard(GOD_MODE_ID, true, re);
                        if (!re) {
                            retryModule(GOD_MODE_ID);
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "godmode reenable failed", t);
                        syncGodGuard(GOD_MODE_ID, true, false);
                        retryModule(GOD_MODE_ID);
                    }
                }
            }
        });
        return b;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (activity != null && activity == fpsActivity) {
            try {
                detachFps();
            } catch (Throwable t) {
                Log.e(TAG, "detach fps failed", t);
            }
        }
    }
}
