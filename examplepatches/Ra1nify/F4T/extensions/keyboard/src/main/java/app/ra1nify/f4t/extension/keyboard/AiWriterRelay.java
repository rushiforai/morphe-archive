package app.ra1nify.f4t.extension.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.inputmethodservice.InputMethodService;

import java.util.Locale;

/**
 * Relays the AI writing shortcut to the public text selection entrance.
 *
 * The host OPLUS_INPUT service requires a signature permission the patched build cannot hold;
 * the relay activity launches the exported entrance with PROCESS_TEXT and the current field text.
 */
public final class AiWriterRelay {

    private static final String TAG = "F4TAiWriter";

    static final String ACTION_RELAY = "app.ra1nify.f4t.keyboard.action.AI_WRITER_RELAY";
    private static final String PAGE_RELAY = "ai_writer_relay";

    private static final String AIWRITER_PACKAGE = "com.oplus.aiwriter";
    private static final String AIWRITER_ENTRANCE =
            "com.oplus.aiwriter.entrance.TextSelectorEntrance";

    private static final String EXTRA_TEXT_START = "extra_text_start_index";
    private static final String EXTRA_TEXT_END = "extra_text_end_index";
    private static final String EXTRA_IS_EDIT_TEXT = "extra_is_edittext_view";
    private static final String EXTRA_CALLER_COMPONENT = "caller_component_name";
    private static final String EXTRA_FROM_PACKAGE = "from_package";

    private static final int REQUEST_AI_WRITER = 0x4F41;
    private static final int CONTEXT_CHARS = 4000;
    private static final long RELAY_KEEP_ALIVE_MS = 2500L;

    private static volatile String documentActivityClass;

    private AiWriterRelay() {
    }

    /** Bakes the host relay activity class name at patch time. */
    public static void configure(String className) {
        if (className != null && !className.isEmpty()) documentActivityClass = className;
    }

    /**
     * Rebinds the privileged service start to the transparent relay activity.
     *
     * The entrance resolves the caller package from getCallingActivity()/getLaunchedFromPackage()
     * and the entry service then matches it against a real task; only the relay provides both.
     */
    public static void launch(Context context, Intent ignored) {
        if (context == null) return;
        if (startRelay(context)) return;
        if (startEntrance(context, true)) return;
    }

