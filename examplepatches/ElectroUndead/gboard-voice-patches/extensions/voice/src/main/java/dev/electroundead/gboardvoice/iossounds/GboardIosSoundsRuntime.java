package dev.electroundead.gboardvoice.iossounds;

import android.app.Dialog;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.inputmethodservice.InputMethodService;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import dev.electroundead.gboardvoice.VoiceFeatures;
import dev.electroundead.gboardvoice.VoiceSettings;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Autonomous low-latency SoundPool player for the bundled iOS keyboard sound pack.
 * Automatically stays dormant when GboardSamsung's Custom Key Sounds patch is installed
 * so sounds are never played twice.
 */
public final class GboardIosSoundsRuntime {
    private static final String ASSET_PREFIX = "gboard_custom_key_sounds/iOS/";
    private static final String[] ROLE_FILES = {"key.mp3", "back.mp3", "function.mp3"};
    private static final int ROLE_KEY = 0;
    private static final int ROLE_BACK = 1;
    private static final int ROLE_FUNCTION = 2;
    private static final float MAX_GAIN = 0.45f;

    private static final Object LOCK = new Object();
    private static SoundPool sPool;
    private static final int[] sSoundIds = new int[]{0, 0, 0};
    private static final String SAMSUNG_SOUNDS_SUBDIR = "gboard_custom_key_sounds/iOS";
    private static volatile boolean sLoadAttempted = false;
    private static volatile boolean sSamsungPackChecked = false;
    private static Handler sPreviewHandler;

    private GboardIosSoundsRuntime() {}

    public static void onInputSessionStarted(Object inputMethodService) {
        if (!(inputMethodService instanceof InputMethodService ims)) return;
        if (VoiceFeatures.hasSamsungCustomKeySounds(ims)) {
            ensureSamsungPackExtracted(ims);
            return;
        }
        installWindowCallbackIfNeeded(ims);
        if (VoiceSettings.isIosSoundsEnabled(ims)) {
            ensureLoaded(ims);
        }
    }

