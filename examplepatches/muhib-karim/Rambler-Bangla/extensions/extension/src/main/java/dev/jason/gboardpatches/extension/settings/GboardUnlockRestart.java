package dev.jason.gboardpatches.extension.settings;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.os.Process;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/** Restarts the keyboard process once after first unlock so Boot-locked Access Points rebuild. */
public final class GboardUnlockRestart {
    private static final String TAG = "GboardPatches";
    private static final long FIRST_CHECK_DELAY_MS = 500L, HIDDEN_POLL_MS = 1_000L;
    private static final int MAX_POLLS = 600;
    private static final AtomicBoolean ARMED = new AtomicBoolean(false), FIRED = new AtomicBoolean(false);
    private static volatile WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    static volatile Runnable restartAction = () -> Process.killProcess(Process.myPid());
    private GboardUnlockRestart() { }

    public static void armIfLocked(Context context) {
        boolean armed = false, registered = false;
        try {
            if (context == null || GboardPatchesSettings.isUserUnlocked(context)) return;
            InputMethodService svc = unwrapService(context); if (svc != null) serviceRef = new WeakReference<>(svc);
            if (!ARMED.compareAndSet(false, true)) return;
            armed = true; Context app = context.getApplicationContext(), recCtx = app != null ? app : context;
            BroadcastReceiver rec = new BroadcastReceiver() { @Override public void onReceive(Context i, Intent it) { onUnlocked(recCtx, this); } };
            IntentFilter f = new IntentFilter(Intent.ACTION_USER_UNLOCKED);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) recCtx.registerReceiver(rec, f, Context.RECEIVER_NOT_EXPORTED);
            else recCtx.registerReceiver(rec, f);
            registered = true;
            if (GboardPatchesSettings.isUserUnlocked(recCtx)) onUnlocked(recCtx, rec);
        } catch (Throwable f) { if (armed && !registered) ARMED.set(false); logWarning("Failed to arm post-unlock toolbar refresh", f); }
    }

    private static void onUnlocked(Context c, BroadcastReceiver r) {
        try {
            if (!FIRED.compareAndSet(false, true)) return;
            try { c.unregisterReceiver(r); } catch (Throwable ignored) {}
            schedule(new Handler(Looper.getMainLooper()), 0, FIRST_CHECK_DELAY_MS);
        } catch (Throwable f) { logWarning("Failed to schedule post-unlock toolbar refresh", f); }
    }

    private static void schedule(Handler h, int attempt, long delayMs) {
        h.postDelayed(() -> {
            try {
                InputMethodService svc = serviceRef.get();
                if (svc != null && svc.isInputViewShown()) { if (attempt < MAX_POLLS) schedule(h, attempt + 1, HIDDEN_POLL_MS); return; }
                Log.i(TAG, "Restarting keyboard once after unlock to load toolbar buttons"); restartAction.run();
            } catch (Throwable f) { logWarning("Post-unlock toolbar refresh failed", f); }
        }, delayMs);
    }

    private static InputMethodService unwrapService(Context cur) {
        for (int d = 0; cur != null && d < 12; d++) {
            if (cur instanceof InputMethodService s) return s;
            if (!(cur instanceof ContextWrapper w)) return null; cur = w.getBaseContext();
        }
        return null;
    }

    static void resetForTest(Runnable action) { ARMED.set(false); FIRED.set(false); serviceRef = new WeakReference<>(null); restartAction = action; }
    private static void logWarning(String m, Throwable f) { try { Log.w(TAG, m, f); } catch (Throwable ignored) {} }
}
