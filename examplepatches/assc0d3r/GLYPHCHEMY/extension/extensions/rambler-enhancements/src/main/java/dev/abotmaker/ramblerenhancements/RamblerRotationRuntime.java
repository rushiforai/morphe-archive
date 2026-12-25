package dev.abotmaker.ramblerenhancements;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import java.util.Objects;
import java.util.WeakHashMap;

/** Keeps one detached dictation associated with its original editor. Gboard calls these hooks on the IME thread. */
public final class RamblerRotationRuntime {
    private static final long GRACE_MS = 2500;
    private static final long FINAL_RESULT_TIMEOUT_MS = 5000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Host, Detached> DETACHED = new WeakHashMap<>();

    public interface Host {
        Enum<?> ramblerRotationUiState();
        boolean ramblerRotationStop();
        void ramblerRotationFinish(boolean delayed);
        String ramblerRotationText(Object result);
        void ramblerRotationDeliver(Object result, Object mode, String extra);
    }

    private RamblerRotationRuntime() {
    }

    public static long extendDelay(Host host, Context context, EditorInfo editor, long stockDelay) {
        if (!RamblerEnhancementsSettings.readSurviveScreenRotation(context)) {
            return stockDelay;
        }
        Detached current = DETACHED.get(host);
        if (current != null) {
            // Repeated deactivations must not keep extending the grace period.
            return Math.max(1, current.deadline - SystemClock.uptimeMillis());
        }
        if (!isEditor(editor) || !isListening(host.ramblerRotationUiState())) {
            return stockDelay;
        }
        Context app = context.getApplicationContext();
        DETACHED.put(host, new Detached(app == null ? context : app, editor));
        return GRACE_MS;
    }

    public static boolean ignoreSystemStop(Host host) {
        Detached pending = DETACHED.get(host);
        return pending != null && pending.drainTimeout == null
                && SystemClock.uptimeMillis() < pending.deadline;
    }

    public static boolean onAbort(Host host) {
        Detached removed = remove(host);
        if (removed != null && removed.drainTimeout != null) {
            host.ramblerRotationFinish(true);
            return true;
        }
        return false;
    }

    public static boolean beforeAttach(Host host, EditorInfo editor) {
        Detached pending = DETACHED.get(host);
        if (pending == null) {
            return false;
        }
        if (!isEditor(editor)) {
            return true;
        }
        if (pending.drainTimeout != null || !pending.matches(editor)) {
            // Finish the old session before a new editor can start one.
            finishDetached(host, pending, true);
        }
        return false;
    }

    public static void afterAttach(Host host, EditorInfo editor) {
        Detached pending = DETACHED.get(host);
        if (pending != null && pending.matches(editor)) {
            remove(host);
            if (pending.result != null) {
                host.ramblerRotationDeliver(pending.result, pending.mode, pending.extra);
            }
        }
    }

    public static boolean deferFinish(Host host, boolean delayed) {
        Detached pending = DETACHED.get(host);
        if (pending == null) {
            return false;
        }
        if (pending.drainTimeout != null) {
            return true;
        }
        if (pending.result != null) {
            finishDetached(host, pending, delayed);
            return true;
        }

        pending.drainTimeout = () -> finishDetached(host, pending, delayed);
        MAIN.postDelayed(pending.drainTimeout, FINAL_RESULT_TIMEOUT_MS);
        Enum<?> state = host.ramblerRotationUiState();
        if (isListening(state) && host.ramblerRotationStop()) {
            return true;
        }
        if (state != null && ("PROCESSING".equals(state.name()) || "RETRYING".equals(state.name()))) {
            return true;
        }
        finishDetached(host, pending, delayed);
        return true;
    }

    public static boolean onVoiceText(Host host, Object result, Object mode, String extra) {
        if (RamblerPauseResumeRuntime.onVoiceText(host, result, mode, extra)) {
            return true;
        }
        Detached pending = DETACHED.get(host);
        if (pending == null) {
            return false;
        }
        String text = host.ramblerRotationText(result);
        if (text != null) {
            pending.result = result;
            pending.mode = mode;
            pending.extra = extra;
            pending.text = text;
            if (pending.drainTimeout != null) {
                pending.drainTimeout.run();
            }
        }
        return true;
    }

    private static boolean isListening(Enum<?> state) {
        return state != null && ("WAITING".equals(state.name()) || "LISTENING".equals(state.name()));
    }

    private static boolean isEditor(EditorInfo editor) {
        return editor != null && editor.packageName != null && !editor.packageName.isEmpty()
                && editor.inputType != InputType.TYPE_NULL;
    }

    private static Detached remove(Host host) {
        Detached removed = DETACHED.remove(host);
        if (removed != null && removed.drainTimeout != null) {
            MAIN.removeCallbacks(removed.drainTimeout);
        }
        return removed;
    }

    private static void finishDetached(Host host, Detached pending, boolean delayed) {
        if (DETACHED.get(host) != pending) {
            return;
        }
        remove(host);
        try {
            if (pending.text != null && !pending.text.trim().isEmpty() && pending.canCopy()
                    && RamblerEnhancementsSettings.readRescueDetachedTranscript(pending.context)) {
                ClipboardManager clipboard = pending.context.getSystemService(ClipboardManager.class);
                if (clipboard != null) {
                    ClipData clip = ClipData.newPlainText("Rambler transcript", pending.text);
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                    clip.getDescription().setExtras(extras);
                    clipboard.setPrimaryClip(clip);
                }
            }
        } catch (RuntimeException exception) {
            RamblerLog.w("RamblerRotation", "Could not copy the detached transcript", exception);
        } finally {
            host.ramblerRotationFinish(delayed);
        }
    }

    private static final class Detached {
        final Context context;
        final String packageName;
        final int fieldId;
        final int inputType;
        final int imeOptions;
        final long deadline = SystemClock.uptimeMillis() + GRACE_MS;
        Runnable drainTimeout;
        Object result;
        Object mode;
        String extra;
        String text;

        Detached(Context context, EditorInfo editor) {
            this.context = context;
            packageName = editor.packageName;
            fieldId = editor.fieldId;
            inputType = editor.inputType;
            imeOptions = editor.imeOptions;
        }

        boolean matches(EditorInfo editor) {
            return isEditor(editor) && Objects.equals(packageName, editor.packageName)
                    && inputType == editor.inputType && fieldId == editor.fieldId;
        }

        boolean canCopy() {
            if ((imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
                return false;
            }
            int variation = inputType & InputType.TYPE_MASK_VARIATION;
            return switch (inputType & InputType.TYPE_MASK_CLASS) {
                case InputType.TYPE_CLASS_TEXT -> variation != InputType.TYPE_TEXT_VARIATION_PASSWORD
                        && variation != InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        && variation != InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
                case InputType.TYPE_CLASS_NUMBER -> variation != InputType.TYPE_NUMBER_VARIATION_PASSWORD;
                default -> true;
            };
        }
    }
}