    private static boolean startRelay(Context context) {
        try {
            Intent relay = new Intent(ACTION_RELAY);
            String documentClass = documentActivityClass;
            if (documentClass != null) {
                relay.setClassName(context.getPackageName(), documentClass);
            }
            // NEW_DOCUMENT isolates the transparent relay in its own task: with a plain
            // NEW_TASK the system brings the same-affinity task forward under the relay,
            // and any settings page left in it shows through the transparent window.
            relay.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION
                    | Intent.FLAG_ACTIVITY_NEW_DOCUMENT);
            relay.putExtra(SettingsEntry.EXTRA_PAGE_TYPE, PAGE_RELAY);
            context.startActivity(relay);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Relay launch failed", t);
            return false;
        }
    }

    /** True for the relay page intent. */
    static boolean isRelayIntent(Intent intent) {
        return intent != null && ACTION_RELAY.equals(intent.getAction());
    }

    /** Called from the relay activity once its onCreate completed. */
    public static void onRelayCreate(Activity activity) {
        if (activity == null) return;
        makeTransparent(activity);
        InputMethodService ime = AutofillButton.activeIme();
        Intent intent = buildEntranceIntent(ime);
        try {
            activity.startActivityForResult(intent, REQUEST_AI_WRITER);
            if (KeyboardEntry.isDiagLogging()) {
                Log.i(TAG, "relay started, keep alive " + RELAY_KEEP_ALIVE_MS + "ms");
            }
        } catch (Throwable t) {
            Log.w(TAG, "AI writer entrance unavailable", t);
            activity.finish();
        }
    }

    /** Called from the relay activity result hook. */
    public static void onRelayResult(Activity activity, int requestCode, int resultCode,
                                     Intent data) {
        if (activity == null || requestCode != REQUEST_AI_WRITER) return;
        try {
            if (KeyboardEntry.isDiagLogging()) {
                Log.i(TAG, "result code=" + resultCode + " extras=" + describeExtras(data));
            }
            CharSequence text = pickResultText(data);
            if (text != null && text.length() > 0) {
                InputMethodService ime = AutofillButton.activeIme();
                InputConnection connection = ime != null ? ime.getCurrentInputConnection() : null;
                if (connection != null) {
                    connection.commitText(text, 1);
                } else {
                    Log.w(TAG, "No input connection; result text dropped");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Relay result handling failed", t);
        }
        // The entry service resolves the caller task asynchronously; the relay task must stay
        // on top until that lookup runs, otherwise top_app_component_name resolves to null.
        activity.getWindow().getDecorView().postDelayed(() -> {
            try {
                activity.finish();
            } catch (Throwable ignored) {
            }
        }, RELAY_KEEP_ALIVE_MS);
    }

    /**
     * Replaces the host finish() call in DocumentEmptyActivity.onActivityResult.
     *
     * The host finishes the document activity on every result; for the relay that would tear
     * the task down before the entry service resolves the caller package. Non-relay intents
     * keep the stock behavior.
     */
    public static void finishUnlessRelay(Activity activity) {
        if (activity == null) return;
        if (isRelayIntent(activity.getIntent())) return;
        try {
            activity.finish();
        } catch (Throwable ignored) {
        }
    }

    /** Direct entrance launch; returns false when the entrance cannot be started. */
    private static boolean startEntrance(Context context, boolean newTask) {
        try {
            Intent intent = buildEntranceIntent(AutofillButton.activeIme());
            if (newTask || !(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Direct entrance launch failed", t);
            return false;
        }
    }

    private static Intent buildEntranceIntent(InputMethodService ime) {
        Intent intent = new Intent(Intent.ACTION_PROCESS_TEXT);
        intent.setClassName(AIWRITER_PACKAGE, AIWRITER_ENTRANCE);

        String text = "";
        int start = 0;
        int end = 0;
        String targetPackage = null;
        try {
            if (ime != null) {
                EditorInfo info = ime.getCurrentInputEditorInfo();
                if (info != null) targetPackage = info.packageName;
                InputConnection connection = ime.getCurrentInputConnection();
                if (connection != null) {
                    CharSequence before = connection.getTextBeforeCursor(CONTEXT_CHARS, 0);
                    CharSequence selection = connection.getSelectedText(0);
                    CharSequence after = connection.getTextAfterCursor(CONTEXT_CHARS, 0);
                    String prefix = before != null ? before.toString() : "";
                    String chosen = selection != null ? selection.toString() : "";
                    String suffix = after != null ? after.toString() : "";
                    text = prefix + chosen + suffix;
                    start = prefix.length();
                    end = start + chosen.length();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Editor text unavailable", t);
        }

        intent.putExtra(Intent.EXTRA_PROCESS_TEXT, text);
        intent.putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);
        intent.putExtra(EXTRA_TEXT_START, start);
        intent.putExtra(EXTRA_TEXT_END, end);
        intent.putExtra(EXTRA_IS_EDIT_TEXT, true);
        if (targetPackage != null) {
            intent.putExtra(EXTRA_FROM_PACKAGE, targetPackage);
            intent.putExtra(EXTRA_CALLER_COMPONENT, targetPackage);
        }
        if (KeyboardEntry.isDiagLogging()) {
            Log.i(TAG, "entrance launch text=" + text.length() + " range=" + start + ".." + end
                    + " target=" + targetPackage);
        }
        return intent;
    }

    private static CharSequence pickResultText(Intent data) {
        if (data == null) return null;
        Bundle extras = data.getExtras();
        if (extras == null) return null;
        CharSequence best = null;
        for (String key : extras.keySet()) {
            Object value;
            try {
                value = extras.get(key);
            } catch (Throwable ignored) {
                continue;
            }
            if (!(value instanceof CharSequence)) continue;
            CharSequence candidate = (CharSequence) value;
            if (candidate.length() == 0) continue;
            String lower = key != null ? key.toLowerCase(Locale.ROOT) : "";
            if (lower.contains("text") || lower.contains("content") || lower.contains("result")) {
                return candidate;
            }
            if (best == null) best = candidate;
        }
        return best;
    }

    private static String describeExtras(Intent data) {
        if (data == null || data.getExtras() == null) return "none";
        StringBuilder builder = new StringBuilder();
        for (String key : data.getExtras().keySet()) {
            Object value = data.getExtras().get(key);
            builder.append(key).append('=')
                    .append(value instanceof CharSequence
                            ? ((CharSequence) value).length() + " chars" : String.valueOf(value))
                    .append(' ');
        }
        return builder.toString().trim();
    }

    private static void makeTransparent(Activity activity) {
        try {
            Window window = activity.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0f);
            window.getDecorView().setBackgroundColor(Color.TRANSPARENT);
            View content = activity.findViewById(android.R.id.content);
            if (content != null) content.setBackgroundColor(Color.TRANSPARENT);
            activity.setTitle("");
        } catch (Throwable ignored) {
        }
    }
}
