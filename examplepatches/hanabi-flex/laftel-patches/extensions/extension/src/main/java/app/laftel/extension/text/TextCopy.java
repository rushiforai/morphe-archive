package app.laftel.extension.text;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Long press on a React Native text shows its whole text in a dialog, where part of it can be
 * selected and copied, or all of it copied with one button.
 *
 * <p>Laftel's screens are React Native views drawn from Hermes JS. Titles are cut by
 * {@code numberOfLines}, but the native text view still holds the whole string ({@code getText()};
 * RN sets maxLines/ellipsize on a TextView and passes the full Spannable). The app sets no
 * {@code onLongPress} on any text, title, episode row or comment, so a long press there has no
 * meaning in the app.
 *
 * <p>A proxy on the activity's {@link Window.Callback} watches touches without consuming them.
 * When a finger stays still for the long press timeout over a text that {@link TextTargets} accepts,
 * an {@code ACTION_CANCEL} goes to the app first: React Native's root then sends a cancel to JS,
 * so a row that contains the text (an episode row) does not also open on release. The rest of
 * that gesture is swallowed.
 *
 * <p>Two scopes (patch settings): {@link #SCOPE_TARGETED} recognizes the work title, episode titles
 * and comment bodies from the screen layout; {@link #SCOPE_ALL} accepts every text, for when an app
 * update breaks the recognition. Neither acts over the video player.
 * Evidence: docs/analysis/findings/2026-12-17-text-long-press-copy.md.
 */
@SuppressWarnings("unused")
public final class TextCopy {

    /** Must match the patch name in CopyTextPatch.kt. */
    public static final String PATCH_NAME = "Copy text";

    /** Work titles, episode titles and comments only (layout recognition). */
    public static final int SCOPE_TARGETED = 0;
    /** Every text except over the player. */
    public static final int SCOPE_ALL = 1;

    private static final String PREF_ON = "text_copy.on";
    private static final String PREF_SCOPE = "text_copy.scope";
    private static final int ACCENT = 0xFF816BFF;

    private static Boolean available;
    /**
     * Windows that already have the touch watcher, so it is not stacked on every resume. The value
     * is weak: the watcher holds the activity (its callback), which holds the window (the key).
     * The window keeps the watcher alive through its callback proxy.
     */
    private static final Map<Window, WeakReference<Watcher>> watchers = new WeakHashMap<>();
    private static WeakReference<AlertDialog> showing = new WeakReference<>(null);

    private TextCopy() {
    }

    // ---- settings ----

    /** Whether the Copy text patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** The on/off setting. On by default (the patch itself is opt-in). */
    public static boolean isOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_ON, true);
    }

    public static boolean setOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF_ON, on).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(PREF_ON, !on).apply();
            return false;
        }
        return true;
    }

    /** Which texts respond. {@link #SCOPE_TARGETED} by default. */
    public static int getScope() {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? SCOPE_TARGETED : prefs.getInt(PREF_SCOPE, SCOPE_TARGETED);
        return value == SCOPE_ALL ? SCOPE_ALL : SCOPE_TARGETED;
    }

    public static boolean setScope(int scope) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        int old = getScope();
        if (!prefs.edit().putInt(PREF_SCOPE, scope).commit()) {
            prefs.edit().putInt(PREF_SCOPE, old).apply();
            return false;
        }
        return true;
    }

    public static String describeScope(int scope) {
        return scope == SCOPE_ALL ? "모든 텍스트" : "고른 항목";
    }

    // ---- items of the "고른 항목" scope ----

    /** One kind of text the targeted scope recognizes; each can be turned off in patch settings. */
    public static final class Item {
        public final String key;
        /** The screen, as named in the app ("작품 상세"). */
        public final String screen;
        /** The text on that screen ("작품명"). */
        public final String label;

        Item(String key, String screen, String label) {
            this.key = key;
            this.screen = screen;
            this.label = label;
        }
    }

    public static final Item DETAIL_TITLE = new Item("detail.title", "작품 상세", "작품명");
    public static final Item DETAIL_EPISODE = new Item("detail.episode", "작품 상세", "에피소드 제목");
    public static final Item DETAIL_SYNOPSIS = new Item("detail.synopsis", "작품 상세", "에피소드 줄거리");
    public static final Item INFO_SYNOPSIS = new Item("info.synopsis", "작품 정보", "줄거리");
    public static final Item INFO_CAST = new Item("info.cast", "작품 정보", "성우 정보");
    public static final Item INFO_STAFF = new Item("info.staff", "작품 정보", "제작 정보");
    public static final Item PLAYER_TITLE = new Item("player.title", "세로 플레이어", "작품명·에피소드 제목");
    public static final Item PLAYER_EPISODE = new Item("player.episode", "세로 플레이어", "에피소드 목록 제목");
    public static final Item PLAYER_SYNOPSIS = new Item("player.synopsis", "세로 플레이어", "에피소드 줄거리");
    public static final Item PLAYER_COMMENT = new Item("player.comment", "세로 플레이어", "댓글 미리보기");
    public static final Item COMMENT = new Item("comment", "댓글 창", "댓글");
    public static final Item TALK_POST = new Item("talk.post", "신작톡", "글 본문");
    public static final Item TALK_COMMENT = new Item("talk.comment", "신작톡", "글의 댓글");

    /** In the order the settings list them. */
    public static final Item[] ITEMS = {
            DETAIL_TITLE, DETAIL_EPISODE, DETAIL_SYNOPSIS,
            INFO_SYNOPSIS, INFO_CAST, INFO_STAFF,
            PLAYER_TITLE, PLAYER_EPISODE, PLAYER_SYNOPSIS, PLAYER_COMMENT,
            COMMENT, TALK_POST, TALK_COMMENT,
    };

    private static final String PREF_ITEM = "text_copy.item.";

    /** Whether the item is on. All are on by default. */
    public static boolean isItemOn(Item item) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_ITEM + item.key, true);
    }

    /** Saves all item settings at once (index = index in {@link #ITEMS}). */
    public static boolean setItemsOn(boolean[] on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null || on.length != ITEMS.length) return false;
        boolean[] old = new boolean[ITEMS.length];
        SharedPreferences.Editor editor = prefs.edit();
        for (int i = 0; i < ITEMS.length; i++) {
            old[i] = isItemOn(ITEMS[i]);
            editor.putBoolean(PREF_ITEM + ITEMS[i].key, on[i]);
        }
        if (!editor.commit()) {
            SharedPreferences.Editor undo = prefs.edit();
            for (int i = 0; i < ITEMS.length; i++) undo.putBoolean(PREF_ITEM + ITEMS[i].key, old[i]);
            undo.apply();
            return false;
        }
        return true;
    }

    public static int countItemsOn() {
        int count = 0;
        for (Item item : ITEMS) if (isItemOn(item)) count++;
        return count;
    }

    public static String scopeSummary(int scope) {
        if (scope == SCOPE_ALL) {
            return "플레이어 화면을 뺀 모든 글자에서 동작합니다. 버튼이나 탭 이름을 길게 눌러도 창이 열립니다.";
        }
        return "'항목 선택'에서 고른 화면의 항목에서만 동작합니다. 화면 구성으로 대상을 찾으므로 라프텔이 "
                + "업데이트되면 일부가 동작하지 않을 수 있습니다. 그때는 '모든 텍스트'로 바꿔 주세요.";
    }

    // ---- touch watcher ----

    /** Called by ActivityTracker on every activity resume. */
    public static void onActivityResumed(Activity activity) {
        try {
            if (!isAvailable()) return;
            Window window = activity.getWindow();
            if (window == null) return;
            WeakReference<Watcher> installed = watchers.get(window);
            if (installed != null && installed.get() != null) return;
            Window.Callback current = window.getCallback();
            if (current == null) return;
            Watcher watcher = new Watcher(current, window, activity);
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, watcher);
            window.setCallback(proxy);
            // Sentry wraps the callback on resume and later restores what it found (this proxy),
            // so the watcher stays in the chain; it is installed once per window.
            watchers.put(window, new WeakReference<>(watcher));
            Utils.logDebug("Copy text: watching " + activity.getClass().getSimpleName());
        } catch (Throwable ex) {
            Utils.logException("Copy text: install failure", ex);
        }
    }

    /** Window.Callback proxy: watches touches for a long press, forwards everything else. */
    private static final class Watcher implements InvocationHandler {
        final Window.Callback delegate;
        final WeakReference<Window> window;
        final WeakReference<Activity> activity;
        final Handler handler = new Handler(Looper.getMainLooper());
        final int touchSlop;

        float downX;
        float downY;
        long downTime;
        /** The posted long press check, or null. */
        Runnable pending;
        /** A long press opened the dialog; the rest of this gesture is not passed on. */
        boolean swallowing;

        Watcher(Window.Callback delegate, Window window, Activity activity) {
            this.delegate = delegate;
            this.window = new WeakReference<>(window);
            this.activity = new WeakReference<>(activity);
            this.touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                MotionEvent event = (MotionEvent) args[0];
                boolean swallow = false;
                try {
                    swallow = observe(event);
                } catch (Throwable ex) {
                    Utils.logException("Copy text: touch watcher failure", ex);
                }
                if (swallow) return true;
                return delegate.dispatchTouchEvent(event);
            }
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(method.getName())) return proxy == args[0];
                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                if ("toString".equals(method.getName())) return "TextCopy.Watcher(" + delegate + ")";
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause() != null ? ex.getCause() : ex;
            }
        }

        /** @return true to swallow the event. */
        private boolean observe(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                swallowing = false;
                cancelPending();
                if (!isOn()) return false;
                downX = event.getX();
                downY = event.getY();
                downTime = event.getDownTime();
                pending = this::onLongPress;
                handler.postDelayed(pending, ViewConfiguration.getLongPressTimeout());
                return false;
            }
            if (swallowing) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) swallowing = false;
                return true;
            }
            switch (action) {
                case MotionEvent.ACTION_MOVE:
                    if (pending != null && (Math.abs(event.getX() - downX) > touchSlop
                            || Math.abs(event.getY() - downY) > touchSlop)) {
                        cancelPending();
                    }
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    cancelPending();
                    break;
                default:
                    break;
            }
            return false;
        }

        private void cancelPending() {
            if (pending != null) {
                handler.removeCallbacks(pending);
                pending = null;
            }
        }

        private void onLongPress() {
            pending = null;
            try {
                Window w = window.get();
                Activity host = activity.get();
                if (w == null || host == null || host.isFinishing()) return;
                View root = w.getDecorView();
                int scope = getScope();
                TextTargets.Result result = TextTargets.find(root, Math.round(downX), Math.round(downY), scope);
                if (result.text == null) {
                    Utils.logDebug("Copy text: no target (" + result.reason + ")");
                    return;
                }
                String text = result.value;
                Utils.logInfo("Copy text: " + result.reason + ", " + text.length() + " chars"
                        + (result.truncated ? " (collapsed)" : ""));

                // Cancel the touch for the app (JS gets a cancel: no row press on release).
                MotionEvent cancel = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_CANCEL, downX, downY, 0);
                try {
                    delegate.dispatchTouchEvent(cancel);
                } finally {
                    cancel.recycle();
                }
                swallowing = true;
                result.text.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                show(host, text, result.truncated);
            } catch (Throwable ex) {
                Utils.logException("Copy text: long press failure", ex);
            }
        }
    }

    // ---- dialog ----

    private static void show(Activity activity, String text, boolean truncated) {
        AlertDialog previous = showing.get();
        if (previous != null && previous.isShowing()) return;
        boolean dark = PatchSettings.isDarkTheme(activity);
        Context context = activity;

        TextView body = new TextView(context);
        body.setText(text);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        body.setLineSpacing(0, 1.3f);
        body.setTextColor(dark ? 0xFFF2F2F2 : 0xFF1A1A1A);
        body.setTextIsSelectable(true);
        if (Build.VERSION.SDK_INT >= 23) body.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
        int padH = dp(context, 24);
        body.setPadding(padH, dp(context, 20), padH, dp(context, 8));

        ScrollView scroll = new ScrollView(context);
        if (truncated) {
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(body);
            TextView note = new TextView(context);
            note.setText("접힌 글이라 화면에 보이는 부분만 가져왔습니다. '더 보기'를 눌러 펼친 뒤 다시 길게 누르면 전체를 볼 수 있습니다.");
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            note.setTextColor(dark ? 0xFF9E9E9E : 0xFF757575);
            note.setPadding(padH, dp(context, 4), padH, dp(context, 8));
            box.addView(note);
            scroll.addView(box);
        } else {
            scroll.addView(body);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity, dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setView(scroll)
                .setPositiveButton("전체 복사", (d, which) -> copy(activity, text))
                .setNegativeButton("닫기", null)
                .create();
        dialog.setOnShowListener(d -> {
            View positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (positive instanceof TextView) ((TextView) positive).setTextColor(ACCENT);
            View negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (negative instanceof TextView) ((TextView) negative).setTextColor(dark ? 0xFF9E9E9E : 0xFF757575);
        });
        showing = new WeakReference<>(dialog);
        dialog.show();
    }

    private static void copy(Activity activity, String text) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText("Laftel", text));
            // Android 13+ shows its own confirmation.
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(activity, "복사했습니다.", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ex) {
            Utils.logException("Copy text: clipboard failure", ex);
        }
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
