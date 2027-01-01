package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Extension keyboard shortcuts (manifest {@code commands}), which Samsung Internet does
 * not dispatch: Chromium's CommandService/keybinding registry is a desktop feature.
 *
 * Shortcuts are the manifest's suggested keys unless changed on the page's Keyboard
 * shortcuts view ({@link SbxExtSettings#shortcuts}). Each browser window's
 * {@link Window.Callback} is wrapped in a proxy that sees hardware-keyboard events before
 * the focused view (the same place AppCompat wraps it); a matching key-down is consumed and
 * runs the command:
 *  - {@code _execute_action} (and the MV2 browser/page action names): the extension's
 *    toolbar action, through Samsung's own {@code TerraceExtensionsManager.executeAction};
 *  - anything else: {@code chrome.commands.onCommand} in the extension's background, via
 *    {@link SbxDevTools#dispatchCommand}.
 * Shortcut strings follow Chromium's manifest syntax ({@code Ctrl+Shift+Y}).
 */
final class SbxShortcuts {
    private static final String[] MODIFIERS = {"Ctrl", "Alt", "Shift", "Command"};
    private static final Map<String, Integer> KEYS = new HashMap<>();
    private static final Map<Integer, String> NAMES = new HashMap<>();

    static {
        for (char c = 'A'; c <= 'Z'; c++) key(String.valueOf(c), KeyEvent.KEYCODE_A + (c - 'A'));
        for (char c = '0'; c <= '9'; c++) key(String.valueOf(c), KeyEvent.KEYCODE_0 + (c - '0'));
        key("Comma", KeyEvent.KEYCODE_COMMA);
        key("Period", KeyEvent.KEYCODE_PERIOD);
        key("Home", KeyEvent.KEYCODE_MOVE_HOME);
        key("End", KeyEvent.KEYCODE_MOVE_END);
        key("PageUp", KeyEvent.KEYCODE_PAGE_UP);
        key("PageDown", KeyEvent.KEYCODE_PAGE_DOWN);
        key("Space", KeyEvent.KEYCODE_SPACE);
        key("Insert", KeyEvent.KEYCODE_INSERT);
        key("Delete", KeyEvent.KEYCODE_FORWARD_DEL);
        key("Up", KeyEvent.KEYCODE_DPAD_UP);
        key("Down", KeyEvent.KEYCODE_DPAD_DOWN);
        key("Left", KeyEvent.KEYCODE_DPAD_LEFT);
        key("Right", KeyEvent.KEYCODE_DPAD_RIGHT);
        key("MediaNextTrack", KeyEvent.KEYCODE_MEDIA_NEXT);
        key("MediaPlayPause", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        key("MediaPrevTrack", KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        key("MediaStop", KeyEvent.KEYCODE_MEDIA_STOP);
    }

    private static void key(String name, int code) {
        KEYS.put(name.toLowerCase(Locale.ROOT), code);
        NAMES.put(code, name);
    }

    /** View tag key marking a decor view that already re-attaches on focus. */
    private static final int TAG_KEY = 0x7f5b0001;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile Context app;
    /** Normalized shortcut -> {extension id, command}; rebuilt asynchronously when {@link #dirty}. */
    private static volatile Map<String, String[]> bindings = Collections.emptyMap();
    private static volatile boolean dirty = true;
    private static volatile long builtAt;
    private static final AtomicBoolean REFRESHING = new AtomicBoolean(false);
    private static volatile Method sManagerGetInstance;
    private static volatile Method sManagerExecuteAction;
    /** Set while the page records a shortcut, like Chromium's setShortcutHandlingSuspended. */
    private static volatile boolean suspended;
    /** Key codes whose key-down was consumed, so the matching key-up is consumed too. */
    private static final java.util.Set<Integer> CONSUMED =
            java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    private SbxShortcuts() { }

    /** Starts wrapping browser windows. Called once from the boot provider. */
    static void install(Context context) {
        if (!(context instanceof Application) || app != null) {
            SbxManager.log("shortcuts: not installed (context " + context + ")");
            return;
        }
        app = context;
        ((Application) context).registerActivityLifecycleCallbacks(
                new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityResumed(Activity activity) {
                        attach(activity);
                        if (dirty && bindings.isEmpty()) {
                            refreshBindingsAsync(context);
                        }
                    }
                    @Override public void onActivityCreated(Activity a, Bundle b) { }
                    @Override public void onActivityStarted(Activity a) { }
                    @Override public void onActivityPaused(Activity a) { }
                    @Override public void onActivityStopped(Activity a) { }
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                    @Override public void onActivityDestroyed(Activity a) { }
                });
    }

    static void invalidate() {
        dirty = true;
        Context c = app;
        if (c != null) refreshBindingsAsync(c);
    }

    static void setSuspended(boolean on) {
        suspended = on;
    }

    /**
     * Wraps the activity's window callback (again, if something replaced it since). Only
     * the browser's own activities: our picker and Samsung's settings screens are left
     * alone.
     */
    static void attach(Activity activity) {
        try {
            // Trailing dot on purpose: the package-rename patch rewrites every DEX string equal
            // to the bare package name, but class names keep the original package.
            if (!activity.getClass().getName().startsWith("com.sec.android.app.sbrowser.")) return;
            Window window = activity.getWindow();
            Window.Callback current = window != null ? window.getCallback() : null;
            if (current == null || current instanceof Hook) return;
            window.setCallback(new Hook(current));
            SbxManager.log("shortcuts: attached to " + activity.getClass().getSimpleName()
                    + " over " + current.getClass().getName());
            // The browser may install its own callback after onResume (late inflation);
            // wrap again whenever the window gains focus.
            View decor = window.getDecorView();
            if (decor.getTag(TAG_KEY) == null) {
                decor.setTag(TAG_KEY, Boolean.TRUE);
                final WeakReference<Activity> ref = new WeakReference<>(activity);
                decor.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
                    if (focused) {
                        Activity a = ref.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            attach(a);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            SbxManager.log("shortcuts: attach failed: " + t);
        }
    }

    private static final class Hook implements Window.Callback {
        private final Window.Callback target;

        Hook(Window.Callback target) {
            this.target = target;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event != null) {
                try {
                    if (handle(event)) return true;
                } catch (Throwable t) {
                    SbxManager.log("shortcuts: " + t);
                }
            }
            return target.dispatchKeyEvent(event);
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return target.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTouchEvent(MotionEvent event) { return target.dispatchTouchEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return target.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return target.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return target.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return target.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return target.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return target.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return target.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return target.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { target.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { target.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { target.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { target.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { target.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { target.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return target.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return target.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return target.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return target.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { target.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { target.onActionModeFinished(mode); }
        @Override public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) { target.onProvideKeyboardShortcuts(data, menu, deviceId); }
        @Override public void onPointerCaptureChanged(boolean hasCapture) { target.onPointerCaptureChanged(hasCapture); }
    }

    /** True when the event was a registered shortcut (consumed). */
    private static boolean handle(KeyEvent event) {
        int code = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_UP) return CONSUMED.remove(code);
        if (event.getAction() != KeyEvent.ACTION_DOWN || suspended) return false;
        boolean media = code == KeyEvent.KEYCODE_MEDIA_NEXT || code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                || code == KeyEvent.KEYCODE_MEDIA_PREVIOUS || code == KeyEvent.KEYCODE_MEDIA_STOP;
        if (!media && !event.isCtrlPressed() && !event.isAltPressed() && !event.isMetaPressed()) {
            return false;
        }
        String combo = combo(event);
        if (combo == null) return false;
        String[] hit = bindings().get(combo);
        if (hit == null) return false;
        CONSUMED.add(code);
        if (event.getRepeatCount() > 0) return true;
        run(hit[0], hit[1]);
        return true;
    }

    /** Runs one extension command (also used by the page's "Run" button). */
    static void run(String extId, String command) {
        Activity activity = SbxAddonsMenu.lastTrackedActivity();
        if (SbxManager.isSecretMode(activity)
                && !SbxManager.secretModeAllowed(extId)) {
            SbxManager.log("shortcut blocked in secret mode -> " + extId.substring(0, 5));
            if (isActionCommand(command)) {
                MAIN_HANDLER.post(() -> SbxAddonsMenu.promptSecretMode(activity, extId));
            }
            return;
        }
        SbxManager.log("shortcut: " + command + " -> " + extId.substring(0, 5));
        if (isActionCommand(command)) {
            MAIN_HANDLER.post(() -> {
                try {
                    Method getInst = sManagerGetInstance;
                    Method exec = sManagerExecuteAction;
                    if (getInst == null || exec == null) {
                        Class<?> mgrCls = Class.forName(
                                "com.sec.terrace.browser.extensions.TerraceExtensionsManager");
                        getInst = mgrCls.getMethod("getInstance");
                        exec = mgrCls.getMethod("executeAction", String.class);
                        sManagerGetInstance = getInst;
                        sManagerExecuteAction = exec;
                    }
                    Object manager = getInst.invoke(null);
                    if (manager != null) exec.invoke(manager, extId);
                } catch (Throwable t) {
                    SbxManager.log("shortcut: executeAction failed: " + t);
                }
            });
            return;
        }
        new Thread(() -> SbxDevTools.dispatchCommand(extId, command), "sbx-command").start();
    }

    static boolean isActionCommand(String command) {
        return "_execute_action".equals(command) || "_execute_browser_action".equals(command)
                || "_execute_page_action".equals(command);
    }

    private static String combo(KeyEvent e) {
        String key = NAMES.get(e.getKeyCode());
        if (key == null) return null;
        StringBuilder sb = new StringBuilder();
        if (e.isCtrlPressed()) sb.append("Ctrl+");
        if (e.isAltPressed()) sb.append("Alt+");
        if (e.isShiftPressed()) sb.append("Shift+");
        if (e.isMetaPressed()) sb.append("Command+");
        return sb.append(key).toString();
    }

    /**
     * The canonical form of a manifest shortcut ("ctrl + shift + y" -> "Ctrl+Shift+Y"), or
     * null when Chromium would reject it: one key from the supported set, at least Ctrl,
     * Alt or Command unless it is a media key, and not Ctrl+Alt (AltGr on many layouts).
     */
    static String normalize(String shortcut) {
        if (shortcut == null) return null;
        String[] parts = shortcut.replace(" ", "").split("[+]");
        boolean ctrl = false, alt = false, shift = false, command = false;
        String key = null;
        for (String raw : parts) {
            String p = raw.toLowerCase(Locale.ROOT);
            switch (p) {
                case "ctrl": case "macctrl": case "control": ctrl = true; break;
                case "alt": case "option": alt = true; break;
                case "shift": shift = true; break;
                case "command": case "search": case "meta": command = true; break;
                default:
                    if (key != null || !KEYS.containsKey(p)) return null;
                    key = NAMES.get(KEYS.get(p));
            }
        }
        if (key == null) return null;
        boolean media = key.startsWith("Media");
        if (media && (ctrl || alt || shift || command)) return null;
        if (!media && !ctrl && !alt && !command) return null;
        if (ctrl && alt) return null;
        StringBuilder sb = new StringBuilder();
        boolean[] on = {ctrl, alt, shift, command};
        for (int i = 0; i < MODIFIERS.length; i++) if (on[i]) sb.append(MODIFIERS[i]).append('+');
        return sb.append(key).toString();
    }

    /**
     * Every extension command with its effective shortcut, for the page and the dispatcher:
     * [{id, command, description, shortcut, suggested}], registry extensions only (others
     * have no manifest here).
     */
    static JSONArray commands(Context context) {
        JSONArray out = new JSONArray();
        JSONArray ids = SbxStore.ids(context);
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            JSONObject info = SbxExtensionInfo.get(context, id);
            JSONArray cmds = info != null ? info.optJSONArray("commands") : null;
            if (cmds == null || cmds.length() == 0) continue;
            JSONObject overrides = SbxExtSettings.shortcuts(context, id);
            for (int j = 0; j < cmds.length(); j++) {
                JSONObject c = cmds.optJSONObject(j);
                String name = c.optString("name");
                String suggested = normalize(c.optString("shortcut"));
                String shortcut = overrides.has(name) ? overrides.optString(name)
                        : suggested != null ? suggested : "";
                try {
                    out.put(new JSONObject().put("id", id).put("command", name)
                            .put("description", c.optString("description"))
                            .put("shortcut", shortcut)
                            .put("suggested", suggested != null ? suggested : ""));
                } catch (Exception ignored) {
                }
            }
        }
        return out;
    }

    /** The extension and command already using a shortcut, or null. */
    static String[] owner(Context context, String shortcut) {
        JSONArray all = commands(context);
        for (int i = 0; i < all.length(); i++) {
            JSONObject c = all.optJSONObject(i);
            if (shortcut.equals(c.optString("shortcut"))) {
                return new String[]{c.optString("id"), c.optString("command")};
            }
        }
        return null;
    }

    private static Map<String, String[]> bindings() {
        Context context = app;
        if (context == null) return bindings;
        long now = System.currentTimeMillis();
        if (dirty || now - builtAt >= 10000) {
            refreshBindingsAsync(context);
        }
        return bindings;
    }

    private static void refreshBindingsAsync(Context context) {
        if (!REFRESHING.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                Map<String, String[]> map = new HashMap<>();
                JSONArray all = commands(context);
                boolean ready = SbxManager.helperReady() && SbxManager.runtimeReady();
                for (int i = 0; i < all.length(); i++) {
                    JSONObject c = all.optJSONObject(i);
                    if (c == null) continue;
                    String shortcut = c.optString("shortcut");
                    String id = c.optString("id");
                    if (shortcut.isEmpty() || map.containsKey(shortcut)) continue;
                    if (ready && !SbxManager.isEnabled(id)) continue;
                    map.put(shortcut, new String[]{id, c.optString("command")});
                }
                bindings = Collections.unmodifiableMap(map);
                builtAt = System.currentTimeMillis();
                dirty = false;
            } catch (Throwable err) {
                SbxManager.log("shortcuts: refresh failed: " + err);
            } finally {
                REFRESHING.set(false);
            }
        }, "sbx-shortcuts-refresh");
        t.setDaemon(true);
        t.start();
    }
}
