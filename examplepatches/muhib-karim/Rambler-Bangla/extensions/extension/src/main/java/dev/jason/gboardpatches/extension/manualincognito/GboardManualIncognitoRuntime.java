package dev.jason.gboardpatches.extension.manualincognito;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.util.Log;
import android.view.inputmethod.*;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardManualIncognitoRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-manual-incognito-18.5.4] ";
    private static final AtomicLong GENERATION = new AtomicLong();
    private static final AtomicBoolean RESTART_PENDING = new AtomicBoolean(), REOPEN_PENDING = new AtomicBoolean();
    private static volatile GboardManualIncognitoSessionPolicy activeSession = GboardManualIncognitoSessionPolicy.defaults();
    private static volatile GboardManualIncognitoSettings.RequestedPolicy requestedPolicy = GboardManualIncognitoSettings.RequestedPolicy.defaults();
    private static volatile WeakReference<InputMethodService> activeIms = new WeakReference<>(null);
    private static volatile Handler mainHandler;

    private GboardManualIncognitoRuntime() {}
    private static Handler handler(Looper l) { return mainHandler != null && mainHandler.getLooper() == l ? mainHandler : (mainHandler = new Handler(l)); }

    public static void onInputStarting(Object ims, EditorInfo ei) { RESTART_PENDING.set(false); latch(ims, ei); }

    public static void onInputViewStarting(Object ims, EditorInfo ei) {
        if (ims instanceof InputMethodService s && ei != null && RESTART_PENDING.compareAndSet(true, false)) {
            try { s.onStartInput(ei, true); } catch (Throwable f) { RESTART_PENDING.set(true); logFailure("stock input session restart failed", f); }
        }
        latch(ims, ei);
    }

    @SuppressWarnings("deprecation")
    public static void onInputWindowHidden(Object ims) {
        if (!(ims instanceof InputMethodService s) || !REOPEN_PENDING.compareAndSet(true, false)) return;
        handler(s.getMainLooper()).post(() -> {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) { s.requestShowSelf(0); return; }
                IBinder t = s.getWindow().getWindow().getAttributes().token;
                InputMethodManager m = s.getSystemService(InputMethodManager.class);
                if (t != null && m != null) m.showSoftInputFromInputMethod(t, 0);
            } catch (Throwable f) { logFailure("keyboard reopen after toggle failed", f); }
        });
    }

    public static Object includeAccessPointInOrderCatalog(Context ctx, Object orig) {
        try { return GboardManualIncognitoSettings.read(ctx).featureEnabled ? GboardManualIncognitoAccessPointSupport.includeToken(orig) : orig; }
        catch (Throwable f) { logFailure("failed to extend Access Point order catalog", f); return orig; }
    }

    public static boolean applyIncognitoPredicate(boolean s) { return s || activeSession.manualApplied; }
    public static boolean applyClipboardIncognitoPolicy(boolean s) { return applyPolicy(s, activeSession.allowClipboardApplied); }
    public static boolean applyVoiceIncognitoPolicy(boolean s) { return applyPolicy(s, activeSession.allowVoiceApplied); }
    private static boolean applyPolicy(boolean stock, boolean allowed) {
        GboardManualIncognitoSessionPolicy s = activeSession;
        return GboardManualIncognitoPolicy.blocked(GboardManualIncognitoPolicy.effectiveIncognito(stock || s.stockRequestedAtStart, s.manualApplied), allowed);
    }
    public static boolean applyDictationIncognitoFlag(boolean s) {
        GboardManualIncognitoSessionPolicy p = activeSession;
        return p.allowVoiceApplied && GboardManualIncognitoPolicy.effectiveIncognito(p.stockRequestedAtStart, p.manualApplied) ? false : s;
    }

    public static void afterAccessPointControllerCreated(Object ctrl, Context ctx) {
        try {
            GboardManualIncognitoSettings.RequestedPolicy req = GboardManualIncognitoSettings.read(ctx);
            GboardManualIncognitoAccessPointSupport.register(ctrl, ctx, requestedPolicy = req);
        } catch (Throwable f) { logFailure("Access Point registration failed", f); }
    }

    static void toggleManualRequested(Context ctx, Object ctrl) {
        if (ctx == null) return;
        try {
            var res = GboardManualIncognitoSettings.toggleManualRequested(ctx);
            if (!res.success) return;
            requestedPolicy = requestedPolicy.withManualRequested(res.requested);
            RESTART_PENDING.set(true);
            GboardManualIncognitoAccessPointSupport.register(ctrl, ctx, requestedPolicy);
            InputMethodService s = activeIms.get();
            if (s == null) return;
            Runnable hide = () -> {
                REOPEN_PENDING.set(true);
                try { s.requestHideSelf(0); } catch (Throwable f) { REOPEN_PENDING.set(false); logFailure("keyboard hide after toggle failed", f); }
            };
            if (Looper.myLooper() == s.getMainLooper()) hide.run(); else handler(s.getMainLooper()).post(hide);
        } catch (Throwable f) { logFailure("toolbar toggle failed", f); }
    }

    private static void latch(Object ims, EditorInfo ei) {
        try {
            if (ims instanceof InputMethodService s) activeIms = new WeakReference<>(s);
            Context ctx = ims instanceof Context c ? c : null;
            var req = ctx == null || !GboardPatchesSettings.isUserUnlocked(ctx)
                    ? GboardManualIncognitoSettings.RequestedPolicy.defaults() : GboardManualIncognitoSettings.read(ctx);
            boolean en = req.featureEnabled;
            var ses = new GboardManualIncognitoSessionPolicy(en && req.manualRequested, en && req.allowClipboardRequested,
                    en && req.allowVoiceRequested, GboardManualIncognitoPolicy.stockRequested(ei), GENERATION.incrementAndGet());
            requestedPolicy = req; activeSession = ses;
            GboardManualIncognitoAccessPointSupport.refreshRegisteredControllers(req);
            Log.d(TAG, LOG_PREFIX + "latched generation=" + ses.generation + ", manual=" + ses.manualApplied + ", stock=" + ses.stockRequestedAtStart
                    + ", clipboardAllowed=" + ses.allowClipboardApplied + ", voiceAllowed=" + ses.allowVoiceApplied);
        } catch (Throwable f) { logFailure("session latch failed", f); }
    }

    private static void logFailure(String msg, Throwable f) { try { Log.w(TAG, LOG_PREFIX + msg, f); } catch (Throwable ignored) {} }
    static GboardManualIncognitoSessionPolicy sessionForTests() { return activeSession; }
    static void setSessionForTests(GboardManualIncognitoSessionPolicy s) { activeSession = s == null ? GboardManualIncognitoSessionPolicy.defaults() : s; }
}