    /**
     * Copies the bundled iOS sound pack from APK assets into GboardSamsung's
     * {@code files/gboard_custom_key_sounds/iOS} directory so unmodified upstream
     * GboardSamsung detects the iOS pack automatically.
     */
    public static void ensureSamsungPackExtracted(Context ctx) {
        if (sSamsungPackChecked || ctx == null) return;
        synchronized (LOCK) {
            if (sSamsungPackChecked) return;
            sSamsungPackChecked = true;
            try {
                File packDir = new File(ctx.getFilesDir(), SAMSUNG_SOUNDS_SUBDIR);
                boolean allPresent = packDir.isDirectory();
                if (allPresent) {
                    for (String name : ROLE_FILES) {
                        File f = new File(packDir, name);
                        if (!f.isFile() || f.length() <= 0) {
                            allPresent = false;
                            break;
                        }
                    }
                }
                if (allPresent) return;
                if (!packDir.isDirectory() && !packDir.mkdirs()) return;
                byte[] buf = new byte[8192];
                for (String name : ROLE_FILES) {
                    File outFile = new File(packDir, name);
                    if (outFile.isFile() && outFile.length() > 0) continue;
                    try (InputStream in = ctx.getAssets().open(ASSET_PREFIX + name);
                         FileOutputStream out = new FileOutputStream(outFile)) {
                        int read;
                        while ((read = in.read(buf)) > 0) {
                            out.write(buf, 0, read);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onWindowHidden() {
        // Keep SoundPool warm across keyboard sessions to avoid reload latency.
    }

    public static boolean preview(Context ctx) {
        if (ctx == null) return false;
        ensureLoaded(ctx);
        synchronized (LOCK) {
            if (sPool == null || sSoundIds[ROLE_KEY] == 0) return false;
        }
        if (sPreviewHandler == null) {
            sPreviewHandler = new Handler(Looper.getMainLooper());
        }
        final Context app = ctx.getApplicationContext();
        playRole(app, ROLE_KEY, true);
        sPreviewHandler.postDelayed(() -> playRole(app, ROLE_FUNCTION, true), 170L);
        sPreviewHandler.postDelayed(() -> playRole(app, ROLE_BACK, true), 340L);
        return true;
    }

    private static void installWindowCallbackIfNeeded(InputMethodService ims) {
        try {
            Dialog dialog = ims.getWindow();
            if (dialog == null) return;
            Window window = dialog.getWindow();
            if (window == null) return;
            Window.Callback existing = window.getCallback();
            if (existing == null || existing instanceof IosSoundWindowCallback) return;
            window.setCallback(new IosSoundWindowCallback(existing, ims));
        } catch (Throwable ignored) {
        }
    }

    private static void ensureLoaded(Context ctx) {
        if (sLoadAttempted) return;
        synchronized (LOCK) {
            if (sLoadAttempted) return;
            sLoadAttempted = true;
            try {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                SoundPool pool = new SoundPool.Builder()
                        .setMaxStreams(6)
                        .setAudioAttributes(attrs)
                        .build();
                for (int i = 0; i < ROLE_FILES.length; i++) {
                    try (AssetFileDescriptor afd = ctx.getAssets().openFd(ASSET_PREFIX + ROLE_FILES[i])) {
                        sSoundIds[i] = pool.load(afd, 1);
                    } catch (Throwable ignored) {
                        sSoundIds[i] = 0;
                    }
                }
                sPool = pool;
            } catch (Throwable ignored) {
                sPool = null;
            }
        }
    }

    private static void onTouchDown(InputMethodService ims, MotionEvent event) {
        if (ims == null || event == null) return;
        if (VoiceFeatures.hasSamsungCustomKeySounds(ims)) return;
        if (!VoiceSettings.isIosSoundsEnabled(ims)) return;
        try {
            Dialog dialog = ims.getWindow();
            if (dialog == null || dialog.getWindow() == null) return;
            View decor = dialog.getWindow().getDecorView();
            if (decor == null || !decor.isShown()) return;
            View hitKey = findSoftKeyAt(decor, event.getRawX(), event.getRawY());
            if (hitKey == null) return;
            int role = classifyKeyRole(hitKey);
            playRole(ims, role, false);
        } catch (Throwable ignored) {
        }
    }

    private static void playRole(Context ctx, int role, boolean ignoreRinger) {
        if (!ignoreRinger) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        ensureLoaded(ctx);
        SoundPool pool;
        int soundId;
        synchronized (LOCK) {
            pool = sPool;
            int idx = (role >= 0 && role < sSoundIds.length) ? role : ROLE_KEY;
            soundId = sSoundIds[idx] != 0 ? sSoundIds[idx] : sSoundIds[ROLE_KEY];
        }
        if (pool == null || soundId == 0) return;
        int volPct = VoiceSettings.getIosSoundsVolume(ctx);
        if (volPct <= 0) return;
        float norm = volPct / 100f;
        float gain = norm * norm * MAX_GAIN;
        try {
            pool.play(soundId, gain, gain, 1, 0, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    private static View findSoftKeyAt(View root, float rawX, float rawY) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        int w = root.getWidth();
        int h = root.getHeight();
        if (w <= 0 || h <= 0) return null;
        if (rawX < loc[0] || rawY < loc[1] || rawX > loc[0] + w || rawY > loc[1] + h) {
            return null;
        }
        if (root.getClass().getName().endsWith(".SoftKeyView")) {
            return root;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View hit = findSoftKeyAt(vg.getChildAt(i), rawX, rawY);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static int classifyKeyRole(View keyView) {
        String idName = "";
        int id = keyView.getId();
        if (id != View.NO_ID) {
            try {
                idName = keyView.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
            } catch (Throwable ignored) {
            }
        }
        CharSequence cd = keyView.getContentDescription();
        String desc = cd != null ? cd.toString().toLowerCase(Locale.US) : "";

        if (idName.contains("del") || idName.contains("back")
                || desc.contains("delete") || desc.contains("backspace") || desc.contains("удалить")) {
            return ROLE_BACK;
        }
        if (idName.contains("space") || idName.contains("enter") || idName.contains("action")
                || idName.contains("shift") || idName.contains("symbol") || idName.contains("switch")
                || idName.contains("globe") || idName.contains("lang") || idName.contains("emoji")
                || desc.contains("space") || desc.contains("пробел") || desc.contains("shift")
                || desc.contains("enter") || desc.contains("ввод") || desc.contains("поиск")) {
            return ROLE_FUNCTION;
        }
        return ROLE_KEY;
    }

    private static final class IosSoundWindowCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final WeakReference<InputMethodService> imsRef;

        IosSoundWindowCallback(Window.Callback delegate, InputMethodService ims) {
            this.delegate = delegate;
            this.imsRef = new WeakReference<>(ims);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                InputMethodService ims = imsRef.get();
                if (ims != null) {
                    onTouchDown(ims, event);
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent e) { return delegate.dispatchKeyEvent(e); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int f) { return delegate.onCreatePanelView(f); }
        @Override public boolean onCreatePanelMenu(int f, Menu m) { return delegate.onCreatePanelMenu(f, m); }
        @Override public boolean onPreparePanel(int f, View v, Menu m) { return delegate.onPreparePanel(f, v, m); }
        @Override public boolean onMenuOpened(int f, Menu m) { return delegate.onMenuOpened(f, m); }
        @Override public boolean onMenuItemSelected(int f, MenuItem i) { return delegate.onMenuItemSelected(f, i); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams a) { delegate.onWindowAttributesChanged(a); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean h) { delegate.onWindowFocusChanged(h); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int f, Menu m) { delegate.onPanelClosed(f, m); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c) { return delegate.onWindowStartingActionMode(c); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c, int t) { return delegate.onWindowStartingActionMode(c, t); }
        @Override public void onActionModeStarted(ActionMode m) { delegate.onActionModeStarted(m); }
        @Override public void onActionModeFinished(ActionMode m) { delegate.onActionModeFinished(m); }
    }
}
